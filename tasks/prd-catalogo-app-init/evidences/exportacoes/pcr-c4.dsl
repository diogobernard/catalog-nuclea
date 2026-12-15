workspace {
  model {
    cliente_final = person "cliente-final" ""
    core_banking = softwareSystem "core-banking" "" {
      tags "External"
    }
    pcr = softwareSystem "Pagamentos com Cartão" {
      atl_client_batch_01 = container "atl.client.batch.01" "" "java 17, jboss 8"
      connector_cd_plugin = container "connector-cd-plugin" "Conector do plugin" "java 8, jboss 8, atlante 1, postgres"
      db_firp_core = container "db-firp-core" "" "postgres 16" {
        tags "Database"
      }
      queue_firp_events = container "queue-firp-events" "" "rabbitmq 1" {
        tags "Queue"
      }
    }
    atl_client_batch_01 -> core_banking "Liquida" "sync · http"
    cliente_final -> connector_cd_plugin "Envia pagamento" "sync · http"
    connector_cd_plugin -> db_firp_core "Grava transação" "sync · jdbc"
    connector_cd_plugin -> queue_firp_events "Publica evento" "async · amqp"
    queue_firp_events -> atl_client_batch_01 "Consome evento" "async · amqp"
  }
  views {
    container pcr {
      include *
      autolayout lr
    }
  }
}
