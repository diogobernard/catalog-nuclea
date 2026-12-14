import { describe, expect, it } from 'vitest';
import { makeProduct, makeProductGraph } from '../../test/fixtures';
import { toMermaidC4 } from './toMermaidC4';

const EXPECTED = `C4Container
  title Pagamentos com Cartão (pcr)
  Person(cliente, "cliente", "Portador do cartão")
  System_Ext(atl_client_batch_01, "atl.client.batch.01", "Lote 'externo'")
  System_Boundary(pcr, "Pagamentos com Cartão") {
    Container(connector_cd_plugin, "connector-cd-plugin", "java 8, atlante 2", "Conector de crédito e débito")
    ContainerDb(db_firp_core, "db-firp-core", "postgres 16", "")
    ContainerQueue(queue_firp_events, "queue-firp-events", "", "")
  }
  Rel(cliente, connector_cd_plugin, "Solicita", "sync · https")
  Rel(connector_cd_plugin, db_firp_core, "", "sync · jdbc")
  Rel(connector_cd_plugin, queue_firp_events, "Publica", "async · amqp")
  Rel(queue_firp_events, atl_client_batch_01, "", "async · amqp")
`;

describe('toMermaidC4', () => {
  it('converte o grafo com container, banco, fila, pessoa e sistema externo', () => {
    expect(toMermaidC4(makeProductGraph())).toBe(EXPECTED);
  });

  it('mostra só a fronteira de um produto sem componentes', () => {
    const text = toMermaidC4({ product: makeProduct() });

    expect(text).toBe('C4Container\n  title Pagamentos com Cartão (pcr)\n  System_Boundary(pcr, "Pagamentos com Cartão") {\n  }\n');
  });
});
