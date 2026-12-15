#!/usr/bin/env bash
# Dá a um usuário acesso permanente ao Docker no RHEL. Executar como root (sudo ou pbrun).
# Uso: pbrun /caminho/scripts/liberar-docker-rhel.sh [usuario]
set -Eeuo pipefail

PATH=/usr/sbin:/usr/bin:/sbin:/bin
DOCKER_GROUP=docker
DOCKER_SOCK=${DOCKER_SOCK:-/var/run/docker.sock}
SYSTEMD_DIR=${SYSTEMD_DIR:-/etc/systemd/system}
LOG_FILE=${LOG_FILE:-/var/log/liberar-docker.log}
TARGET_USER=

log() {
    local level=$1
    shift
    local line
    line="$(date '+%Y-%m-%dT%H:%M:%S%:z') $level $*"
    { printf '%s\n' "$line" >>"$LOG_FILE"; } 2>/dev/null || true
    case "$level" in
        ERRO) printf 'Erro: %s\n' "$*" >&2 ;;
        AVISO) printf 'Aviso: %s\n' "$*" >&2 ;;
        *) printf '%s\n' "$*" ;;
    esac
}

fail() {
    log ERRO "$*"
    exit 1
}

on_error() {
    log ERRO "Falha inesperada na linha $1 (código $2): $3"
}
trap 'on_error "$LINENO" "$?" "$BASH_COMMAND"' ERR

run() {
    local output status=0
    output=$("$@" 2>&1) || status=$?
    log INFO "\$ $* -> código $status${output:+: $output}"
    return "$status"
}

usage() {
    cat <<'EOF'
Uso: pbrun scripts/liberar-docker-rhel.sh [usuario]

Dá ao usuário acesso permanente ao Docker:
  1. inclui o usuário no grupo docker;
  2. libera o socket do Docker para ele na hora, sem novo login;
  3. instala no systemd uma regra que refaz essa liberação a cada início do Docker.

Sem argumento, usa o usuário que abriu a sessão. Pode ser executado de novo sem efeito colateral.
O log fica em /var/log/liberar-docker.log.
EOF
}

resolve_user() {
    local user=$1
    if [[ -z "$user" ]]; then
        user=$(logname 2>/dev/null || true)
    fi
    if [[ -z "$user" ]]; then
        user=${SUDO_USER:-}
    fi
    [[ -n "$user" ]] || fail "Não foi possível descobrir o seu usuário. Informe-o: pbrun $0 <usuario>"
    id -u "$user" >/dev/null 2>&1 || fail "O usuário $user não existe neste sistema."
    [[ "$(id -u "$user")" != 0 ]] || fail "Informe o seu usuário, não o root: pbrun $0 <usuario>"
    TARGET_USER=$user
}

check_root() {
    [[ "$(id -u)" == 0 ]] || fail "Execute como root: pbrun $0 ${1:-}"
    command -v setfacl >/dev/null || fail "O setfacl não está instalado. Instale com: pbrun dnf install -y acl"
}

ensure_group() {
    if getent group "$DOCKER_GROUP" >/dev/null; then
        return
    fi
    log AVISO "O grupo $DOCKER_GROUP não existia; criando."
    run groupadd "$DOCKER_GROUP" || fail "Não foi possível criar o grupo $DOCKER_GROUP."
}

ensure_membership() {
    local user=$1
    if [[ " $(id -nG "$user") " == *" $DOCKER_GROUP "* ]]; then
        log INFO "1. $user já está no grupo $DOCKER_GROUP."
        return
    fi
    run gpasswd -a "$user" "$DOCKER_GROUP" || fail "O gpasswd não incluiu $user no grupo $DOCKER_GROUP (detalhes em $LOG_FILE)."
    log INFO "1. $user incluído no grupo $DOCKER_GROUP (vale a partir do próximo login)."
}

grant_socket() {
    local user=$1
    if [[ ! -S "$DOCKER_SOCK" ]]; then
        log AVISO "2. O socket $DOCKER_SOCK não existe: o Docker está parado? A liberação será feita quando ele iniciar."
        return
    fi
    run setfacl -m "u:$user:rw" "$DOCKER_SOCK" || fail "O setfacl não liberou $DOCKER_SOCK (detalhes em $LOG_FILE)."
    log INFO "2. Socket $DOCKER_SOCK liberado para $user."
}

install_dropin() {
    local unit=$1 section=$2 user=$3
    local dir="$SYSTEMD_DIR/$unit.d"
    local file="$dir/acesso-$user.conf"
    mkdir -p "$dir"
    printf '[%s]\nExecStartPost=-/usr/bin/setfacl -m u:%s:rw %s\n' "$section" "$user" "$DOCKER_SOCK" >"$file"
    log INFO "   Regra gravada em $file"
}

persist_grant() {
    local user=$1
    if ! command -v systemctl >/dev/null || [[ ! -d /run/systemd/system ]]; then
        log AVISO "3. O systemd não está disponível; a liberação do socket se perde quando o Docker reiniciar."
        return
    fi
    install_dropin docker.service Service "$user"
    if systemctl cat docker.socket >/dev/null 2>&1; then
        install_dropin docker.socket Socket "$user"
    fi
    run systemctl daemon-reload || fail "O systemctl daemon-reload falhou (detalhes em $LOG_FILE)."
    log INFO "3. A liberação será refeita a cada início do Docker."
}

main() {
    if [[ "${1:-}" == -h || "${1:-}" == --help ]]; then
        usage
        return
    fi
    check_root "${1:-}"
    resolve_user "${1:-}"
    local user=$TARGET_USER
    log INFO "Liberando o Docker para $user (log em $LOG_FILE)."
    ensure_group
    ensure_membership "$user"
    grant_socket "$user"
    persist_grant "$user"
    log INFO "Pronto. Teste com o seu usuário, sem pbrun: docker info --format '{{.ServerVersion}}'"
}

main "$@"
