#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
work=$(mktemp -d)
export SERVER_PORT=39020 FRONTEND_PORT=39021
export SPRING_DATA_MONGODB_URI=mongodb://127.0.0.1:37137/catalog_test
export COMPOSE_PROJECT_NAME="catalog-inicio-$$"
export COMPOSE_FILE="$work/compose.yaml"
pid=

cleanup() {
    if [[ -n "$pid" ]]; then
        kill -TERM "$pid" 2>/dev/null || true
        wait "$pid" || true
    fi
    docker compose down --volumes
    rm -f "$work/compose.yaml" "$work/inicio.log"
    rmdir "$work"
}

image=$(cd backend && docker compose -f compose.yaml config --images mongo)
cat > "$COMPOSE_FILE" <<EOF
services:
  mongo:
    image: $image
    ports: ["127.0.0.1:37137:27017"]
    tmpfs: [/data/db]
EOF
trap cleanup EXIT

start_catalog() {
    set -m
    ./iniciar.sh > "$work/inicio.log" 2>&1 &
    pid=$!
    set +m
    local deadline=$((SECONDS + 420))
    until grep -q 'Catálogo pronto!' "$work/inicio.log"; do
        if ! kill -0 "$pid" 2>/dev/null || (( SECONDS >= deadline )); then
            cat "$work/inicio.log" >&2
            exit 1
        fi
        sleep 1
    done
    curl -fsS "http://localhost:$FRONTEND_PORT/" | grep -q 'id="root"'
    curl -fsS -i -H "Origin: http://localhost:$FRONTEND_PORT" "http://localhost:$SERVER_PORT/products" |
        grep -qi "Access-Control-Allow-Origin: http://localhost:$FRONTEND_PORT"
}

stop_catalog() {
    kill -INT "$pid"
    wait "$pid" || [[ "$?" == 130 ]]
    pid=
    if curl -s --max-time 2 "http://localhost:$SERVER_PORT/actuator/health" ||
       curl -s --max-time 2 "http://localhost:$FRONTEND_PORT/"; then
        echo "A API ou a interface continuou em execução após Ctrl+C." >&2
        exit 1
    fi
}

start_catalog
stop_catalog
[[ -z "$(docker compose ps --status running -q mongo)" ]]
echo "OK: o script encerrou os três serviços."

docker compose up -d mongo
start_catalog
stop_catalog
[[ -n "$(docker compose ps --status running -q mongo)" ]]
echo "OK: o script preservou o MongoDB que já estava ativo."
