import { useSearchParams } from 'react-router-dom';
import type { ApiError } from '../services/httpClient';
import { searchCatalog } from '../services/search';
import type { SearchFilters } from '../types/SearchFilters';
import type { SearchResultItem } from '../types/SearchResult';
import { filtersFromParams, paramsFromFilters } from '../views/search/searchParams';
import { useResource } from './useResource';

export type SearchState = {
  filters: SearchFilters;
  page: number;
  hasNext: boolean;
  goTo: (page: number) => void;
  queryKey: string;
  items: SearchResultItem[];
  loading: boolean;
  error?: ApiError;
  apply: (filters: SearchFilters) => void;
  reload: () => void;
};

export function useSearch(): SearchState {
  const [params, setParams] = useSearchParams();
  const filters = filtersFromParams(params);
  const requested = Number(params.get('page'));
  const page = Number.isInteger(requested) && requested > 0 && requested <= 2147483647 ? requested : 1;
  const queryKey = params.toString();
  const { data, loading, error, reload } = useResource(() => searchCatalog(filters, page), `search:${queryKey}`);
  return {
    filters,
    queryKey,
    page,
    hasNext: data?.has_next ?? false,
    goTo: (next) => {
      const query = paramsFromFilters(filters);
      if (next > 1) query.set('page', String(next));
      setParams(query);
    },
    items: data?.items ?? [],
    loading,
    error,
    apply: (next) => setParams(paramsFromFilters(next)),
    reload,
  };
}
