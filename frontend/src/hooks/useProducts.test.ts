import { act, renderHook, waitFor } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { ApiError } from '../services/httpClient';
import { getProduct, listProducts } from '../services/products';
import { makeProduct } from '../test/fixtures';
import { useProduct } from './useProduct';
import { useProducts } from './useProducts';

vi.mock('../services/products');

describe('useProducts', () => {
  it('passa de carregando para os produtos listados', async () => {
    vi.mocked(listProducts).mockResolvedValue([makeProduct()]);

    const { result } = renderHook(() => useProducts(true));

    expect(result.current.loading).toBe(true);
    await waitFor(() => expect(result.current.loading).toBe(false));
    expect(result.current.products).toEqual([makeProduct()]);
    expect(listProducts).toHaveBeenCalledWith(true);
  });

  it('informa o erro da API', async () => {
    vi.mocked(listProducts).mockRejectedValue(new ApiError(503, 'Banco indisponível'));

    const { result } = renderHook(() => useProducts());

    await waitFor(() => expect(result.current.error?.status).toBe(503));
    expect(result.current.products).toEqual([]);
  });

  it('carrega de novo ao pedir reload', async () => {
    vi.mocked(listProducts).mockResolvedValue([]);
    const { result } = renderHook(() => useProducts());
    await waitFor(() => expect(result.current.loading).toBe(false));

    act(() => result.current.reload());

    await waitFor(() => expect(listProducts).toHaveBeenCalledTimes(2));
  });
});

describe('useProduct', () => {
  it('carrega o produto pelo nome', async () => {
    vi.mocked(getProduct).mockResolvedValue(makeProduct());

    const { result } = renderHook(() => useProduct('pcr'));

    await waitFor(() => expect(result.current.product).toEqual(makeProduct()));
    expect(getProduct).toHaveBeenCalledWith('pcr');
  });
});
