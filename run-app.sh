#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
api_port=${SERVER_PORT:-8080}
web_port=${FRONTEND_PORT:-5173}
api_url="http://localhost:$api_port"
web_url="http://localhost:$web_port"
state=.catalog
umask 077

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
        compose ps -q mongo > "$state/mongo"
    fi
    echo "Aguardando o MongoDB..."
    local deadline=$((SECONDS + 60))
    until compose exec -T mongo mongosh --quiet --eval 'db.adminCommand({ping: 1})' >/dev/null 2>&1; do
        (( SECONDS < deadline )) || fail "MongoDB indisponível. Consulte docker compose logs mongo em backend/."
        sleep 1
    done
}

# Confere grupo e data de início para não sinalizar um PID reutilizado.
identity() {
    LC_ALL=C ps -p "$1" -o pgid= -o lstart= | awk '{$1=$1; print}'
}

running() {
    local pid stamp
    [[ -s "$state/$1.pid" ]] || return 1
    read -r pid stamp < "$state/$1.pid" || return 1
    [[ "$pid" =~ ^[1-9][0-9]+$ && "$stamp" == "$pid "* && "$(identity "$pid")" == "$stamp" ]]
}

launch() {
    local name=$1 pid
    shift
    set -m
    (cd "$name" && exec nohup "$@") </dev/null >"$state/$name.log" 2>&1 &
    pid=$!
    set +m
    echo "$pid $(identity "$pid")" > "$state/$name.pid"
    disown "$pid" 2>/dev/null || true
}

stop_service() {
    local pid deadline
    if running "$1"; then
        read -r pid _ < "$state/$1.pid"
        kill -TERM -- "-$pid"
        deadline=$((SECONDS + 30))
        while kill -0 -- "-$pid" 2>/dev/null; do
            (( SECONDS < deadline )) || fail "$1 ainda está encerrando."
            sleep 1
        done
    fi
    rm -f "$state/$1.pid"
}

stop_mongo() {
    local id
    [[ -f "$state/mongo" ]] || return 0
    id=$(compose ps --status running -q mongo)
    if [[ -n "$id" && "$id" == "$(cat "$state/mongo")" ]]; then
        docker stop "$id" >/dev/null
    fi
    rm -f "$state/mongo"
}

stop_catalog() {
    stop_service frontend
    stop_service backend
    stop_mongo
    echo "Catálogo parado."
}

start_catalog() {
    if running backend || running frontend; then
        fail "Já há serviços ativos. Use ./run-app.sh reiniciar."
    fi
    check_environment
    prepare_frontend
    trap 'stop_catalog; release_lock' EXIT
    start_mongo
    export SERVER_PORT="$api_port" CATALOG_CORS_ALLOWED_ORIGINS="$web_url"
    export VITE_API_URL="$api_url"
    launch backend ./mvnw -pl app -am spring-boot:run
    launch frontend npm run dev -- --port "$web_port" --strictPort

    local deadline=$((SECONDS + 300))
    echo "Aguardando a API e a interface..."
    while true; do
        running backend || fail "A API encerrou. Consulte $state/backend.log."
        running frontend || fail "A interface encerrou. Consulte $state/frontend.log."
        if curl -fs --max-time 3 "$api_url/actuator/health" | grep -Eq '"status"[[:space:]]*:[[:space:]]*"UP"' &&
           curl -fs --max-time 3 -o /dev/null "$web_url/"; then
            break
        fi
        (( SECONDS < deadline )) || fail "Tempo esgotado. Consulte os logs em $state/."
        sleep 1
    done
    trap release_lock EXIT
    printf 'Catálogo pronto!\nPágina web: %s\nAPI: %s/products\nLogs: %s/\n' "$web_url" "$api_url" "$state"
}

reset_catalog() {
    [[ "${1:-}" == --confirmar ]] ||
        fail "Para apagar os dados locais do catálogo, use ./run-app.sh zerar --confirmar."
    local host port
    host=${DOCKER_HOST:-$(docker context inspect --format '{{.Endpoints.docker.Host}}')}
    [[ "$host" == unix://* ]] || fail "Use um Docker local."
    [[ "${SPRING_DATA_MONGODB_URI:-mongodb://localhost:27017/catalog}" =~ ^mongodb://(localhost|127\.0\.0\.1):([0-9]+)/catalog$ ]] ||
        fail "A limpeza só está disponível para o banco local catalog."
    port=${BASH_REMATCH[2]}
    trap 'stop_mongo; release_lock' EXIT
    if running backend || running frontend; then
        trap release_lock EXIT
    fi
    start_mongo
    [[ "$(compose port mongo 27017)" == *":$port" ]] ||
        fail "A porta da URI não corresponde ao MongoDB do Compose."
    compose exec -T mongo mongosh --quiet catalog --eval '
        for (const name of ["products", "components", "systems", "integrations", "dictionary"]) {
            const result = db.getCollection(name).deleteMany({});
            print(name + ": " + result.deletedCount);
        }
    '
    echo "Dados do catálogo local apagados."
}

release_lock() {
    rmdir "$state/lock"
}

usage="Uso: ./run-app.sh [iniciar|parar|reiniciar|zerar --confirmar]"
action=${1-iniciar}
case "$action" in
    iniciar|parar|reiniciar) (( $# <= 1 )) || fail "$usage" ;;
    zerar) (( $# <= 2 )) || fail "$usage" ;;
    -h|--help) echo "$usage"; exit 0 ;;
    *) fail "$usage" ;;
esac

mkdir -p "$state"
mkdir "$state/lock" 2>/dev/null || fail "Outra operação em andamento ($state/lock)."
trap release_lock EXIT
trap 'exit 130' INT
trap 'exit 143' TERM HUP
case "$action" in
    iniciar) start_catalog ;;
    parar) stop_catalog ;;
    reiniciar) stop_catalog; start_catalog ;;
    zerar) reset_catalog "${2:-}" ;;
esac
