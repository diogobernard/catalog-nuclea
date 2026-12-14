import type { CatalogComponent } from '../types/CatalogComponent';
import type { ComponentType } from '../types/ComponentType';
import type { ComponentUsages } from '../types/ComponentUsages';
import type { MergePatch } from '../types/MergePatch';
import { request } from './httpClient';
import { withoutEmptyFields } from './requestBody';

const path = (name: string): string => `/components/${encodeURIComponent(name)}`;

export function listComponents(type?: ComponentType): Promise<CatalogComponent[]> {
  return request<CatalogComponent[]>('/components', { query: { type } });
}

export function getComponent(name: string): Promise<CatalogComponent> {
  return request<CatalogComponent>(path(name));
}

export function createComponent(input: CatalogComponent): Promise<CatalogComponent> {
  return request<CatalogComponent>('/components', { method: 'POST', body: withoutEmptyFields(input) });
}

export function updateComponent(name: string, patch: MergePatch): Promise<CatalogComponent> {
  return request<CatalogComponent>(path(name), { method: 'PATCH', body: patch });
}

export function deleteComponent(name: string): Promise<void> {
  return request<void>(path(name), { method: 'DELETE' });
}

export function getUsages(name: string): Promise<ComponentUsages> {
  return request<ComponentUsages>(`${path(name)}/usages`);
}
