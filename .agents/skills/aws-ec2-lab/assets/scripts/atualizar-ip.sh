#!/usr/bin/env bash
# Libera o IP público atual do operador nas regras de acesso (OPERATOR_SG_PREFIX). Use quando o
# laboratório parar de responder de uma vez: o provedor pode trocar o IP, por exemplo depois de uma
# rajada de carga. Só aplica o plano se ele alterar apenas esses recursos.
source "$(dirname "$0")/lib.sh"

gravar_my_ip || { echo "my_ip_cidr já é o IP atual; nada a fazer."; exit 0; }
echo "my_ip_cidr atualizado em terraform.tfvars"
[ -n "$(terraform -chdir="$INFRA_DIR" state list 2>/dev/null)" ] \
  || { echo "Sem infraestrutura no estado; o novo IP vale no próximo apply."; exit 0; }

PLANO="$INFRA_DIR/ip.tfplan"
trap 'rm -f "$PLANO"' EXIT
terraform -chdir="$INFRA_DIR" plan -input=false -out="$PLANO" >/dev/null
alterados=$(terraform -chdir="$INFRA_DIR" show -json "$PLANO" \
  | jq -r '.resource_changes[] | select(.change.actions != ["no-op"]) | .address')
[ -n "$alterados" ] || { echo "Plano sem mudanças."; exit 0; }
outros=$(grep -vF "$OPERATOR_SG_PREFIX" <<< "$alterados" || true)
[ -z "$outros" ] || { printf 'O plano altera outros recursos; nada foi aplicado:\n%s\n' "$outros" >&2; exit 1; }
echo "Alterando: $(tr '\n' ' ' <<< "$alterados")"
terraform -chdir="$INFRA_DIR" apply -input=false "$PLANO" | grep -E "Apply complete|Error"
