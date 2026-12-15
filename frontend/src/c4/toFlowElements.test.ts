import { describe, expect, it } from 'vitest';
import { LAYOUT, makeProduct, makeProductGraph } from '../test/fixtures';
import { BOUNDARY_NODE_ID, toFlowElements } from './toFlowElements';

describe('toFlowElements', () => {
  it('nomeia cada nó com o nome e a forma C4', () => {
    const { nodes } = toFlowElements(makeProductGraph(), LAYOUT);

    const labels = nodes.filter((node) => node.id !== BOUNDARY_NODE_ID).map((node) => (node.data as { ariaLabel: string }).ariaLabel);
    expect(labels).toEqual([
      'cliente (Person)', 'connector-cd-plugin (Container)', 'db-firp-core (ContainerDb)',
      'queue-firp-events (ContainerQueue)', 'atl.client.batch.01 (System_Ext)',
    ]);
  });

  it('envolve os componentes na fronteira do produto', () => {
    const [boundary] = toFlowElements(makeProductGraph(), LAYOUT).nodes;

    expect(boundary).toMatchObject({ id: BOUNDARY_NODE_ID, type: 'boundary', data: { label: 'Pagamentos com Cartão', name: 'pcr' } });
    expect(boundary.style).toEqual({ width: 1204, height: 432 });
  });

  it('cria uma aresta com descrição, modo e protocolo por integração', () => {
    const { edges } = toFlowElements(makeProductGraph(), LAYOUT);

    expect(edges).toHaveLength(4);
    expect(edges[0].style).toBeUndefined();
    expect(edges[2].style?.strokeDasharray).toBeDefined();
    expect(edges[0]).toMatchObject({ source: 'cliente', target: 'connector-cd-plugin', data: { label: 'Solicita', technology: 'sync · https' } });
  });

  it('posiciona os nós pelo layout e usa a origem quando falta posição', () => {
    const graph = makeProductGraph({ nodes: [{ name: 'novo', type: 'application' }], edges: undefined });

    const { nodes } = toFlowElements(graph, { ...LAYOUT, positions: {} });

    expect(nodes[1].position).toEqual({ x: 0, y: 0 });
  });

  it('não cria elementos para um produto sem componentes', () => {
    const graph = { product: makeProduct() };

    expect(toFlowElements(graph, LAYOUT)).toEqual({ nodes: [], edges: [] });
  });
});
