#!/usr/bin/env bash
# Prepara a máquina do operador antes de subir o laboratório. Nada daqui vai para o Git:
#   - confere ferramentas e a sessão AWS;
#   - cria $LAB_SECRETS_DIR e pede, sem eco, os segredos que faltarem, validando cada um;
#   - cria infra/terraform.tfvars a partir do exemplo, se faltar, e grava o IP público atual.
# Uso: scripts/00-preparar.sh [--build-imagem]   (--build-imagem também exige Docker)
source "$(dirname "$0")/lib.sh"

GHCR_USER="${GHCR_USER:-diogobernard}"
GHCR_REPO="${GHCR_REPO:-$GHCR_USER/invoice-service}"
BUILD=false; [ "${1:-}" = "--build-imagem" ] && BUILD=true

log "Ferramentas"
faltando=()
for cmd in aws terraform jq curl ssh openssl java; do command -v "$cmd" >/dev/null || faltando+=("$cmd"); done
$BUILD && { command -v docker >/dev/null && docker info >/dev/null 2>&1 || faltando+=("docker (em execução)"); }
[ ${#faltando[@]} -eq 0 ] || { echo "Instale ou inicie: ${faltando[*]}" >&2; exit 1; }
echo "ok"

log "Sessão AWS"
if ! conta=$(aws sts get-caller-identity --query Account --output text 2>/dev/null); then
  echo "Sem sessão AWS válida. Rode 'aws login' (ou configure o perfil) e repita." >&2; exit 1
fi
echo "conta $conta"

log "Segredos em $LAB_SECRETS_DIR"
mkdir -p "$LAB_SECRETS_DIR" && chmod 700 "$LAB_SECRETS_DIR"

validar_ghcr() {
  printf 'user = "%s:%s"\n' "$GHCR_USER" "$(tr -d '\r\n' < "$LAB_SECRETS_DIR/ghcr-token")" \
    | curl -fsS -m 15 -K - -o /dev/null "https://ghcr.io/token?scope=repository:$GHCR_REPO:pull"
}
validar_nr_user() {
  nerdgraph_lab '{ actor { user { id } } }' | jq -e '.data.actor.user.id' >/dev/null
}
validar_nr_conta() {
  nerdgraph_lab 'query($a: Int!) { actor { account(id: $a) { id } } }' \
    "$(jq -n --argjson a "$(tr -dc '0-9' < "$LAB_SECRETS_DIR/newrelic-account-id")" '{a: $a}')" \
    | jq -e '.data.actor.account.id' >/dev/null
}

[ -s "$LAB_SECRETS_DIR/ghcr-token" ] || pedir_segredo ghcr-token \
  "Token GitHub (read:packages; write:packages se for usar --build-imagem)"
validar_ghcr && echo "ghcr-token: ok" || { echo "ghcr-token recusado pelo GHCR para $GHCR_REPO" >&2; exit 1; }

[ -s "$LAB_SECRETS_DIR/newrelic-license-key" ] || pedir_segredo newrelic-license-key \
  "New Relic: license key de ingestão (tipo INGEST - LICENSE)"
[ "$(tr -d '\r\n' < "$LAB_SECRETS_DIR/newrelic-license-key" | wc -c | tr -d ' ')" -eq 40 ] \
  && echo "newrelic-license-key: formato ok" || { echo "newrelic-license-key deveria ter 40 caracteres" >&2; exit 1; }

if [ ! -s "$LAB_SECRETS_DIR/newrelic-user-api-key" ]; then
  echo "A User API key cria os dashboards. Em one.newrelic.com/api-keys: Create a key, tipo User, copie a chave NRAK-."
  pedir_segredo newrelic-user-api-key "New Relic: User API key (NRAK-...)"
fi
validar_nr_user && echo "newrelic-user-api-key: ok" || { echo "User API key recusada pelo New Relic" >&2; exit 1; }

if [ ! -s "$LAB_SECRETS_DIR/newrelic-account-id" ]; then
  read -rp "New Relic: ID numérico da conta (aparece em account= na URL): " conta_nr
  (umask 077; printf '%s\n' "$(tr -dc '0-9' <<< "$conta_nr")" > "$LAB_SECRETS_DIR/newrelic-account-id")
fi
validar_nr_conta && echo "newrelic-account-id: ok" || { echo "A User API key não acessa essa conta" >&2; exit 1; }

log "terraform.tfvars"
TFVARS="$INFRA_DIR/terraform.tfvars"
if [ ! -f "$TFVARS" ]; then
  cp "$INFRA_DIR/terraform.tfvars.example" "$TFVARS"
  read -rp "Chave SSH pública (ex.: ~/.ssh/minha-chave.pub): " chave
  sed -i.bak -E "s#^(ssh_public_key_path *= *\")[^\"]*(\")#\1$chave\2#" "$TFVARS"
  regiao=$(sed -n 's/^aws_region *= *"\(.*\)"/\1/p' "$TFVARS")
  ami=$(aws ssm get-parameter --region "$regiao" --name /aws/service/ami-amazon-linux-latest/al2023-ami-kernel-default-arm64 \
    --query Parameter.Value --output text)
  sed -i.bak -E "s#^(ami_id *= *\")[^\"]*(\")#\1$ami\2#" "$TFVARS"
  rm -f "$TFVARS.bak"
  echo "Criado com a AMI Amazon Linux 2023 ARM64 atual ($ami). Ela fica fixada nesse arquivo."
fi
grep -q '<' "$TFVARS" && { echo "terraform.tfvars ainda tem placeholders <...>" >&2; exit 1; }
chave_pub=$(sed -n 's/^ssh_public_key_path *= *"\(.*\)"/\1/p' "$TFVARS"); chave_pub="${chave_pub/#\~/$HOME}"
[ -f "$chave_pub" ] && [ -f "${chave_pub%.pub}" ] || { echo "Par de chaves SSH não encontrado: $chave_pub" >&2; exit 1; }
if gravar_my_ip; then echo "my_ip_cidr atualizado para o IP público atual"; else echo "my_ip_cidr já é o IP atual"; fi

log "Pronto"
