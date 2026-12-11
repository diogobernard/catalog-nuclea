#!/usr/bin/env bash
# Funções compartilhadas pelos scripts do laboratório. Segredos ficam em LAB_SECRETS_DIR
# (fora do Git) e só trafegam por stdin; nada aqui imprime valores sensíveis.
set -euo pipefail

INFRA_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
REPO_DIR="$(cd "$INFRA_DIR/.." && pwd)"
LAB_SECRETS_DIR="${LAB_SECRETS_DIR:-$HOME/.config/invoice-lab}"
NAMESPACE=invoice-lab
REMOTE_DIR=invoice-lab
SSH_USER=ec2-user

tf_output() { terraform -chdir="$INFRA_DIR" output -json "$1"; }

ssh_key() {
  local pub
  pub=$(sed -n 's/^ssh_public_key_path *= *"\(.*\)"/\1/p' "$INFRA_DIR/terraform.tfvars")
  pub="${pub/#\~/$HOME}"
  echo "${pub%.pub}"
}

# known_hosts próprio do laboratório: IPs privados se repetem entre recriações.
SSH_OPTS=(-o StrictHostKeyChecking=accept-new -o "UserKnownHostsFile=$LAB_SECRETS_DIR/known_hosts" -o ServerAliveInterval=30 -o LogLevel=ERROR)

server_ip() { tf_output server_public_ip | jq -r .; }
private_ip() { tf_output private_ips | jq -r --arg n "$1" '.[$n]'; }
public_ip() { tf_output public_ips | jq -r --arg n "$1" '.[$n] // empty'; }

# Executa um comando em um nó: direto quando tem IP público, via server quando privado.
on_node() {
  local node="$1"; shift
  local key ip
  key=$(ssh_key)
  ip=$(public_ip "$node")
  if [ -n "$ip" ]; then
    ssh -i "$key" "${SSH_OPTS[@]}" "$SSH_USER@$ip" "$@"
  else
    ssh -i "$key" "${SSH_OPTS[@]}" \
      -o ProxyCommand="ssh -i $key -o StrictHostKeyChecking=accept-new -o UserKnownHostsFile=$LAB_SECRETS_DIR/known_hosts -o LogLevel=ERROR -W %h:%p $SSH_USER@$(server_ip)" \
      "$SSH_USER@$(private_ip "$node")" "$@"
  fi
}

on_server() { on_node "$(tf_output server_name | jq -r .)" "$@"; }

kc() { on_server sudo k3s kubectl "$@"; }

# Aplica no cluster um manifesto lido do stdin.
kc_apply_stdin() { on_server sudo k3s kubectl apply -f - ; }

secret_file() {
  local f="$LAB_SECRETS_DIR/$1"
  [ -s "$f" ] || { echo "Arquivo de segredo ausente: $f" >&2; return 1; }
  echo "$f"
}

log() { printf '\n==> %s\n' "$*"; }

# IP público atual do operador. Nunca é impresso: só vai para terraform.tfvars (fora do Git).
ip_publico_atual() {
  local ip
  ip=$(curl -fsS -m 10 https://checkip.amazonaws.com | tr -d '[:space:]')
  [[ "$ip" =~ ^[0-9]+\.[0-9]+\.[0-9]+\.[0-9]+$ ]] || { echo "Não foi possível descobrir o IP público" >&2; return 1; }
  echo "$ip"
}

# Grava o IP atual em my_ip_cidr. Retorna 0 se mudou e 1 se já estava igual.
gravar_my_ip() {
  local atual configurado
  atual=$(ip_publico_atual)
  configurado=$(sed -n 's/^my_ip_cidr *= *"\(.*\)\/32"/\1/p' "$INFRA_DIR/terraform.tfvars")
  [ "$atual" != "$configurado" ] || return 1
  sed -i.bak -E "s#^(my_ip_cidr *= *\")[^\"]*(\")#\1$atual/32\2#" "$INFRA_DIR/terraform.tfvars"
  rm -f "$INFRA_DIR/terraform.tfvars.bak"
}

# Grava um segredo lido sem eco do terminal, com permissão 600.
pedir_segredo() {
  local arquivo="$1" pergunta="$2" valor
  read -rsp "$pergunta: " valor; echo
  [ -n "$valor" ] || { echo "Valor vazio" >&2; return 1; }
  (umask 077; printf '%s' "$valor" > "$LAB_SECRETS_DIR/$arquivo")
}

# Consulta o NerdGraph com a User API key sem colocá-la na linha de comando.
nerdgraph_lab() {
  local query="$1" vars="${2:-null}" headers
  headers=$(mktemp); chmod 600 "$headers"
  printf 'API-Key: %s\nContent-Type: application/json\n' "$(tr -d '\r\n ' < "$(secret_file newrelic-user-api-key)")" > "$headers"
  jq -n --arg q "$query" --argjson v "$vars" '{query: $q} + (if $v then {variables: $v} else {} end)' \
    | curl -sS -H @"$headers" --data-binary @- "${NERDGRAPH_URL:-https://api.newrelic.com/graphql}"
  rm -f "$headers"
}
