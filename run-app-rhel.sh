#!/usr/bin/env bash
# Versão do run-app.sh para o Red Hat Enterprise Linux e derivados (Rocky Linux, AlmaLinux, CentOS Stream).
# Confere os pré-requisitos do RHEL e registra cada etapa em .catalog/run-app-rhel.log.
# Com DEBUG=1, também mostra o log no terminal e grava o rastreio de cada linha executada.
set -Eeuo pipefail

cd "$(dirname "$0")"
api_port=${SERVER_PORT:-8080}
web_port=${FRONTEND_PORT:-5173}
api_url="http://localhost:$api_port"
web_url="http://localhost:$web_port"
state=.catalog
log_file="$PWD/$state/run-app-rhel.log"
readonly LOG_MAX_BYTES=5242880
readonly JAVA_VERSION=25
readonly NODE_MIN_MAJOR=22
readonly NODE_MIN_MINOR=12
readonly MONGO_TIMEOUT=60
readonly SERVICES_TIMEOUT=300
readonly STOP_TIMEOUT=30
readonly SERVICE_LOG_LINES=40
readonly DOCKER_DOCS=https://docs.docker.com/engine/install/rhel/
readonly NODE_HINT="Instale o Node.js $NODE_MIN_MAJOR.$NODE_MIN_MINOR ou mais recente: sudo dnf module install -y nodejs:22/common (RHEL 8 e 9) ou sudo dnf install -y nodejs nodejs-npm (RHEL 10)."
readonly usage="Uso: ./run-app-rhel.sh [iniciar|parar|reiniciar|zerar --confirmar|diagnostico]"
action=${1-iniciar}
stop_on_exit=none
lock_held=false
started_at=$SECONDS
umask 077

# ---------- Log ----------

debug_enabled() {
    [[ "${DEBUG:-0}" == 1 ]]
}

log() {
    local level=$1 origin=${FUNCNAME[1]:-main}
    shift
    [[ "$origin" != fail ]] || origin=${FUNCNAME[2]:-main}
    printf '%s %-5s [%s] %s\n' "$(date '+%Y-%m-%dT%H:%M:%S%:z')" "$level" "$origin" "$*" >>"$log_file"
    case "$level" in
        INFO) printf '%s\n' "$*" ;;
        WARN) printf 'Aviso: %s\n' "$*" >&2 ;;
        ERROR) printf 'Erro: %s\n' "$*" >&2 ;;
        DEBUG) if debug_enabled; then printf '[debug] %s\n' "$*" >&2; fi ;;
    esac
}

fail() {
    log ERROR "$*"
    printf 'Detalhes em %s. Para o rastreio completo, repita com DEBUG=1.\n' "$log_file" >&2
    exit 1
}

usage_error() {
    echo "Erro: $usage" >&2
    exit 1
}

run() {
    local started=$SECONDS code=0
    log DEBUG "Executando: $*"
    "$@" >>"$log_file" 2>&1 || code=$?
    log DEBUG "Código $code em $((SECONDS - started))s: $*"
    return "$code"
}

capture() {
    local output code=0
    output=$("$@" 2>>"$log_file") || code=$?
    log DEBUG "Executado: $* (código $code): ${output:-<sem saída>}"
    printf '%s' "$output"
    return "$code"
}

trace_off() {
    { set +x; } 2>/dev/null
}

trace_on() {
    if debug_enabled; then set -x; fi
}

rotate_log() {
    [[ -f "$log_file" ]] || return 0
    if (( $(stat -c %s "$log_file") >= LOG_MAX_BYTES )); then
        mv -f "$log_file" "$log_file.1"
    fi
}

start_logging() {
    log DEBUG "===== $0 $* | usuário $(id -un) | PID $$ | $PWD ====="
    if debug_enabled; then
        exec {trace_fd}>>"$log_file"
        BASH_XTRACEFD=$trace_fd
        PS4='+ ${EPOCHREALTIME} ${FUNCNAME[0]:-main}:${LINENO}: '
        set -x
    fi
}

