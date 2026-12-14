import { renderHook, waitFor } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { suggestTerms } from '../services/dictionary';
import { makeSuggestion } from '../test/fixtures';
import { useDictionarySuggestions } from './useDictionarySuggestions';

vi.mock('../services/dictionary');

const CATEGORIES = ['technology' as const];

describe('useDictionarySuggestions', () => {
  it('busca a cada tecla digitada', async () => {
    vi.mocked(suggestTerms).mockResolvedValue([makeSuggestion()]);
    const { result, rerender } = renderHook(({ typed }) => useDictionarySuggestions(CATEGORIES, typed), { initialProps: { typed: 'p' } });

    rerender({ typed: 'po' });

    await waitFor(() => expect(result.current.suggestions).toHaveLength(1));
    expect(vi.mocked(suggestTerms).mock.calls.map(([query]) => query.prefix)).toEqual(['p', 'po']);
  });

  it('cancela a requisição anterior', () => {
    vi.mocked(suggestTerms).mockReturnValue(new Promise(() => undefined));
    const { rerender } = renderHook(({ typed }) => useDictionarySuggestions(CATEGORIES, typed), { initialProps: { typed: 'p' } });

    rerender({ typed: 'po' });

    expect(vi.mocked(suggestTerms).mock.calls[0][1]?.aborted).toBe(true);
  });

  it('ignora a resposta obsoleta', async () => {
    let resolveFirst: (value: ReturnType<typeof makeSuggestion>[]) => void = () => undefined;
    vi.mocked(suggestTerms)
      .mockReturnValueOnce(new Promise((resolve) => { resolveFirst = resolve; }))
      .mockResolvedValueOnce([makeSuggestion({ id: 'technology:postgis', key: 'postgis', label: 'PostGIS' })]);
    const { result, rerender } = renderHook(({ typed }) => useDictionarySuggestions(CATEGORIES, typed), { initialProps: { typed: 'p' } });

    rerender({ typed: 'postg' });
    await waitFor(() => expect(result.current.suggestions[0]?.key).toBe('postgis'));
    resolveFirst([makeSuggestion()]);

    await waitFor(() => expect(result.current.loading).toBe(false));
    expect(result.current.suggestions.map((suggestion) => suggestion.key)).toEqual(['postgis']);
  });

  it('não consulta a API com o campo vazio', () => {
    const { result } = renderHook(() => useDictionarySuggestions(CATEGORIES, '  '));

    expect(suggestTerms).not.toHaveBeenCalled();
    expect(result.current).toEqual({ suggestions: [], loading: false, error: undefined });
  });

  it('informa o detalhe do erro da API', async () => {
    const { ApiError } = await import('../services/httpClient');
    vi.mocked(suggestTerms).mockRejectedValue(new ApiError(400, 'Categoria inválida'));
    const { result } = renderHook(() => useDictionarySuggestions(CATEGORIES, 'x'));

    await waitFor(() => expect(result.current.error).toBe('Categoria inválida'));
  });
});
