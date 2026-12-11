#!/usr/bin/env bash
# Libera o IP público atual do operador nos security groups (SSH, HTTP e PostgreSQL). Use quando o
# laboratório parar de responder de uma vez: o provedor pode trocar o IP, por exemplo depois de uma
# rajada de carga. Só aplica o plano se ele alterar apenas as regras aws_security_group.operator.
source "$(dirname "$0")/lib.sh"

if ! gravar_my_ip; then
  echo "my_ip_cidr já é o IP atual; nada a fazer."
  exit 0
fi
echo "my_ip_cidr atualizado em terraform.tfvars"

if [ -z "$(terraform -chdir="$INFRA_DIR" state list 2>/dev/null)" ]; then
  echo "Sem infraestrutura no estado; o novo IP vale no próximo apply."
  exit 0
fi

PLANO="$INFRA_DIR/ip.tfplan"
trap 'rm -f "$PLANO"' EXIT
terraform -chdir="$INFRA_DIR" plan -input=false -out="$PLANO" >/dev/null
alterados=$(terraform -chdir="$INFRA_DIR" show -json "$PLANO" \
  | jq -r '.resource_changes[] | select(.change.actions != ["no-op"]) | .address')
[ -n "$alterados" ] || { echo "Plano sem mudanças."; exit 0; }
outros=$(grep -v '^aws_security_group\.operator\[' <<< "$alterados" || true)
if [ -n "$outros" ]; then
  echo "O plano altera outros recursos além dos security groups do operador; nada foi aplicado:" >&2
  echo "$outros" >&2
  exit 1
fi
echo "Alterando: $(tr '\n' ' ' <<< "$alterados")"
terraform -chdir="$INFRA_DIR" apply -input=false "$PLANO" | grep -E "Apply complete|Error"
