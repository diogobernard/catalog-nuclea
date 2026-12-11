#!/usr/bin/env bash
# Gera as senhas locais do laboratório (uma vez) e cria os Secrets no cluster.
# Arquivos esperados em $LAB_SECRETS_DIR, fornecidos pelo operador:
#   ghcr-token            token GitHub com read:packages (pull da imagem privada)
#   newrelic-license-key  ingest license key do New Relic
source "$(dirname "$0")/lib.sh"

GHCR_USER="${GHCR_USER:-diogobernard}"

mkdir -p "$LAB_SECRETS_DIR" && chmod 700 "$LAB_SECRETS_DIR"
for name in db-password replication-password debezium-password monitor-password; do
  f="$LAB_SECRETS_DIR/$name"
  [ -s "$f" ] || { (umask 077; openssl rand -hex 24 > "$f"); echo "Gerado $f"; }
done

create_secret() {
  local ns="$1"; shift
  on_server "sudo k3s kubectl create namespace $ns --dry-run=client -o yaml | sudo k3s kubectl apply -f - >/dev/null && \
    sudo k3s kubectl -n $ns create secret $* --dry-run=client -o yaml | sudo k3s kubectl apply -f -"
}

log "postgres-secret"
printf 'password=%s\nreplication-password=%s\ndebezium-password=%s\n' \
  "$(cat "$(secret_file db-password)")" \
  "$(cat "$(secret_file replication-password)")" \
  "$(cat "$(secret_file debezium-password)")" \
  | create_secret "$NAMESPACE" generic postgres-secret --from-env-file=/dev/stdin

log "postgres-monitor (senha do usuário nr_monitor, lida pela integração do New Relic)"
for ns in "$NAMESPACE" newrelic; do
  tr -d '\r\n' < "$(secret_file monitor-password)" \
    | create_secret "$ns" generic postgres-monitor --from-file=password=/dev/stdin
done

log "debezium-credentials"
printf 'password=%s\n' "$(cat "$(secret_file debezium-password)")" \
  | create_secret "$NAMESPACE" generic debezium-credentials --from-file=debezium.properties=/dev/stdin

log "ghcr-secret"
printf '%s:%s' "$GHCR_USER" "$(tr -d '\r\n' < "$(secret_file ghcr-token)")" | base64 | tr -d '\n' \
  | jq -R '{auths: {"ghcr.io": {auth: .}}}' \
  | create_secret "$NAMESPACE" generic ghcr-secret --type=kubernetes.io/dockerconfigjson --from-file=.dockerconfigjson=/dev/stdin

log "newrelic-license"
for ns in "$NAMESPACE" newrelic; do
  tr -d '\r\n' < "$(secret_file newrelic-license-key)" \
    | create_secret "$ns" generic newrelic-license --from-file=license-key=/dev/stdin
done

kc -n "$NAMESPACE" get secrets
