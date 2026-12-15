#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
api_port=${SERVER_PORT:-8080}
web_port=${FRONTEND_PORT:-5173}
api_url="http://localhost:$api_port"
web_url="http://localhost:$web_port"
mongo_started=false
api_pid=
web_pid=

fail() {
    echo "Erro: $*" >&2
    exit 1
}

compose() {
    (cd backend && docker compose "$@")
}

check_environment() {
    local tool port
    for tool in docker node npm curl; do
        command -v "$tool" >/dev/null || fail "Instale $tool para iniciar o catálogo."
    done
    docker compose version >/dev/null || fail "Instale o Docker Compose."
    docker info >/dev/null 2>&1 || fail "Inicie o Docker e tente novamente."

    if [[ -x /usr/libexec/java_home ]]; then
        JAVA_HOME=$(/usr/libexec/java_home -F -v 25) || fail "Instale o JDK 25."
        export JAVA_HOME
    fi
    "${JAVA_HOME:+$JAVA_HOME/bin/}javac" -version 2>&1 | grep -Eq '^javac 25([. ]|$)' ||
        fail "Instale o JDK 25 e configure JAVA_HOME."

    [[ "$api_port" != "$web_port" ]] || fail "Use portas diferentes para a API e a interface."
    for port in "$api_port" "$web_port"; do
        [[ "$port" =~ ^[1-9][0-9]{0,4}$ && "$port" -le 65535 ]] || fail "Porta inválida: $port"
        if curl -s --max-time 2 -o /dev/null "http://localhost:$port/"; then
            fail "Porta $port em uso. Ajuste SERVER_PORT ou FRONTEND_PORT."
        fi
    done
}

prepare_frontend() (
    cd frontend
    if [[ ! -x node_modules/.bin/vite || package-lock.json -nt node_modules/.package-lock.json ||
          package.json -nt node_modules/.package-lock.json ]]; then
        echo "Instalando dependências da interface..."
        npm ci
    fi
)

start_mongo() {
    local running
    running=$(compose ps --status running -q mongo)
    if [[ -z "$running" ]]; then
        compose up -d mongo
        mongo_started=true
    fi
    echo "Aguardando o MongoDB..."
    local deadline=$((SECONDS + 60))
    until compose exec -T mongo mongosh --quiet --eval 'db.adminCommand({ping: 1})' >/dev/null 2>&1; do
        (( SECONDS < deadline )) || fail "MongoDB indisponível. Consulte docker compose logs mongo em backend/."
        sleep 1
    done
}

cleanup() {
    trap '' INT TERM HUP
    local pid
    for pid in "$web_pid" "$api_pid"; do
        if [[ -n "$pid" ]]; then
            kill -TERM -- "-$pid" 2>/dev/null || true
        fi
    done
    wait || true
    if [[ "$mongo_started" == true ]]; then
        compose stop mongo
    fi
}

check_processes() {
    kill -0 "$api_pid" 2>/dev/null || fail "A API encerrou inesperadamente. Confira os logs acima."
    kill -0 "$web_pid" 2>/dev/null || fail "A interface encerrou inesperadamente. Confira os logs acima."
}

check_environment
prepare_frontend
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM HUP
start_mongo

export SERVER_PORT="$api_port" CATALOG_CORS_ALLOWED_ORIGINS="$web_url"
export VITE_API_URL="$api_url"

# Cada serviço recebe um grupo próprio para encerrar também os filhos do Maven e do npm.
set -m
(cd backend && exec ./mvnw -pl app -am spring-boot:run) </dev/null &
api_pid=$!
(cd frontend && exec npm run dev -- --port "$web_port" --strictPort) </dev/null &
web_pid=$!
set +m

deadline=$((SECONDS + 300))
until curl -fs --max-time 3 "$api_url/actuator/health" | grep -Eq '"status"[[:space:]]*:[[:space:]]*"UP"' &&
      curl -fs --max-time 3 -o /dev/null "$web_url/"; do
    check_processes
    (( SECONDS < deadline )) || fail "A API ou a interface não respondeu em 5 minutos."
    sleep 1
done

printf '\nCatálogo pronto!\nPágina web: %s\nAPI: %s/products\nCtrl+C para encerrar.\n\n' "$web_url" "$api_url"
while true; do
    check_processes
    sleep 1
done
