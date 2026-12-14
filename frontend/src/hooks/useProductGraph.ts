import { getProductGraph } from '../services/graph';
import type { ProductGraph } from '../types/ProductGraph';
import { type Resource, useResource } from './useResource';

export type ProductGraphState = Omit<Resource<ProductGraph>, 'data'> & { graph?: ProductGraph };

export function useProductGraph(name: string): ProductGraphState {
  const { data, loading, error, reload } = useResource(() => getProductGraph(name), `graph:${name}`);
  return { graph: data, loading, error, reload };
}
