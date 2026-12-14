import { describe, expect, it } from 'vitest';
import { makeProductGraph } from '../../test/fixtures';
import { toC4PlantUml } from './toC4PlantUml';

const EXPECTED = `@startuml
!include <C4/C4_Container>
LAYOUT_LEFT_RIGHT()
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
@enduml
`;

describe('toC4PlantUml', () => {
  it('converte o grafo com container, banco, fila, pessoa e sistema externo', () => {
    expect(toC4PlantUml(makeProductGraph())).toBe(EXPECTED);
  });
});
