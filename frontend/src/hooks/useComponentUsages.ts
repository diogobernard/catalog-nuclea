import { getUsages } from '../services/components';
import type { ComponentUsages } from '../types/ComponentUsages';
import { type Resource, useResource } from './useResource';

export type UsagesState = Omit<Resource<ComponentUsages>, 'data'> & { usages?: ComponentUsages };

export function useComponentUsages(name: string): UsagesState {
  const { data, loading, error, reload } = useResource(() => getUsages(name), `usages:${name}`);
  return { usages: data, loading, error, reload };
}
