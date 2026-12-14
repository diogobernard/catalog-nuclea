import type { MergePatch } from '../types/MergePatch';
import type { ProductSystem } from '../types/ProductSystem';
import { request } from './httpClient';
import { withoutEmptyFields } from './requestBody';

const path = (product: string): string => `/systems/${encodeURIComponent(product)}`;

export function getSystem(product: string): Promise<ProductSystem> {
  return request<ProductSystem>(path(product));
}

export function createSystem(input: ProductSystem): Promise<ProductSystem> {
  return request<ProductSystem>('/systems', { method: 'POST', body: withoutEmptyFields(input) });
}

export function updateSystem(product: string, patch: MergePatch): Promise<ProductSystem> {
  return request<ProductSystem>(path(product), { method: 'PATCH', body: patch });
}
