#!/usr/bin/env bash
# Build linux/arm64 do commit atual e push para o GHCR privado. Grava a referência por digest
# em infra/app-image para o deploy. Requer Docker em execução e $LAB_SECRETS_DIR/ghcr-token
# com write:packages. O agente Java do New Relic é baixado se faltar.
source "$(dirname "$0")/lib.sh"

GHCR_USER="${GHCR_USER:-diogobernard}"
REPO="ghcr.io/$GHCR_USER/invoice-service"
SHA=$(git -C "$REPO_DIR" rev-parse --short=12 HEAD)
DIRTY=$(git -C "$REPO_DIR" status --porcelain -- app domain migrations build-logic gradle Dockerfile | grep -q . && echo "-dirty" || true)
TAG="lab-$SHA$DIRTY"

# Agente Java do New Relic (binário fora do Git): baixado na versão de infra/apm-java-agent-version.
AGENT_VERSION=$(tr -d '[:space:]' < "$INFRA_DIR/apm-java-agent-version")
versao_agente() { unzip -p "$REPO_DIR/newrelic/newrelic.jar" META-INF/MANIFEST.MF 2>/dev/null | sed -n 's/^Implementation-Version: *//p' | tr -d '\r'; }
if [ ! -f "$REPO_DIR/newrelic/newrelic.jar" ]; then
  log "Baixando agente Java New Relic $AGENT_VERSION"
  tmp=$(mktemp -d); trap 'rm -rf "$tmp"' EXIT
  curl -fsSL -o "$tmp/agente.zip" \
    "https://download.newrelic.com/newrelic/java-agent/newrelic-agent/$AGENT_VERSION/newrelic-java-$AGENT_VERSION.zip"
  unzip -q -o "$tmp/agente.zip" -d "$REPO_DIR"
fi
[ "$(versao_agente)" = "$AGENT_VERSION" ] || {
  echo "newrelic/newrelic.jar é a versão $(versao_agente), mas infra/apm-java-agent-version pede $AGENT_VERSION." >&2
  echo "Remova a pasta newrelic/ (o script baixa a versão fixada) ou ajuste o arquivo de versão." >&2
  exit 1
}
tr -d '\r\n' < "$(secret_file ghcr-token)" | docker login ghcr.io -u "$GHCR_USER" --password-stdin >/dev/null

log "Build $REPO:$TAG (linux/arm64)"
docker buildx build --platform linux/arm64 -t "$REPO:$TAG" --push \
  --metadata-file "$LAB_SECRETS_DIR/.build-metadata.json" "$REPO_DIR"
DIGEST=$(jq -r '."containerimage.digest"' "$LAB_SECRETS_DIR/.build-metadata.json")
echo "$REPO@$DIGEST" > "$INFRA_DIR/app-image"
echo "Imagem: $REPO:$TAG -> $(cat "$INFRA_DIR/app-image")"
