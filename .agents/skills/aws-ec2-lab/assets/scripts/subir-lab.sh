#!/usr/bin/env bash
# Sobe o laboratório: preparar.sh, Terraform e as ETAPAS do lab.conf, parando na primeira falha.
# Uso: scripts/subir-lab.sh [--a-partir-de N] [--sem-confirmar]
#   --a-partir-de N  retoma da etapa N (0 preparar, 1 Terraform, 2.. ETAPAS na ordem do lab.conf)
#   --sem-confirmar  aplica o plano do Terraform sem pedir confirmação
# Variáveis repassadas às etapas continuam valendo (ex.: BUILD_IMAGEM=1 para scripts que a leem).
source "$(dirname "$0")/lib.sh"
SCRIPTS="$INFRA_DIR/scripts"

INICIO=0; CONFIRMAR=true
while [ $# -gt 0 ]; do
  case "$1" in
    --a-partir-de) INICIO="$2"; shift 2 ;;
    --sem-confirmar) CONFIRMAR=false; shift ;;
    *) echo "Opção desconhecida: $1" >&2; exit 1 ;;
  esac
done
inicio_total=$(date +%s)

terraform_apply() {
  local plano="$INFRA_DIR/lab.tfplan"
  trap 'rm -f "$plano"' RETURN
  terraform -chdir="$INFRA_DIR" init -input=false >/dev/null
  terraform -chdir="$INFRA_DIR" plan -input=false -out="$plano" -no-color | grep -E '^  # |^Plan:|^No changes'
  if $CONFIRMAR && ! terraform -chdir="$INFRA_DIR" show -json "$plano" \
      | jq -e '[.resource_changes[] | select(.change.actions != ["no-op"])] | length == 0' >/dev/null; then
    read -rp "Aplicar este plano na conta AWS? Digite 'sim': " resposta
    [ "$resposta" = "sim" ] || { echo "Cancelado"; exit 1; }
  fi
  terraform -chdir="$INFRA_DIR" apply -input=false "$plano" | grep -E "Apply complete|Error"
}

# Instâncias recriadas reaproveitam IPs privados com chaves de host novas: o known_hosts do
# laboratório só vale para o conjunto de instâncias em que foi gravado.
renovar_known_hosts() {
  local atual marcador="$LAB_SECRETS_DIR/instancias.sha"
  atual=$(tf_output instance_ids | jq -cS . | shasum -a 256 | cut -d' ' -f1)
  if [ "$(cat "$marcador" 2>/dev/null)" != "$atual" ]; then
    rm -f "$LAB_SECRETS_DIR/known_hosts"
    echo "$atual" > "$marcador"
    echo "Instâncias novas: known_hosts do laboratório renovado"
  fi
}

aguardar_ssh() {
  local node tentativa
  for node in $(tf_output instance_ids | jq -r 'keys[]'); do
    for tentativa in $(seq 1 36); do
      on_node "$node" true 2>/dev/null && break
      [ "$tentativa" -lt 36 ] || { echo "SSH indisponível em $node" >&2; exit 1; }
      sleep 5
    done
    echo "$node: SSH ok"
  done
}

[ "$INICIO" -le 0 ] && bash "$SCRIPTS/preparar.sh"
if [ "$INICIO" -le 1 ]; then
  log "Terraform"
  terraform_apply
  renovar_known_hosts
  aguardar_ssh
fi
n=2
for etapa in ${ETAPAS[@]+"${ETAPAS[@]}"}; do
  if [ "$n" -ge "$INICIO" ]; then
    log "Etapa $n: $etapa"
    bash "$SCRIPTS/$etapa"
  fi
  n=$((n + 1))
done

log "Laboratório pronto em $(( ($(date +%s) - inicio_total) / 60 )) min"
echo "Server: $(tf_output server_public_ip | jq -r .)"
echo "Destruir: scripts/destruir-lab.sh"
