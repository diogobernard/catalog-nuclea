import { getComponent } from '../services/components';
import type { CatalogComponent } from '../types/CatalogComponent';
import { type Resource, useResource } from './useResource';

export type ComponentState = Omit<Resource<CatalogComponent>, 'data'> & { component?: CatalogComponent };

export function useComponent(name: string): ComponentState {
  const { data, loading, error, reload } = useResource(() => getComponent(name), `component:${name}`);
  return { component: data, loading, error, reload };
}
