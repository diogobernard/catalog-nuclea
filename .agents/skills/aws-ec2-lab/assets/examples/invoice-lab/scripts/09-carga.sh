#!/usr/bin/env bash
# Carga remota de POST contra a API pública do laboratório, a partir da máquina do operador.
# Usa PostIngressPooledLoadSimulation: N conexões keep-alive (padrão 300) e vazão limitada a
# 1.000 req/s. Redes domésticas não abrem 1.000 conexões novas por segundo; sem o limite, a maior
# parte das conexões nem chega à AWS.
# Uso: scripts/09-carga.sh [requisições=10000] [conexões=300]
# A latência do lado do laboratório fica no dashboard "invoice-lab · Entrada HTTP (Traefik)".
source "$(dirname "$0")/lib.sh"

REQUISICOES="${1:-10000}"
CONEXOES="${2:-300}"

bash "$INFRA_DIR/scripts/atualizar-ip.sh"
BASE="http://$(tf_output server_public_ip | jq -r .)"
codigo=$(curl -s -m 10 -o /dev/null -w '%{http_code}' -H "X-Client-Id: $(uuidgen)" "$BASE/invoices/0" || true)
[ "$codigo" != "000" ] || { echo "API inacessível em $BASE" >&2; exit 1; }

log "Carga: $REQUISICOES POSTs, $CONEXOES conexões, início $(date -u +%H:%M:%S) UTC"
cd "$REPO_DIR"
./gradlew :app:gatlingRun --non-interactive \
  --simulation com.db.invoice_service.load.PostIngressPooledLoadSimulation \
  -Dload.requests="$REQUISICOES" -Dload.maxConexoes="$CONEXOES" \
  -Dapi.baseUrl="$BASE" -Dload.client="aws-lab-$REQUISICOES-$CONEXOES-$(date +%s)" 2>&1 \
  | sed -n '/Global Information/,/^=====/p;/Reports generated/p;/^Global:/p' || true
log "Fim $(date -u +%H:%M:%S) UTC. A latência do Gatling inclui a internet; a do laboratório está no dashboard do Traefik."
