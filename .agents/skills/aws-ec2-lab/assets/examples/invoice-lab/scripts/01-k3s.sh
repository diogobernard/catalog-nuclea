#!/usr/bin/env bash
# Instala o K3s (server + agentes) na versão fixada e aplica as labels "funcao" do inventário.
# O token de adesão vai do server para cada agente por pipe, sem ser impresso.
source "$(dirname "$0")/lib.sh"

K3S_VERSION="${K3S_VERSION:-$(cat "$INFRA_DIR/k3s-version" 2>/dev/null || true)}"
if [ -z "$K3S_VERSION" ]; then
  K3S_VERSION=$(curl -fsSL -o /dev/null -w '%{url_effective}' https://update.k3s.io/v1-release/channels/stable | sed 's#.*/##')
  [ -n "$K3S_VERSION" ] || { echo "Não foi possível resolver a versão stable do K3s" >&2; exit 1; }
  echo "$K3S_VERSION" > "$INFRA_DIR/k3s-version"
fi
log "K3s $K3S_VERSION"

SERVER=$(tf_output server_name | jq -r .)
SERVER_PRIVATE_IP=$(tf_output server_private_ip | jq -r .)

install_k3s() {
  local node="$1" mode="$2"
  on_node "$node" "sudo test -x /usr/local/bin/k3s && /usr/local/bin/k3s --version | head -1" 2>/dev/null \
    | grep -q "${K3S_VERSION%%+*}" && { echo "$node: K3s já instalado"; return; }
  on_node "$node" "curl -sfL https://get.k3s.io -o /tmp/k3s-install.sh && \
    sudo INSTALL_K3S_VERSION='$K3S_VERSION' sh /tmp/k3s-install.sh $mode"
}

log "Server $SERVER"
printf 'node-name: %s\nwrite-kubeconfig-mode: "0600"\ntls-san:\n  - %s\n' "$SERVER" "$SERVER_PRIVATE_IP" \
  | on_server "sudo mkdir -p /etc/rancher/k3s && sudo install -m 600 /dev/stdin /etc/rancher/k3s/config.yaml"
install_k3s "$SERVER" server

for node in $(tf_output private_ips | jq -r 'keys[]'); do
  [ "$node" = "$SERVER" ] && continue
  log "Agente $node"
  on_server "sudo cat /var/lib/rancher/k3s/server/node-token" \
    | { read -r token; printf 'server: https://%s:6443\ntoken: %s\nnode-name: %s\n' "$SERVER_PRIVATE_IP" "$token" "$node"; } \
    | on_node "$node" "sudo mkdir -p /etc/rancher/k3s && sudo install -m 600 /dev/stdin /etc/rancher/k3s/config.yaml"
  install_k3s "$node" agent
done

log "Aguardando nós Ready"
total=$(tf_output private_ips | jq 'length')
for _ in $(seq 1 60); do
  ready=$(kc get nodes --no-headers 2>/dev/null | awk '$2=="Ready"' | wc -l | tr -d ' ')
  [ "$ready" = "$total" ] && break
  sleep 5
done
[ "$ready" = "$total" ] || { kc get nodes; echo "Nem todos os nós ficaram Ready" >&2; exit 1; }

log "Labels"
for node in $(tf_output private_ips | jq -r 'keys[]'); do
  kc label node "$node" "funcao=$node" --overwrite >/dev/null
done
kc label node "$SERVER" svccontroller.k3s.cattle.io/enablelb=true --overwrite >/dev/null
kc get nodes -L funcao -o wide
