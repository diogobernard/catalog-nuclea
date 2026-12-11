#!/usr/bin/env bash
# Destrói toda a infraestrutura AWS do laboratório. Apaga os discos: os dados do PostgreSQL e do
# Kafka não sobrevivem. Mostra conta, região e instâncias e só aplica com confirmação explícita.
# Ficam de fora (continuam existindo): dashboards e dados no New Relic, a imagem no GHCR, os
# segredos em $LAB_SECRETS_DIR e o terraform.tfvars local.
source "$(dirname "$0")/lib.sh"

[ -n "$(terraform -chdir="$INFRA_DIR" state list 2>/dev/null)" ] || { echo "Nada no estado do Terraform."; exit 0; }

log "Alvo"
echo "Conta AWS: $(aws sts get-caller-identity --query Account --output text)"
echo "Região:    $(sed -n 's/^aws_region *= *"\(.*\)"/\1/p' "$INFRA_DIR/terraform.tfvars")"
tf_output instance_ids | jq -r 'to_entries[] | "  \(.key): \(.value)"'

PLANO="$INFRA_DIR/destroy.tfplan"
trap 'rm -f "$PLANO"' EXIT
terraform -chdir="$INFRA_DIR" plan -destroy -input=false -out="$PLANO" -no-color | grep -E '^Plan:'
read -rp "Isso apaga as 8 EC2, a rede e os discos (dados perdidos). Digite 'destruir invoice-lab': " resposta
[ "$resposta" = "destruir invoice-lab" ] || { echo "Cancelado"; exit 1; }
terraform -chdir="$INFRA_DIR" apply -input=false "$PLANO" | grep -E "Destroy complete|Apply complete|Error"
rm -f "$LAB_SECRETS_DIR/known_hosts" "$LAB_SECRETS_DIR/instancias.sha"
echo "Infraestrutura destruída. Tokens do GitHub e chaves do New Relic continuam válidos; revogue-os à parte se quiser."