log_configuration() {
    log DEBUG "Portas: API $api_port, interface $web_port. JAVA_HOME=${JAVA_HOME:-<vazio>}."
    log DEBUG "SPRING_DATA_MONGODB_URI definida: $(is_set SPRING_DATA_MONGODB_URI). DOCKER_HOST definida: $(is_set DOCKER_HOST)."
    log DEBUG "COMPOSE_FILE=${COMPOSE_FILE:-<padrão>}, COMPOSE_PROJECT_NAME=${COMPOSE_PROJECT_NAME:-<padrão>}."
}

is_set() {
    trace_off
    if [[ -n "${!1:-}" ]]; then echo sim; else echo não; fi
}

on_error() {
    local code=$1 line=$2 command=$3
    if (( BASH_SUBSHELL > 0 )); then
        log DEBUG "Comando com código $code na linha $line (subshell): $command"
        return
    fi
    log ERROR "Falha inesperada (código $code) na linha $line, em ${FUNCNAME[*]:1}: $command"
}

on_exit() {
    local code=$?
    trap - ERR
    set +e
    case "$stop_on_exit" in
        catalog) log WARN "Operação interrompida; encerrando o que já foi iniciado."; (stop_catalog) ;;
        mongo) (stop_mongo) ;;
    esac
    if [[ "$lock_held" == true ]]; then rmdir "$state/lock"; fi
    log DEBUG "===== Fim de '$action' com código $code em $((SECONDS - started_at))s ====="
    exit "$code"
}

# ---------- Pré-requisitos ----------

check_os() {
    [[ -r /etc/os-release ]] || fail "Não encontrei /etc/os-release. Este script é exclusivo para o Red Hat Enterprise Linux e derivados; use ./run-app.sh."
    local id id_like name
    IFS='|' read -r id id_like name < <(. /etc/os-release && printf '%s|%s|%s\n' "${ID:-}" "${ID_LIKE:-}" "${PRETTY_NAME:-}")
    log DEBUG "Sistema: $name (ID=$id, ID_LIKE=$id_like), kernel $(uname -r), $(uname -m), bash $BASH_VERSION."
    [[ " $id $id_like " == *" rhel "* ]] || fail "O sistema $name não é da família Red Hat. Use ./run-app.sh."
}

require_tool() {
    local tool=$1 hint=$2 path
    path=$(command -v "$tool") || fail "Comando $tool não encontrado. $hint"
    log DEBUG "$tool: $path."
}

check_tools() {
    require_tool curl "Instale com: sudo dnf install -y curl"
    require_tool unzip "O Maven Wrapper precisa dele para validar o Maven baixado. Instale com: sudo dnf install -y unzip"
    require_tool ps "Instale com: sudo dnf install -y procps-ng"
    require_tool ss "Instale com: sudo dnf install -y iproute"
    require_tool node "$NODE_HINT"
    require_tool npm "$NODE_HINT"
    require_tool docker "Instale o Docker Engine: $DOCKER_DOCS"
}

check_docker() {
    local version error
    version=$(capture docker --version)
    if [[ "$version" == *[Pp]odman* ]]; then
        fail "O comando docker é o Podman (pacote podman-docker), que não atende ao docker compose usado aqui. Instale o Docker Engine: $DOCKER_DOCS"
    fi
    capture docker compose version >/dev/null ||
        fail "Docker Compose não encontrado. Instale com: sudo dnf install -y docker-compose-plugin"
    if error=$(docker info 2>&1 >/dev/null); then
        log DEBUG "Docker Engine $(capture docker info --format '{{.ServerVersion}}') ativo."
        return
    fi
    log DEBUG "docker info falhou: $error"
    if [[ "$error" == *"permission denied"* ]]; then
        fail "Seu usuário não tem permissão para usar o Docker. Execute sudo gpasswd -a $(id -un) docker e entre de novo na sessão (ou use newgrp docker)."
    fi
    fail "O Docker não está ativo. Execute: sudo systemctl enable --now docker"
}

