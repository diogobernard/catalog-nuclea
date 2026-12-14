import { describe, expect, it } from 'vitest';
import { filtersFromParams, paramsFromFilters } from './searchParams';

describe('searchParams', () => {
  it('lê os filtros da query string, ignorando os vazios', () => {
    const filters = filtersFromParams(new URLSearchParams('product=pcr&technology=&include_inactive=true'));

    expect(filters).toEqual({ product: 'pcr', include_inactive: true });
  });

  it('não inclui desativados sem o parâmetro', () => {
    expect(filtersFromParams(new URLSearchParams('')).include_inactive).toBe(false);
  });

  it('escreve só os filtros preenchidos, sem espaços nas pontas', () => {
    const params = paramsFromFilters({ technology: ' atlante ', version: '1', component: '  ', include_inactive: false });

    expect(params.toString()).toBe('technology=atlante&version=1');
  });

  it('escreve incluir desativados quando marcado', () => {
    expect(paramsFromFilters({ include_inactive: true }).toString()).toBe('include_inactive=true');
  });
});
