import { act, renderHook } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { ApiError } from '../services/httpClient';
import { useSubmit } from './useSubmit';

describe('useSubmit', () => {
  it('devolve o resultado da ação', async () => {
    const { result } = renderHook(() => useSubmit(vi.fn<(input: string) => Promise<string>>().mockResolvedValue('ok')));

    let returned: string | undefined;
    await act(async () => {
      returned = await result.current.submit('pcr');
    });

    expect(returned).toBe('ok');
    expect(result.current.submitting).toBe(false);
  });

  it('guarda o erro da API e permite limpá-lo', async () => {
    const { result } = renderHook(() => useSubmit(vi.fn().mockRejectedValue(new ApiError(409, 'Já existe', 'component-name-in-use'))));

    await act(async () => {
      await result.current.submit('pcr');
    });
    expect(result.current.error).toMatchObject({ status: 409, code: 'component-name-in-use' });

    act(() => result.current.clearError());
    expect(result.current.error).toBeUndefined();
  });

  it('converte uma falha desconhecida em erro genérico', async () => {
    const { result } = renderHook(() => useSubmit(vi.fn().mockRejectedValue(new Error('x'))));

    await act(async () => {
      await result.current.submit('pcr');
    });

    expect(result.current.error?.detail).toBe('Ocorreu um erro inesperado. Tente novamente.');
  });
});
