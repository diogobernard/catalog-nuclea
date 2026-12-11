#!/usr/bin/env bash
# Destrói a infraestrutura AWS do estado Terraform. Apaga os discos: dados locais não sobrevivem.
# Mostra conta, região e instâncias e só aplica com a frase "destruir $LAB_NAME".
# Continuam existindo: dados e dashboards de observabilidade, imagens no registro, segredos locais
# e terraform.tfvars.
source "$(dirname "$0")/lib.sh"

[ -n "$(terraform -chdir="$INFRA_DIR" state list 2>/dev/null)" ] || { echo "Nada no estado do Terraform."; exit 0; }
log "Alvo"
echo "Conta AWS: $(aws sts get-caller-identity --query Account --output text)"
echo "Região:    $(sed -n 's/^aws_region *= *"\(.*\)"/\1/p' "$INFRA_DIR/terraform.tfvars")"
tf_output instance_ids | jq -r 'to_entries[] | "  \(.key): \(.value)"'

PLANO="$INFRA_DIR/destroy.tfplan"
trap 'rm -f "$PLANO"' EXIT
terraform -chdir="$INFRA_DIR" plan -destroy -input=false -out="$PLANO" -no-color | grep -E '^Plan:'
read -rp "Isso apaga instâncias, rede e discos (dados perdidos). Digite 'destruir $LAB_NAME': " resposta
[ "$resposta" = "destruir $LAB_NAME" ] || { echo "Cancelado"; exit 1; }
terraform -chdir="$INFRA_DIR" apply -input=false "$PLANO" | grep -E "Destroy complete|Apply complete|Error"
rm -f "$LAB_SECRETS_DIR/known_hosts" "$LAB_SECRETS_DIR/instancias.sha"
echo "Infraestrutura destruída. Tokens e chaves externas continuam válidos; revogue-os à parte se quiser."
