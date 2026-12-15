import type { SearchFilters } from '../types/SearchFilters';
import type { SearchResult } from '../types/SearchResult';
import { request } from './httpClient';

export function searchCatalog(filters: SearchFilters, page = 1): Promise<SearchResult> {
  const { include_inactive: includeInactive, ...rest } = filters;
  return request<SearchResult>('/search', { query: { ...rest, include_inactive: includeInactive || undefined, page } });
}
