import type { Integration } from '../types/Integration';
import type { IntegrationInput } from '../types/IntegrationInput';
import type { MergePatch } from '../types/MergePatch';
import { request } from './httpClient';
import { withoutEmptyFields } from './requestBody';

const path = (id: string): string => `/integrations/${encodeURIComponent(id)}`;

export function listIntegrations(product: string): Promise<Integration[]> {
  return request<Integration[]>('/integrations', { query: { product } });
}

export function createIntegration(input: IntegrationInput): Promise<Integration> {
  return request<Integration>('/integrations', { method: 'POST', body: withoutEmptyFields(input) });
}

export function updateIntegration(id: string, patch: MergePatch): Promise<Integration> {
  return request<Integration>(path(id), { method: 'PATCH', body: patch });
}

export function deleteIntegration(id: string): Promise<void> {
  return request<void>(path(id), { method: 'DELETE' });
}
