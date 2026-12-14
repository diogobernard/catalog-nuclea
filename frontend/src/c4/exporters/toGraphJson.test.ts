import { describe, expect, it } from 'vitest';
import { makeProductGraph } from '../../test/fixtures';
import { toGraphJson } from './toGraphJson';

describe('toGraphJson', () => {
  it('formata o grafo recebido sem alterá-lo', () => {
    const graph = makeProductGraph();

    const json = toGraphJson(graph);

    expect(JSON.parse(json)).toEqual(graph);
    expect(json).toContain('\n  "product": {');
  });
});
