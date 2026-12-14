import { describe, expect, it } from 'vitest';
import { makeProductGraph } from '../../test/fixtures';
import { toStructurizrDsl } from './toStructurizrDsl';

const EXPECTED = `workspace {
  model {
    cliente = person "cliente" "Portador do cartão"
    atl_client_batch_01 = softwareSystem "atl.client.batch.01" "Lote 'externo'" {
      tags "External"
    }
    pcr = softwareSystem "Pagamentos com Cartão" {
      connector_cd_plugin = container "connector-cd-plugin" "Conector de crédito e débito" "java 8, atlante 2"
      db_firp_core = container "db-firp-core" "" "postgres 16" {
        tags "Database"
      }
      queue_firp_events = container "queue-firp-events" "" "" {
        tags "Queue"
      }
    }
    cliente -> connector_cd_plugin "Solicita" "sync · https"
    connector_cd_plugin -> db_firp_core "" "sync · jdbc"
    connector_cd_plugin -> queue_firp_events "Publica" "async · amqp"
    queue_firp_events -> atl_client_batch_01 "" "async · amqp"
  }
  views {
    container pcr {
      include *
      autolayout lr
    }
  }
}
`;

describe('toStructurizrDsl', () => {
  it('converte o grafo com container, banco, fila, pessoa e sistema externo', () => {
    expect(toStructurizrDsl(makeProductGraph())).toBe(EXPECTED);
  });
});
