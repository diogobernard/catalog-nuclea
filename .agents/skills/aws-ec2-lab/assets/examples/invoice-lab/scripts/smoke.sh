#!/usr/bin/env bash
# POST de uma solicitação pela entrada pública e acompanhamento até a nota emitida.
source "$(dirname "$0")/lib.sh"

BASE="http://$(server_ip)"
CLIENTE="${CLIENTE:-$(uuidgen | tr 'A-Z' 'a-z')}"
CHAVE=$(uuidgen | tr 'A-Z' 'a-z')
# CPF de teste público (fictício), o mesmo de docs/exemplos/solicitacoes.http.
BODY='{"recipient":{"person_type":"FISICA","document":"52998224725"},
"items":[{"code":"SKU-001","description":"Teclado","unit_price":250.00,"quantity":2}],
"freight_value":30.00,"addresses":[{"purpose":"ENTREGA","region":"SUDESTE"}]}'

log "POST $BASE/issuance-requests"
resp=$(curl -sS -D - -o /tmp/invoice-lab-post.json -X POST "$BASE/issuance-requests" \
  -H 'Content-Type: application/json' -H "X-Client-Id: $CLIENTE" -H "Idempotency-Key: $CHAVE" --data "$BODY")
echo "$resp" | head -1
location=$(echo "$resp" | awk 'tolower($1)=="location:" {print $2}' | tr -d '\r')
[ -n "$location" ] || { cat /tmp/invoice-lab-post.json; exit 1; }
case "$location" in http*) url="$location" ;; *) url="$BASE$location" ;; esac

for _ in $(seq 1 30); do
  body=$(curl -sS "$url" -H "X-Client-Id: $CLIENTE")
  status=$(echo "$body" | jq -r '.status // empty')
  echo "status=$status"
  [ "$status" = "EMITIDA" ] && { echo "$body" | jq .; exit 0; }
  sleep 2
done
echo "Nota não chegou a EMITIDA" >&2; exit 1
