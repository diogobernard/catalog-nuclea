import { renderHook, waitFor } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { ApiError } from '../services/httpClient';
import * as graphService from '../services/graph';
import { makeProductGraph } from '../test/fixtures';
import { useProductGraph } from './useProductGraph';

vi.mock('../services/graph');

describe('useProductGraph', () => {
  it('carrega o grafo do produto', async () => {
    vi.mocked(graphService.getProductGraph).mockResolvedValue(makeProductGraph());

    const { result } = renderHook(() => useProductGraph('pcr'));

    expect(result.current.loading).toBe(true);
    await waitFor(() => expect(result.current.graph?.product.name).toBe('pcr'));
    expect(graphService.getProductGraph).toHaveBeenCalledWith('pcr');
  });

  it('expõe o erro devolvido pela API', async () => {
    vi.mocked(graphService.getProductGraph).mockRejectedValue(new ApiError(404, 'O produto xyz não existe.'));

    const { result } = renderHook(() => useProductGraph('xyz'));

    await waitFor(() => expect(result.current.error?.detail).toBe('O produto xyz não existe.'));
  });
});
