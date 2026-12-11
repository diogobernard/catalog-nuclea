#!/usr/bin/env bash
# Cria ou atualiza no New Relic os dashboards de infra/dashboards/*.json via NerdGraph e confere
# se cada consulta retorna dados. Arquivos esperados em $LAB_SECRETS_DIR:
#   newrelic-user-api-key  User API key (NRAK-...) da conta; a license key de ingestão não serve
#   newrelic-account-id    ID numérico da conta
# Contas na região UE: NERDGRAPH_URL=https://api.eu.newrelic.com/graphql
source "$(dirname "$0")/lib.sh"

NERDGRAPH_URL="${NERDGRAPH_URL:-https://api.newrelic.com/graphql}"
ACCOUNT_ID=$(tr -dc '0-9' < "$(secret_file newrelic-account-id)")
KEY_FILE=$(secret_file newrelic-user-api-key)

# A chave vai em um arquivo de headers temporário, fora da linha de comando do curl.
HEADERS=$(mktemp)
trap 'rm -f "$HEADERS"' EXIT
chmod 600 "$HEADERS"
printf 'API-Key: %s\nContent-Type: application/json\n' "$(tr -d '\r\n' < "$KEY_FILE")" > "$HEADERS"

nerdgraph() {
  local query="$1" vars="${2:-}"
  [ -n "$vars" ] || vars='{}'
  jq -n --arg q "$query" --argjson v "$vars" '{query: $q, variables: $v}' \
    | curl -sS --fail-with-body -H @"$HEADERS" --data-binary @- "$NERDGRAPH_URL"
}

find_dashboard() {
  local name="$1"
  nerdgraph 'query($q: String!) { actor { entitySearch(query: $q) { results { entities { guid name } } } } }' \
    "$(jq -n --arg q "type = 'DASHBOARD' AND accountId = '$ACCOUNT_ID' AND name = '$name'" '{q: $q}')" \
    | jq -r --arg n "$name" '[.data.actor.entitySearch.results.entities[]? | select(.name == $n) | .guid][0] // empty'
}

publish_dashboard() {
  local file="$1" name guid dashboard result
  name=$(jq -r .name "$file")
  dashboard=$(jq --argjson a "$ACCOUNT_ID" '(.pages[].widgets[].rawConfiguration.nrqlQueries[]?) |= (.accountIds = [$a])' "$file")
  guid=$(find_dashboard "$name")
  if [ -n "$guid" ]; then
    result=$(nerdgraph 'mutation($g: EntityGuid!, $d: DashboardInput!) { dashboardUpdate(guid: $g, dashboard: $d) { entityResult { guid } errors { description type } } }' \
      "$(jq -n --arg g "$guid" --argjson d "$dashboard" '{g: $g, d: $d}')")
    echo "$result" | jq -e '.errors == null and (.data.dashboardUpdate.errors | length) == 0' >/dev/null \
      || { echo "$result" | jq -c '.errors // .data.dashboardUpdate.errors' >&2; return 1; }
    echo "Atualizado: $name"
  else
    result=$(nerdgraph 'mutation($a: Int!, $d: DashboardInput!) { dashboardCreate(accountId: $a, dashboard: $d) { entityResult { guid } errors { description type } } }' \
      "$(jq -n --argjson a "$ACCOUNT_ID" --argjson d "$dashboard" '{a: $a, d: $d}')")
    echo "$result" | jq -e '.errors == null and (.data.dashboardCreate.errors | length) == 0' >/dev/null \
      || { echo "$result" | jq -c '.errors // .data.dashboardCreate.errors' >&2; return 1; }
    guid=$(echo "$result" | jq -r .data.dashboardCreate.entityResult.guid)
    echo "Criado: $name"
  fi
  echo "https://one.newrelic.com/redirect/entity/$guid"
}

# Conta, por widget, os valores não nulos retornados na última meia hora.
check_queries() {
  local file="$1"
  jq -c '.pages[] as $p | $p.widgets[] | select(.rawConfiguration.nrqlQueries) | {page: $p.name, title, query: .rawConfiguration.nrqlQueries[0].query}' "$file" \
    | while read -r widget; do
        local title query result
        title=$(echo "$widget" | jq -r '.page + " / " + .title')
        query="$(echo "$widget" | jq -r .query | sed -E 's/ SINCE [0-9]+ (minutes?|hours?) ago//') SINCE 30 minutes ago"
        result=$(nerdgraph 'query($a: Int!, $q: Nrql!) { actor { account(id: $a) { nrql(query: $q) { results } } } }' \
          "$(jq -n --argjson a "$ACCOUNT_ID" --arg q "$query" '{a: $a, q: $q}')")
        if echo "$result" | jq -e '.errors' >/dev/null; then
          printf 'ERRO      %s: %s\n' "$title" "$(echo "$result" | jq -r '.errors[0].message')"
        else
          printf '%-9s %s\n' "$(echo "$result" | jq -r '[.data.actor.account.nrql.results[]? | del(.beginTimeSeconds, .endTimeSeconds, .facet) | .. | numbers]
            | if length > 0 then "OK" else "SEM_DADOS" end')" "$title"
        fi
      done
}

for file in "$INFRA_DIR"/dashboards/*.json; do
  log "Dashboard $(basename "$file")"
  publish_dashboard "$file"
  log "Consultas de $(basename "$file") (últimos 30 min)"
  check_queries "$file"
done
