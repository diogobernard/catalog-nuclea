import { useSearchParams } from 'react-router-dom';
import type { ApiError } from '../services/httpClient';
import { searchCatalog } from '../services/search';
import type { SearchFilters } from '../types/SearchFilters';
import type { SearchResultItem } from '../types/SearchResult';
import { filtersFromParams, paramsFromFilters } from '../views/search/searchParams';
import { useResource } from './useResource';

export type SearchState = {
  filters: SearchFilters;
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
  const queryKey = params.toString();
  const { data, loading, error, reload } = useResource(() => searchCatalog(filters), `search:${queryKey}`);
  return {
    filters,
    queryKey,
    items: data?.items ?? [],
    loading,
    error,
    apply: (next) => setParams(paramsFromFilters(next)),
    reload,
  };
}
