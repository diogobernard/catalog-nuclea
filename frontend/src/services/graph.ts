import type { ProductGraph } from '../types/ProductGraph';
import { request } from './httpClient';

export function getProductGraph(product: string): Promise<ProductGraph> {
  return request<ProductGraph>(`/products/${encodeURIComponent(product)}/graph`);
}
