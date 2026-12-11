#!/usr/bin/env bash
# API de escrita, API de leitura, worker e rotas Traefik. Requer 04-connect.sh e 05-imagem.sh.
source "$(dirname "$0")/lib.sh"

APP_IMAGE="${APP_IMAGE:-$(cat "$INFRA_DIR/app-image")}"
log "Apps ($APP_IMAGE)"
COPYFILE_DISABLE=1 tar --no-xattrs -C "$INFRA_DIR" -cf - k8s | on_server "mkdir -p ~/$REMOTE_DIR && tar -xf - -C ~/$REMOTE_DIR"
on_server "sed 's#__APP_IMAGE__#$APP_IMAGE#' ~/$REMOTE_DIR/k8s/50-apps.yaml | sudo k3s kubectl apply -f - && \
  sudo k3s kubectl apply -f ~/$REMOTE_DIR/k8s/05-traefik-config.yaml -f ~/$REMOTE_DIR/k8s/60-ingress.yaml"
for app in api-write api-read worker; do
  kc -n "$NAMESPACE" rollout status "deploy/invoice-$app" --timeout=420s
done
kc -n "$NAMESPACE" get pods -o wide
