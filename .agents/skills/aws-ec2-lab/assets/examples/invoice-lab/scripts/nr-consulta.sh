#!/usr/bin/env bash
# Executa uma consulta NRQL na conta do laboratório e imprime os resultados em JSON compacto.
# A User API key e o ID da conta vêm de $LAB_SECRETS_DIR; nenhum dos dois aparece na saída.
# Uso: scripts/nr-consulta.sh "FROM KafkaOffsetSample SELECT max(consumerGroup.totalLag) FACET consumerGroup SINCE 10 minutes ago"
source "$(dirname "$0")/lib.sh"

[ -n "${1:-}" ] || { sed -n 2,4p "$0"; exit 1; }
CONTA=$(tr -dc '0-9' < "$(secret_file newrelic-account-id)")
nerdgraph_lab 'query($a: Int!, $q: Nrql!) { actor { account(id: $a) { nrql(query: $q) { results } } } }' \
  "$(jq -n --argjson a "$CONTA" --arg q "$1" '{a: $a, q: $q}')" \
  | jq -c '.errors[0].message // .data.actor.account.nrql.results[]'
