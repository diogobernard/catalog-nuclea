import { renderHook, waitFor } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { makeProductGraph } from '../test/fixtures';
import { useDiagramLayout } from './useDiagramLayout';

describe('useDiagramLayout', () => {
  it('aguarda o grafo antes de calcular', () => {
    const { result } = renderHook(() => useDiagramLayout(undefined));

    expect(result.current).toMatchObject({ loading: true, layout: undefined });
  });

  it('posiciona todos os nós do grafo', async () => {
    const graph = makeProductGraph();

    const { result } = renderHook(() => useDiagramLayout(graph));

    await waitFor(() => expect(result.current.loading).toBe(false));
    expect(Object.keys(result.current.layout?.positions ?? {})).toHaveLength(5);
  });

  it('aceita um produto sem componentes', async () => {
    const { result } = renderHook(() => useDiagramLayout({ product: makeProductGraph().product }));

    await waitFor(() => expect(result.current.loading).toBe(false));
    expect(result.current.layout?.positions).toEqual({});
  });
});
