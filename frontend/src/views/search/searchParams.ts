import type { SearchFilters } from '../../types/SearchFilters';

const TEXT_FIELDS = ['product', 'component', 'technology', 'version'] as const;
const INCLUDE_INACTIVE = 'include_inactive';

export function filtersFromParams(params: URLSearchParams): SearchFilters {
  const filters: SearchFilters = {};
  TEXT_FIELDS.forEach((field) => {
    const value = params.get(field);
    if (value) {
      filters[field] = value;
    }
  });
  filters.include_inactive = params.get(INCLUDE_INACTIVE) === 'true';
  return filters;
}

export function paramsFromFilters(filters: SearchFilters): URLSearchParams {
  const params = new URLSearchParams();
  TEXT_FIELDS.forEach((field) => {
    const value = filters[field]?.trim();
    if (value) {
      params.set(field, value);
    }
  });
  if (filters.include_inactive) {
    params.set(INCLUDE_INACTIVE, 'true');
  }
  return params;
}
