#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
work=$(mktemp -d)
export SERVER_PORT=39020 FRONTEND_PORT=39021
export SPRING_DATA_MONGODB_URI=mongodb://127.0.0.1:37137/catalog
export COMPOSE_PROJECT_NAME="catalog-inicio-$$"
export COMPOSE_FILE="$work/compose.yaml"

cleanup() {
    if [[ $? != 0 ]]; then tail -30 "$work"/.catalog/*.log || true; fi
    ./run-app.sh parar || true
    docker compose down --volumes
    rm -rf "$work"
}

image=$(cd backend && docker compose -f compose.yaml config --images mongo)
cat > "$COMPOSE_FILE" <<EOF
services:
  mongo:
    image: $image
    ports: ["127.0.0.1:37137:27017"]
    volumes: [dados:/data/db]
volumes:
  dados:
EOF
cp run-app.sh "$work/"
ln -s "$PWD/backend" "$work/backend"
mkdir "$work/frontend"
cp -R frontend/{src,public,package*.json,tsconfig.json,index.html,vite.config.ts} "$work/frontend/"
cd "$work"
trap cleanup EXIT

check_catalog() {
    curl -fsS "http://localhost:$FRONTEND_PORT/" | grep -q 'id="root"'
    curl -fsS -i -H "Origin: http://localhost:$FRONTEND_PORT" "http://localhost:$SERVER_PORT/products" |
        grep -qi "Access-Control-Allow-Origin: http://localhost:$FRONTEND_PORT"
}

mongo() {
    docker compose exec -T mongo mongosh --quiet catalog --eval "$1"
}

./run-app.sh
check_catalog
if ./run-app.sh iniciar; then exit 1; fi
mongo 'db.products.insertOne({_id:"teste"}); db.getSiblingDB("outro").products.insertOne({_id:1})'
./run-app.sh reiniciar
[[ "$(mongo 'db.products.countDocuments()')" == 1 ]]
if ./run-app.sh zerar; then exit 1; fi
if SPRING_DATA_MONGODB_URI=mongodb://localhost:37137/outro ./run-app.sh zerar --confirmar; then exit 1; fi
if SPRING_DATA_MONGODB_URI=mongodb://localhost:37138/catalog ./run-app.sh zerar --confirmar; then exit 1; fi
[[ "$(mongo 'db.products.countDocuments()')" == 1 ]]
./run-app.sh zerar --confirmar
[[ "$(mongo 'db.products.countDocuments()')" == 0 ]]
[[ "$(mongo 'db.getSiblingDB("outro").products.countDocuments()')" == 1 ]]
check_catalog
./run-app.sh parar
if curl -s --max-time 2 "http://localhost:$SERVER_PORT/actuator/health" ||
   curl -s --max-time 2 "http://localhost:$FRONTEND_PORT/"; then
    exit 1
fi
[[ -z "$(docker compose ps --status running -q mongo)" ]]
./run-app.sh zerar --confirmar
[[ -z "$(docker compose ps --status running -q mongo)" ]]
echo "OK: início, reinício, limpeza e parada."

docker compose up -d mongo
./run-app.sh iniciar
check_catalog
./run-app.sh parar
[[ -n "$(docker compose ps --status running -q mongo)" ]]
echo "OK: o script preservou o MongoDB que já estava ativo."
