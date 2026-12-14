import type { MergePatch } from '../types/MergePatch';
import type { Product } from '../types/Product';
import type { ProductInput } from '../types/ProductInput';
import { request } from './httpClient';
import { withoutEmptyFields } from './requestBody';

export function listProducts(includeInactive = false): Promise<Product[]> {
  return request<Product[]>('/products', { query: { include_inactive: includeInactive || undefined } });
}

export function getProduct(name: string): Promise<Product> {
  return request<Product>(`/products/${encodeURIComponent(name)}`);
}

export function createProduct(input: ProductInput): Promise<Product> {
  return request<Product>('/products', { method: 'POST', body: withoutEmptyFields(input) });
}

export function updateProduct(name: string, patch: MergePatch): Promise<Product> {
  return request<Product>(`/products/${encodeURIComponent(name)}`, { method: 'PATCH', body: patch });
}
