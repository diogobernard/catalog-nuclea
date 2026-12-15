import { describe, expect, it } from 'vitest';
import { makeProductGraph } from '../test/fixtures';
import { NODE_WIDTH } from './dimensions';
import { layoutGraph } from './layout';

describe('layoutGraph', () => {
  it('dá uma posição numérica a todos os nós', async () => {
    const { nodes, edges } = makeProductGraph();

    const { positions } = await layoutGraph(nodes ?? [], edges ?? []);

    expect(Object.keys(positions).sort()).toEqual((nodes ?? []).map((node) => node.name).sort());
    Object.values(positions).forEach(({ x, y }) => expect([typeof x, typeof y]).toEqual(['number', 'number']));
  });

  it('ignora integrações com extremos fora do grafo', async () => {
    const [first] = makeProductGraph().nodes ?? [];

    const { positions } = await layoutGraph([first], [{ id: 'x', origin_id: 'cliente', destination_id: 'fantasma', mode: 'sync', protocol: 'https' }]);

    expect(Object.keys(positions)).toEqual(['cliente']);
  });

  it('não falha com grafo vazio e devolve limites padrão', async () => {
    const { positions, bounds } = await layoutGraph([], []);

    expect(positions).toEqual({});
    expect(bounds.width).toBeGreaterThan(0);
  });

  it('mantém pessoa e sistema externo fora do produto e dentro da imagem', async () => {
    const graph = makeProductGraph();
    const { positions, productBounds, bounds } = await layoutGraph(graph.nodes ?? [], graph.edges ?? []);
    expect(productBounds).toBeDefined();
    if (!productBounds) throw new Error('Fronteira ausente');
    expect(positions.cliente.x + NODE_WIDTH).toBeLessThan(productBounds.x);
    expect(positions['atl.client.batch.01'].x).toBeGreaterThan(productBounds.x + productBounds.width);
    expect(bounds.width).toBeGreaterThan(productBounds.width);
  });

  it('envolve todos os nós nos limites da imagem', async () => {
    const { nodes, edges } = makeProductGraph();

    const { positions, bounds } = await layoutGraph(nodes ?? [], edges ?? []);

    Object.values(positions).forEach(({ x, y }) => {
      expect(x).toBeGreaterThan(bounds.x);
      expect(y).toBeGreaterThan(bounds.y);
    });
  });
});
