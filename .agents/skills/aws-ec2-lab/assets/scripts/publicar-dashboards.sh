#!/usr/bin/env bash
# Cria ou atualiza no New Relic os dashboards de <infra>/dashboards/*.json via NerdGraph e confere
# se cada consulta retorna dados nos últimos 30 min (OK, SEM_DADOS ou ERRO).
# Os JSON não levam accountIds: o ID da conta (newrelic-account-id) é injetado aqui. O dashboard
# existente com o mesmo nome é atualizado, sem duplicar. Requer newrelic-user-api-key (NRAK-).
# Contas na região UE: NERDGRAPH_URL=https://api.eu.newrelic.com/graphql
source "$(dirname "$0")/lib.sh"

ACCOUNT_ID=$(tr -dc '0-9' < "$(secret_file newrelic-account-id)")

find_dashboard() {
  nerdgraph_lab 'query($q: String!) { actor { entitySearch(query: $q) { results { entities { guid name } } } } }' \
    "$(jq -n --arg q "type = 'DASHBOARD' AND accountId = '$ACCOUNT_ID' AND name = '$1'" '{q: $q}')" \
    | jq -r --arg n "$1" '[.data.actor.entitySearch.results.entities[]? | select(.name == $n) | .guid][0] // empty'
}

publish_dashboard() {
  local file="$1" name guid dashboard result op
  name=$(jq -r .name "$file")
  dashboard=$(jq --argjson a "$ACCOUNT_ID" '(.pages[].widgets[].rawConfiguration.nrqlQueries[]?) |= (.accountIds = [$a])' "$file")
  guid=$(find_dashboard "$name")
  if [ -n "$guid" ]; then
    op=dashboardUpdate
    result=$(nerdgraph_lab 'mutation($g: EntityGuid!, $d: DashboardInput!) { dashboardUpdate(guid: $g, dashboard: $d) { entityResult { guid } errors { description type } } }' \
      "$(jq -n --arg g "$guid" --argjson d "$dashboard" '{g: $g, d: $d}')")
  else
    op=dashboardCreate
    result=$(nerdgraph_lab 'mutation($a: Int!, $d: DashboardInput!) { dashboardCreate(accountId: $a, dashboard: $d) { entityResult { guid } errors { description type } } }' \
      "$(jq -n --argjson a "$ACCOUNT_ID" --argjson d "$dashboard" '{a: $a, d: $d}')")
    guid=$(jq -r '.data.dashboardCreate.entityResult.guid // empty' <<< "$result")
  fi
  jq -e --arg op "$op" '.errors == null and ((.data[$op].errors // []) | length) == 0' <<< "$result" >/dev/null \
    || { jq -c --arg op "$op" '.errors // .data[$op].errors' <<< "$result" >&2; return 1; }
  echo "$name ($op)"
  echo "https://one.newrelic.com/redirect/entity/$guid"
}

# Conta, por widget, valores numéricos retornados nos últimos 30 min.
check_queries() {
  jq -c '.pages[] as $p | $p.widgets[] | select(.rawConfiguration.nrqlQueries) | {page: $p.name, title, query: .rawConfiguration.nrqlQueries[0].query}' "$1" \
    | while read -r widget; do
        local title query result
        title=$(jq -r '.page + " / " + .title' <<< "$widget")
        query="$(jq -r .query <<< "$widget" | sed -E 's/ SINCE [0-9]+ (minutes?|hours?|days?) ago//') SINCE 30 minutes ago"
        result=$(nerdgraph_lab 'query($a: Int!, $q: Nrql!) { actor { account(id: $a) { nrql(query: $q) { results } } } }' \
          "$(jq -n --argjson a "$ACCOUNT_ID" --arg q "$query" '{a: $a, q: $q}')")
        if jq -e '.errors' <<< "$result" >/dev/null; then
          printf 'ERRO      %s: %s\n' "$title" "$(jq -r '.errors[0].message' <<< "$result")"
        else
          printf '%-9s %s\n' "$(jq -r '[.data.actor.account.nrql.results[]? | del(.beginTimeSeconds, .endTimeSeconds, .facet) | .. | numbers]
            | if length > 0 then "OK" else "SEM_DADOS" end' <<< "$result")" "$title"
        fi
      done
}

for file in "$INFRA_DIR"/dashboards/*.json; do
  log "Dashboard $(basename "$file")"
  publish_dashboard "$file"
  check_queries "$file"
done
