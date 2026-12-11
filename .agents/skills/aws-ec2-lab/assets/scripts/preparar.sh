#!/usr/bin/env bash
# Prepara a máquina do operador antes de subir o laboratório. Nada daqui vai para o Git:
#   - confere ferramentas (FERRAMENTAS) e a sessão AWS;
#   - cria LAB_SECRETS_DIR e pede, sem eco, os SEGREDOS que faltarem, validando cada um;
#   - cria terraform.tfvars a partir do exemplo, se faltar (AMI de AMI_SSM_PARAMETER fixada nele),
#     e grava o IP público atual em my_ip_cidr.
source "$(dirname "$0")/lib.sh"

log "Ferramentas"
[ -n "${FERRAMENTAS+x}" ] || FERRAMENTAS=(aws terraform jq curl ssh)
faltando=()
for cmd in "${FERRAMENTAS[@]}"; do command -v "$cmd" >/dev/null || faltando+=("$cmd"); done
[ ${#faltando[@]} -eq 0 ] || { echo "Instale: ${faltando[*]}" >&2; exit 1; }
echo "ok"

log "Sessão AWS"
conta=$(aws sts get-caller-identity --query Account --output text 2>/dev/null) \
  || { echo "Sem sessão AWS válida. Rode 'aws login' (ou configure o perfil) e repita." >&2; exit 1; }
echo "conta $conta"

validar() {
  local tipo="$1" arquivo="$LAB_SECRETS_DIR/$2"
  case "$tipo" in
    ghcr)
      printf 'user = "%s:%s"\n' "$GHCR_USER" "$(tr -d '\r\n' < "$arquivo")" \
        | curl -fsS -m 15 -K - -o /dev/null "https://ghcr.io/token?scope=repository:$GHCR_REPO:pull" ;;
    nr-license) [ "$(tr -d '\r\n' < "$arquivo" | wc -c | tr -d ' ')" -eq 40 ] ;;
    nr-user) nerdgraph_lab '{ actor { user { id } } }' | jq -e '.data.actor.user.id' >/dev/null ;;
    nr-account)
      nerdgraph_lab 'query($a: Int!) { actor { account(id: $a) { id } } }' \
        "$(jq -n --argjson a "$(tr -dc '0-9' < "$arquivo")" '{a: $a}')" | jq -e '.data.actor.account.id' >/dev/null ;;
    nenhum) true ;;
    *) echo "Validador desconhecido: $tipo" >&2; return 1 ;;
  esac
}

log "Segredos em $LAB_SECRETS_DIR"
mkdir -p "$LAB_SECRETS_DIR" && chmod 700 "$LAB_SECRETS_DIR"
[ -n "${SEGREDOS+x}" ] || SEGREDOS=()
for item in ${SEGREDOS[@]+"${SEGREDOS[@]}"}; do
  IFS='|' read -r arquivo pergunta validador <<< "$item"
  if [ ! -s "$LAB_SECRETS_DIR/$arquivo" ]; then
    if [ "$validador" = "nr-account" ]; then
      read -rp "$pergunta: " valor
      (umask 077; printf '%s\n' "$(tr -dc '0-9' <<< "$valor")" > "$LAB_SECRETS_DIR/$arquivo")
    else
      pedir_segredo "$arquivo" "$pergunta"
    fi
  fi
  validar "$validador" "$arquivo" && echo "$arquivo: ok" || { echo "$arquivo: recusado ($validador)" >&2; exit 1; }
done

log "terraform.tfvars"
TFVARS="$INFRA_DIR/terraform.tfvars"
if [ ! -f "$TFVARS" ]; then
  cp "$INFRA_DIR/terraform.tfvars.example" "$TFVARS"
  read -rp "Chave SSH pública (ex.: ~/.ssh/minha-chave.pub): " chave
  sed -i.bak -E "s#^(ssh_public_key_path *= *\")[^\"]*(\")#\1$chave\2#" "$TFVARS"
  regiao=$(sed -n 's/^aws_region *= *"\(.*\)"/\1/p' "$TFVARS")
  ami=$(aws ssm get-parameter --region "$regiao" --name "$AMI_SSM_PARAMETER" --query Parameter.Value --output text)
  sed -i.bak -E "s#^(ami_id *= *\")[^\"]*(\")#\1$ami\2#" "$TFVARS"
  rm -f "$TFVARS.bak"
  echo "Criado com a AMI atual de $AMI_SSM_PARAMETER ($ami), fixada nesse arquivo."
fi
grep -q '<' "$TFVARS" && { echo "terraform.tfvars ainda tem placeholders <...>" >&2; exit 1; }
chave_pub=$(sed -n 's/^ssh_public_key_path *= *"\(.*\)"/\1/p' "$TFVARS"); chave_pub="${chave_pub/#\~/$HOME}"
[ -f "$chave_pub" ] && [ -f "${chave_pub%.pub}" ] || { echo "Par de chaves SSH não encontrado: $chave_pub" >&2; exit 1; }
if gravar_my_ip; then echo "my_ip_cidr atualizado para o IP público atual"; else echo "my_ip_cidr já é o IP atual"; fi
log "Pronto"