jdk_matches() {
    local output pattern="^javac ${JAVA_VERSION}([. ]|$)"
    output=$("$1/bin/javac" -version 2>&1) || return 1
    log DEBUG "$1/bin/javac -version: $output"
    [[ "$output" =~ $pattern ]]
}

javac_home_on_path() {
    local javac
    javac=$(command -v javac) || return 0
    dirname "$(dirname "$(readlink -f "$javac")")"
}

find_jdk() {
    local candidate
    for candidate in "${JAVA_HOME:-}" "$(javac_home_on_path)" /usr/lib/jvm/*; do
        [[ -n "$candidate" && -x "$candidate/bin/javac" ]] || continue
        if jdk_matches "$candidate"; then
            printf '%s' "$candidate"
            return 0
        fi
    done
    return 1
}

select_jdk() {
    local jdk
    jdk=$(find_jdk) ||
        fail "JDK $JAVA_VERSION não encontrado. Instale com sudo dnf install -y java-$JAVA_VERSION-openjdk-devel ou defina JAVA_HOME."
    if [[ -n "${JAVA_HOME:-}" && "$JAVA_HOME" != "$jdk" ]]; then
        log WARN "JAVA_HOME ($JAVA_HOME) não é um JDK $JAVA_VERSION; usando $jdk."
    fi
    export JAVA_HOME=$jdk
    log DEBUG "JDK selecionado: $JAVA_HOME."
}

check_node() {
    local version major minor path
    path=$(command -v node)
    if ! version=$(node --version 2>&1); then
        log DEBUG "node --version falhou: $version"
        if [[ "$path" == /var/lib/snapd/* || "$path" == /snap/* ]]; then
            fail "O Node.js do snap ($path) não executa neste sistema (a causa está no log). Remova-o com sudo snap remove node. $NODE_HINT"
        fi
        fail "O Node.js em $path não executa (a causa está no log). $NODE_HINT"
    fi
    log DEBUG "node --version: $version"
    IFS=. read -r major minor _ <<<"${version#v}"
    [[ "$major" =~ ^[0-9]+$ && "$minor" =~ ^[0-9]+$ ]] || fail "Não reconheci a versão do Node.js: $version."
    if (( major < NODE_MIN_MAJOR || (major == NODE_MIN_MAJOR && minor < NODE_MIN_MINOR) )); then
        fail "Node.js $version é antigo para o Vite do projeto. $NODE_HINT"
    fi
    capture npm --version >/dev/null || fail "O npm em $(command -v npm) não executa (a causa está no log). $NODE_HINT"
}

check_port() {
    local port=$1
    [[ "$port" =~ ^[1-9][0-9]{0,4}$ && "$port" -le 65535 ]] || fail "Porta inválida: $port"
    if [[ -n "$(capture ss -Htlnp "sport = :$port")" ]]; then
        fail "Porta $port em uso (o processo está no log). Ajuste SERVER_PORT ou FRONTEND_PORT."
    fi
}

log_host_details() {
    log DEBUG "SELinux: $(getenforce 2>/dev/null || echo indisponível)."
    log DEBUG "Disco livre: $(df -hP . | awk 'NR == 2 {print $4 " em " $6}')."
    log DEBUG "Memória disponível: $(free -m | awk '/^Mem:/ {print $7 " MiB"}')."
}

check_environment() {
    log INFO "Conferindo os pré-requisitos..."
    check_os
    check_tools
    check_docker
    select_jdk
    check_node
    [[ "$api_port" != "$web_port" ]] || fail "Use portas diferentes para a API e a interface."
    check_port "$api_port"
    check_port "$web_port"
    log_host_details
}

# ---------- Serviços ----------

compose() {
    (cd backend && docker compose "$@")
}

prepare_frontend() {
    local installed=frontend/node_modules/.package-lock.json
    if [[ -x frontend/node_modules/.bin/vite && ! frontend/package-lock.json -nt "$installed" &&
          ! frontend/package.json -nt "$installed" ]]; then
        log DEBUG "Dependências da interface em dia."
        return
    fi
    log INFO "Instalando dependências da interface (npm ci)..."
    run npm --prefix frontend ci || fail "npm ci falhou; a saída está no log."
}

mongo_ping() {
    compose exec -T mongo mongosh --quiet --eval 'db.adminCommand({ping: 1})' >>"$log_file" 2>&1
}

start_mongo() {
    local id attempts=0 deadline=$((SECONDS + MONGO_TIMEOUT))
    id=$(capture compose ps --status running -q mongo)
    if [[ -n "$id" ]]; then
        log DEBUG "MongoDB já estava ativo (contêiner $id); o script não vai pará-lo."
    else
        log INFO "Iniciando o MongoDB..."
        run compose up -d mongo || fail "Não foi possível iniciar o MongoDB; a saída do Docker está no log."
        capture compose ps -q mongo >"$state/mongo"
    fi
    log INFO "Aguardando o MongoDB..."
    until mongo_ping; do
        attempts=$((attempts + 1))
        if (( SECONDS >= deadline )); then
            run compose logs --tail "$SERVICE_LOG_LINES" mongo || true
            fail "MongoDB indisponível após ${MONGO_TIMEOUT}s; os logs do contêiner estão no log."
        fi
        sleep 1
    done
    log DEBUG "MongoDB respondeu após $attempts tentativas sem resposta."
}

# Confere grupo e data de início para não sinalizar um PID reutilizado.
identity() {
    LC_ALL=C ps -p "$1" -o pgid= -o lstart= 2>/dev/null | awk '{$1=$1; print}' || true
}

running() {
    local pid stamp
    [[ -s "$state/$1.pid" ]] || return 1
    read -r pid stamp <"$state/$1.pid" || return 1
    if [[ "$pid" =~ ^[1-9][0-9]+$ && "$stamp" == "$pid "* && "$(identity "$pid")" == "$stamp" ]]; then
        return 0
    fi
    log DEBUG "$1: o processo $pid registrado em $state/$1.pid não está mais ativo."
    return 1
}

launch() {
    local name=$1 pid
    shift
    if [[ -f "$state/$name.log" ]]; then mv -f "$state/$name.log" "$state/$name.log.1"; fi
    log DEBUG "Iniciando $name em $name/: $* (saída em $state/$name.log)."
    set -m
    (cd "$name" && exec nohup "$@") </dev/null >"$state/$name.log" 2>&1 &
    pid=$!
    set +m
    echo "$pid $(identity "$pid")" >"$state/$name.pid"
    disown "$pid" 2>/dev/null || true
    log DEBUG "$name iniciado: $(cat "$state/$name.pid")."
}

http_status() {
    curl -s -o /dev/null -w '%{http_code}' --max-time 3 "$1" || true
}

show_service_log() {
    [[ -s "$state/$1.log" ]] || return 0
    printf '\nÚltimas %s linhas de %s:\n' "$SERVICE_LOG_LINES" "$state/$1.log" | tee -a "$log_file" >&2
    tail -n "$SERVICE_LOG_LINES" "$state/$1.log" | sed 's/^/    | /' | tee -a "$log_file" >&2
}

fail_service() {
    show_service_log "$1"
    fail "$2 Consulte $state/$1.log."
}

wait_for_services() {
    local started=$SECONDS deadline=$((SECONDS + SERVICES_TIMEOUT)) situation previous=""
    log INFO "Aguardando a API e a interface (até ${SERVICES_TIMEOUT}s)..."
    while true; do
        running backend || fail_service backend "A API encerrou."
        running frontend || fail_service frontend "A interface encerrou."
        situation="API HTTP $(http_status "$api_url/actuator/health"), interface HTTP $(http_status "$web_url/")"
        if [[ "$situation" != "$previous" ]]; then
            log DEBUG "Após $((SECONDS - started))s: $situation."
            previous=$situation
        fi
        [[ "$situation" != "API HTTP 200, interface HTTP 200" ]] || return 0
        if (( SECONDS >= deadline )); then
            show_service_log backend
            show_service_log frontend
            fail "Tempo esgotado ($situation). Consulte os logs em $state/."
        fi
        sleep 1
    done
}

log_process_group() {
    log DEBUG "Processos do grupo $1:"$'\n'"$(ps -eo pid=,pgid=,stat=,etime=,args= | awk -v group="$1" '$2 == group' || true)"
}

stop_service() {
    local name=$1 pid deadline
    if ! running "$name"; then
        rm -f "$state/$name.pid"
        log DEBUG "$name não estava ativo."
        return
    fi
    read -r pid _ <"$state/$name.pid"
    log INFO "Encerrando $name (grupo de processos $pid)..."
    log_process_group "$pid"
    kill -TERM -- "-$pid"
    deadline=$((SECONDS + STOP_TIMEOUT))
    while kill -0 -- "-$pid" 2>/dev/null; do
        if (( SECONDS >= deadline )); then
            log_process_group "$pid"
            fail "$name ainda está encerrando após ${STOP_TIMEOUT}s."
        fi
        sleep 1
    done
    rm -f "$state/$name.pid"
    log DEBUG "$name encerrado."
}

stop_mongo() {
    local id
    if [[ ! -f "$state/mongo" ]]; then
        log DEBUG "O MongoDB não foi iniciado pelo script; ele continua como está."
        return 0
    fi
    id=$(capture compose ps --status running -q mongo)
    if [[ -n "$id" && "$id" == "$(cat "$state/mongo")" ]]; then
        log INFO "Parando o MongoDB iniciado pelo script..."
        run docker stop "$id"
    else
        log DEBUG "O contêiner registrado em $state/mongo não está mais ativo."
    fi
    rm -f "$state/mongo"
}

# ---------- Comandos ----------

stop_catalog() {
    stop_service frontend
    stop_service backend
    stop_mongo
    log INFO "Catálogo parado."
}

start_catalog() {
    if running backend || running frontend; then
        fail "Já há serviços ativos. Use ./run-app-rhel.sh reiniciar."
    fi
    check_environment
    prepare_frontend
    stop_on_exit=catalog
    start_mongo
    export SERVER_PORT="$api_port" CATALOG_CORS_ALLOWED_ORIGINS="$web_url"
    export VITE_API_URL="$api_url"
    log INFO "Iniciando a API e a interface..."
    launch backend ./mvnw -pl app -am spring-boot:run
    launch frontend npm run dev -- --port "$web_port" --strictPort
    wait_for_services
    stop_on_exit=none
    log DEBUG "Catálogo pronto em $((SECONDS - started_at))s."
    printf 'Catálogo pronto!\nPágina web: %s\nAPI: %s/products\nLogs: %s/ (script: %s)\n' \
        "$web_url" "$api_url" "$state" "$log_file"
}

select_mongo_port() {
    trace_off
    local pattern='^mongodb://(localhost|127\.0\.0\.1):([0-9]+)/catalog$'
    if [[ ! "${SPRING_DATA_MONGODB_URI:-mongodb://localhost:27017/catalog}" =~ $pattern ]]; then
        trace_on
        fail "A limpeza só está disponível para o banco local catalog."
    fi
    mongo_port=${BASH_REMATCH[2]}
    trace_on
    log DEBUG "Banco local catalog na porta $mongo_port."
}

reset_catalog() {
    [[ "${1:-}" == --confirmar ]] ||
        fail "Para apagar os dados locais do catálogo, use ./run-app-rhel.sh zerar --confirmar."
    local host
    check_os
    require_tool docker "Instale o Docker Engine: $DOCKER_DOCS"
    check_docker
    host=${DOCKER_HOST:-$(capture docker context inspect --format '{{.Endpoints.docker.Host}}')}
    log DEBUG "Docker acessado por ${host%%://*}."
    [[ "$host" == unix://* ]] || fail "Use um Docker local."
    select_mongo_port
    stop_on_exit=mongo
    if running backend || running frontend; then stop_on_exit=none; fi
    start_mongo
    [[ "$(capture compose port mongo 27017)" == *":$mongo_port" ]] ||
        fail "A porta da URI não corresponde ao MongoDB do Compose."
    log INFO "Apagando os documentos das coleções do catálogo..."
    compose exec -T mongo mongosh --quiet catalog --eval '
        for (const name of ["products", "components", "systems", "integrations", "dictionary"]) {
            const result = db.getCollection(name).deleteMany({});
            print(name + ": " + result.deletedCount);
        }
    ' 2>&1 | tee -a "$log_file"
    log INFO "Dados do catálogo local apagados."
}

report() {
    printf '%-18s %s\n' "$1:" "${2:-<vazio>}"
    log DEBUG "Diagnóstico | $1: ${2:-<vazio>}"
}

service_status() {
    local status=parado
    if running "$1"; then status="ativo (PID $(cut -d' ' -f1 "$state/$1.pid"))"; fi
    printf '%s, HTTP %s' "$status" "$(http_status "$2")"
}

diagnose() {
    report "Sistema" "$(. /etc/os-release 2>/dev/null && echo "${PRETTY_NAME:-?}" || echo desconhecido)"
    report "Kernel" "$(uname -r) ($(uname -m))"
    report "Bash" "$BASH_VERSION"
    report "SELinux" "$(getenforce 2>/dev/null || echo indisponível)"
    report "Docker" "$(docker --version 2>&1 || echo ausente)"
    report "Docker Compose" "$(docker compose version 2>&1 || echo ausente)"
    report "Docker Engine" "$(docker info --format '{{.ServerVersion}}' 2>&1 | head -n 1 || true)"
    report "JDK $JAVA_VERSION" "$(find_jdk || echo 'não encontrado')"
    report "Node.js" "$(node --version 2>&1 || echo ausente)"
    report "npm" "$(npm --version 2>&1 || echo ausente)"
    report "unzip" "$(command -v unzip || echo ausente)"
    report "MongoDB" "$(compose ps --format '{{.State}} ({{.Status}})' mongo 2>&1 || true)"
    report "API" "$(service_status backend "$api_url/actuator/health")"
    report "Interface" "$(service_status frontend "$web_url/")"
    report "Porta $api_port" "$(ss -Htlnp "sport = :$api_port" 2>&1 || true)"
    report "Porta $web_port" "$(ss -Htlnp "sport = :$web_port" 2>&1 || true)"
    report "Disco livre" "$(df -hP . | awk 'NR == 2 {print $4}')"
    report "Log do script" "$log_file"
}

case "$action" in
    iniciar|parar|reiniciar|diagnostico) (( $# <= 1 )) || usage_error ;;
    zerar) (( $# <= 2 )) || usage_error ;;
    -h|--help) echo "$usage"; exit 0 ;;
    *) usage_error ;;
esac

mkdir -p "$state"
rotate_log
start_logging "$@"
log_configuration
trap 'on_error $? $LINENO "$BASH_COMMAND"' ERR
trap on_exit EXIT
trap 'log WARN "Interrompido pelo usuário (SIGINT)."; exit 130' INT
trap 'log WARN "Encerrado por sinal (SIGTERM ou SIGHUP)."; exit 143' TERM HUP
if [[ "$action" != diagnostico ]]; then
    mkdir "$state/lock" 2>/dev/null ||
        fail "Outra operação em andamento ($state/lock). Se nenhuma estiver rodando, remova essa pasta."
    lock_held=true
fi
case "$action" in
    iniciar) start_catalog ;;
    parar) stop_catalog ;;
    reiniciar) stop_catalog; start_catalog ;;
    zerar) reset_catalog "${2:-}" ;;
    diagnostico) diagnose ;;
esac
