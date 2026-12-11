#!/usr/bin/env bash
# New Relic Kubernetes (nri-bundle) com integrações Kafka (broker, tópicos, lag) e PostgreSQL.
source "$(dirname "$0")/lib.sh"

HELM_VERSION="${HELM_VERSION:-v3.19.0}"
log "Helm $HELM_VERSION no server"
on_server "command -v helm >/dev/null || { curl -fsSL https://get.helm.sh/helm-$HELM_VERSION-linux-arm64.tar.gz -o /tmp/helm.tgz && \
  tar -xzf /tmp/helm.tgz -C /tmp && sudo install -m 755 /tmp/linux-arm64/helm /usr/local/bin/helm; }; helm version --short"

COPYFILE_DISABLE=1 tar --no-xattrs -C "$INFRA_DIR" -cf - helm k8s | on_server "mkdir -p ~/$REMOTE_DIR && tar -xf - -C ~/$REMOTE_DIR"
# Consultas próprias do PostgreSQL, montadas no agente (ver helm/observabilidade-values.yaml).
on_server "sudo k3s kubectl apply -f ~/$REMOTE_DIR/k8s/70-postgres-custom-queries.yaml"
CHART_VERSION="${NRI_BUNDLE_VERSION:-$(cat "$INFRA_DIR/nri-bundle-version" 2>/dev/null || true)}"
on_server "sudo helm --kubeconfig /etc/rancher/k3s/k3s.yaml repo add newrelic https://helm-charts.newrelic.com >/dev/null 2>&1 || true; \
  sudo helm --kubeconfig /etc/rancher/k3s/k3s.yaml repo update newrelic >/dev/null"
if [ -z "$CHART_VERSION" ]; then
  CHART_VERSION=$(on_server "sudo helm --kubeconfig /etc/rancher/k3s/k3s.yaml search repo newrelic/nri-bundle -o json" | jq -r '.[0].version')
  echo "$CHART_VERSION" > "$INFRA_DIR/nri-bundle-version"
fi
log "nri-bundle $CHART_VERSION"
on_server "sudo helm --kubeconfig /etc/rancher/k3s/k3s.yaml upgrade --install newrelic-bundle newrelic/nri-bundle \
  --namespace newrelic --version $CHART_VERSION -f ~/$REMOTE_DIR/helm/observabilidade-values.yaml --wait --timeout 10m"
kc -n newrelic get pods -o wide
