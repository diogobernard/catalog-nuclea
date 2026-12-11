#!/usr/bin/env bash
# PostgreSQL primário e réplica, Kafka, migrations (Flyway), permissões do CDC e da monitoração.
source "$(dirname "$0")/lib.sh"

sync_manifests() {
  COPYFILE_DISABLE=1 tar --no-xattrs -C "$INFRA_DIR" -cf - k8s connect helm | on_server "mkdir -p ~/$REMOTE_DIR && tar -xf - -C ~/$REMOTE_DIR"
}

wait_ready() { kc -n "$NAMESPACE" rollout status "deploy/$1" --timeout="${2:-300s}"; }

run_job() {
  local job="$1" file="$2"
  kc -n "$NAMESPACE" delete job "$job" --ignore-not-found >/dev/null
  on_server "sudo k3s kubectl apply -f ~/$REMOTE_DIR/k8s/$file"
  if ! kc -n "$NAMESPACE" wait --for=condition=complete "job/$job" --timeout=300s; then
    kc -n "$NAMESPACE" logs "job/$job" --tail=50 || true
    echo "Job $job falhou" >&2; exit 1
  fi
  kc -n "$NAMESPACE" logs "job/$job" --tail=15
}

# O SQL vai por stdin: argumentos passados pelo SSH perdem as aspas.
psql_primary() { kc -n "$NAMESPACE" exec -i deploy/postgres-primary -- psql -U notafiscal -d notafiscal -v ON_ERROR_STOP=1 -tA; }
psql_replica() { kc -n "$NAMESPACE" exec -i deploy/postgres-replica -- psql -U notafiscal -d notafiscal -v ON_ERROR_STOP=1 -tA; }

log "Sincronizando manifests"
sync_manifests
on_server "sudo k3s kubectl apply -f ~/$REMOTE_DIR/k8s/00-namespace.yaml"

log "PostgreSQL primário"
on_server "sudo k3s kubectl -n $NAMESPACE create configmap postgres-primary-init \
  --from-file=10-replication.sh=/dev/stdin --dry-run=client -o yaml | sudo k3s kubectl apply -f -" \
  < "$REPO_DIR/docker/postgres-replica/primary-init.sh"
on_server "sudo k3s kubectl apply -f ~/$REMOTE_DIR/k8s/10-postgres-primary.yaml"
wait_ready postgres-primary

log "PostgreSQL réplica"
on_server "sudo k3s kubectl apply -f ~/$REMOTE_DIR/k8s/11-postgres-replica.yaml"
wait_ready postgres-replica 600s

log "Kafka"
on_server "sudo k3s kubectl apply -f ~/$REMOTE_DIR/k8s/20-kafka.yaml"
wait_ready kafka

log "Migrations"
COPYFILE_DISABLE=1 tar --no-xattrs -C "$REPO_DIR/migrations/postgresql/notafiscal" -cf - . \
  | on_server "rm -rf ~/$REMOTE_DIR/migrations && mkdir -p ~/$REMOTE_DIR/migrations && tar -xf - -C ~/$REMOTE_DIR/migrations && \
    sudo k3s kubectl -n $NAMESPACE create configmap flyway-migrations --from-file=\$HOME/$REMOTE_DIR/migrations \
    --dry-run=client -o yaml | sudo k3s kubectl apply -f -"
run_job flyway-migrate 30-flyway-job.yaml
run_job cdc-grants 31-cdc-grants-job.yaml
run_job monitor-grants 32-monitor-grants-job.yaml

log "Validações"
echo "SELECT 'flyway', version, success FROM invoice_service.flyway_schema_history ORDER BY installed_rank" | psql_primary
echo "SELECT 'replicacao', application_name, state, sync_state FROM pg_stat_replication" | psql_primary
echo "SHOW wal_level" | psql_primary
echo "SELECT 'replica_em_recovery', pg_is_in_recovery()" | psql_replica
echo "SELECT 'tabelas_na_replica', count(*) FROM information_schema.tables WHERE table_schema = 'invoice_service'" | psql_replica
kc -n "$NAMESPACE" exec deploy/kafka -- env -u KAFKA_JMX_OPTS /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 \
  --create --if-not-exists --topic lab.smoke --partitions 1 --replication-factor 1
echo "ok-$(date +%s)" | kc -n "$NAMESPACE" exec -i deploy/kafka -- env -u KAFKA_JMX_OPTS /opt/kafka/bin/kafka-console-producer.sh \
  --bootstrap-server localhost:9092 --topic lab.smoke
kc -n "$NAMESPACE" exec deploy/kafka -- env -u KAFKA_JMX_OPTS /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 \
  --topic lab.smoke --from-beginning --max-messages 1 --timeout-ms 15000
