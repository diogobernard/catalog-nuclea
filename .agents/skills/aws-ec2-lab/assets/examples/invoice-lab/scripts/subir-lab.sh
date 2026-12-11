#!/usr/bin/env bash
# Sobe o laboratório inteiro, na ordem de dependências, e para na primeira falha.
# Uso: scripts/subir-lab.sh [--a-partir-de N] [--build-imagem] [--sem-confirmar]
#   --a-partir-de N  retoma da etapa N (as anteriores já concluídas)
#   --build-imagem   gera nova imagem da app (etapa 6); sem ela, usa o digest de infra/app-image
#   --sem-confirmar  aplica o plano do Terraform sem pedir confirmação
# Etapas: 0 preparar | 1 terraform | 2 k3s | 3 segredos | 4 dados | 5 connect | 6 imagem
#         7 apps | 8 observabilidade | 9 dashboards | 10 smoke
source "$(dirname "$0")/lib.sh"
SCRIPTS="$INFRA_DIR/scripts"

INICIO=0; BUILD=false; CONFIRMAR=true
while [ $# -gt 0 ]; do
  case "$1" in
    --a-partir-de) INICIO="$2"; shift 2 ;;
    --build-imagem) BUILD=true; shift ;;
    --sem-confirmar) CONFIRMAR=false; shift ;;
    *) echo "Opção desconhecida: $1" >&2; exit 1 ;;
  esac
done

etapa() { [ "$1" -ge "$INICIO" ]; }
inicio_total=$(date +%s)

terraform_apply() {
  local plano="$INFRA_DIR/lab.tfplan"
  trap 'rm -f "$plano"' RETURN
  terraform -chdir="$INFRA_DIR" init -input=false >/dev/null
  terraform -chdir="$INFRA_DIR" plan -input=false -out="$plano" -no-color | grep -E '^  # |^Plan:|^No changes'
  if $CONFIRMAR && ! terraform -chdir="$INFRA_DIR" show -json "$plano" | jq -e '[.resource_changes[] | select(.change.actions != ["no-op"])] | length == 0' >/dev/null; then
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
  local node
  for node in $(tf_output instance_ids | jq -r 'keys[]'); do
    for tentativa in $(seq 1 36); do
      on_node "$node" true 2>/dev/null && break
      [ "$tentativa" -lt 36 ] || { echo "SSH indisponível em $node" >&2; exit 1; }
      sleep 5
    done
    echo "$node: SSH ok"
  done
}

etapa 0 && bash "$SCRIPTS/00-preparar.sh" $($BUILD && echo --build-imagem)
if etapa 1; then
  log "Terraform"
  terraform_apply
  renovar_known_hosts
  aguardar_ssh
fi
etapa 2 && bash "$SCRIPTS/01-k3s.sh"
etapa 3 && bash "$SCRIPTS/02-segredos.sh"
etapa 4 && bash "$SCRIPTS/03-dados.sh"
etapa 5 && bash "$SCRIPTS/04-connect.sh"
if etapa 6; then
  if $BUILD || [ ! -s "$INFRA_DIR/app-image" ]; then bash "$SCRIPTS/05-imagem.sh"
  else log "Imagem da app: reutilizando $(cat "$INFRA_DIR/app-image")"; fi
fi
etapa 7 && bash "$SCRIPTS/06-apps.sh"
etapa 8 && bash "$SCRIPTS/07-observabilidade.sh"
etapa 9 && bash "$SCRIPTS/08-dashboards.sh"
etapa 10 && bash "$SCRIPTS/smoke.sh"

log "Laboratório pronto em $(( ($(date +%s) - inicio_total) / 60 )) min"
echo "API:               http://$(tf_output server_public_ip | jq -r .)"
echo "PostgreSQL:        $(tf_output public_ips | jq -r '.["postgres-primary"]') (primário), $(tf_output public_ips | jq -r '.["postgres-replica"]') (réplica)"
echo "Carga remota:      scripts/09-carga.sh"
echo "Destruir:          scripts/destruir-lab.sh"
