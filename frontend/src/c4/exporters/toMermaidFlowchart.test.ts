import { describe, expect, it } from 'vitest';
import { makeProductGraph } from '../../test/fixtures';
import { toMermaidFlowchart } from './toMermaidFlowchart';

const EXPECTED = `flowchart LR
  cliente(["cliente"])
  connector_cd_plugin["connector-cd-plugin"]
  db_firp_core[("db-firp-core")]
  queue_firp_events>"queue-firp-events"]
  atl_client_batch_01[["atl.client.batch.01"]]
  cliente -->|"Solicita (sync · https)"| connector_cd_plugin
  connector_cd_plugin -->|"sync · jdbc"| db_firp_core
  connector_cd_plugin -.->|"Publica (async · amqp)"| queue_firp_events
  queue_firp_events -.->|"async · amqp"| atl_client_batch_01
`;

describe('toMermaidFlowchart', () => {
  it('converte o grafo com container, banco, fila, pessoa e sistema externo', () => {
    expect(toMermaidFlowchart(makeProductGraph())).toBe(EXPECTED);
  });
});
