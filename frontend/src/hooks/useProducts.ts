import { listProducts } from '../services/products';
import type { Product } from '../types/Product';
import { type Resource, useResource } from './useResource';

export type ProductsState = Omit<Resource<Product[]>, 'data'> & { products: Product[] };

export function useProducts(includeInactive = false): ProductsState {
  const { data, loading, error, reload } = useResource(() => listProducts(includeInactive), `products:${includeInactive}`);
  return { products: data ?? [], loading, error, reload };
}
