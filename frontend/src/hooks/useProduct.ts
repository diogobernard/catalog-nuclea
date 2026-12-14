import { getProduct } from '../services/products';
import type { Product } from '../types/Product';
import { type Resource, useResource } from './useResource';

export type ProductState = Omit<Resource<Product>, 'data'> & { product?: Product };

export function useProduct(name: string): ProductState {
  const { data, loading, error, reload } = useResource(() => getProduct(name), `product:${name}`);
  return { product: data, loading, error, reload };
}
