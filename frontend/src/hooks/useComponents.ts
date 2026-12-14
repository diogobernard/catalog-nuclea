import { listComponents } from '../services/components';
import type { CatalogComponent } from '../types/CatalogComponent';
import type { ComponentType } from '../types/ComponentType';
import { type Resource, useResource } from './useResource';

export type ComponentsState = Omit<Resource<CatalogComponent[]>, 'data'> & { components: CatalogComponent[] };

export function useComponents(type?: ComponentType): ComponentsState {
  const { data, loading, error, reload } = useResource(() => listComponents(type), `components:${type ?? ''}`);
  return { components: data ?? [], loading, error, reload };
}
