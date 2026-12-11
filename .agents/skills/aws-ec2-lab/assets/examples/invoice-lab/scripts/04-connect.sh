#!/usr/bin/env bash
# Kafka Connect + Debezium e o conector da outbox. Requer 03-dados.sh concluído.
source "$(dirname "$0")/lib.sh"

DEBEZIUM_IMAGE="${DEBEZIUM_IMAGE:-$(cat "$INFRA_DIR/debezium-image" 2>/dev/null || echo quay.io/debezium/connect:3.4)}"
log "Connect ($DEBEZIUM_IMAGE)"
COPYFILE_DISABLE=1 tar --no-xattrs -C "$INFRA_DIR" -cf - k8s connect | on_server "mkdir -p ~/$REMOTE_DIR && tar -xf - -C ~/$REMOTE_DIR"
on_server "sed 's#__DEBEZIUM_IMAGE__#$DEBEZIUM_IMAGE#' ~/$REMOTE_DIR/k8s/40-connect.yaml | sudo k3s kubectl apply -f -"
kc -n "$NAMESPACE" rollout status deploy/connect --timeout=420s

# Comando remoto em uma única string para o header chegar inteiro ao curl.
connect_api() { on_server "sudo k3s kubectl -n $NAMESPACE exec -i deploy/connect -- curl -sS -H 'Content-Type: application/json' $*"; }

log "Plugins"
connect_api localhost:8083/connector-plugins | jq -r '.[].class' | grep -E 'PostgresConnector'

log "Conector invoice-outbox-connector (PUT idempotente)"
jq '.config' "$INFRA_DIR/connect/invoice-outbox-connector.json" \
  | connect_api -X PUT --data @- localhost:8083/connectors/invoice-outbox-connector/config \
  | jq '{name, tasks: (.tasks | length)}'

for _ in $(seq 1 30); do
  status=$(connect_api localhost:8083/connectors/invoice-outbox-connector/status)
  [ "$(echo "$status" | jq -r '.connector.state + "/" + (.tasks[0].state // "")')" = "RUNNING/RUNNING" ] && break
  sleep 3
done
echo "$status" | jq '{connector: .connector.state, tasks: [.tasks[] | {id, state, trace: (.trace // "" | .[0:300])}]}'
echo "SELECT slot_name, plugin, slot_type, active, wal_status FROM pg_replication_slots" \
  | kc -n "$NAMESPACE" exec -i deploy/postgres-primary -- psql -U notafiscal -d notafiscal -tA
