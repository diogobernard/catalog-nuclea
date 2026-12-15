import type { CatalogComponent } from '../../types/CatalogComponent';
import type { Integration } from '../../types/Integration';
import type { IntegrationInput } from '../../types/IntegrationInput';
import type { IntegrationMode } from '../../types/IntegrationMode';
import type { Permission } from '../../types/Permission';

export type IntegrationForm = {
  origin_id: string;
  destination_id: string;
  mode: string;
  protocol: string;
  permission: string;
  description: string;
};

export const EMPTY_FORM: IntegrationForm = {
  origin_id: '',
  destination_id: '',
  mode: 'sync',
  protocol: '',
  permission: '',
  description: '',
};

export function formFromIntegration(integration: Integration): IntegrationForm {
  const { origin_id, destination_id, mode, protocol = '', permission = '', description = '' } = integration;
  return { origin_id, destination_id, mode, protocol, permission, description };
}

export function toInput(product: string, form: IntegrationForm, components: CatalogComponent[]): IntegrationInput {
  return {
    product,
    origin_id: form.origin_id,
    destination_id: form.destination_id,
    mode: form.mode as IntegrationMode,
    protocol: form.protocol.trim() || undefined,
    permission: !involvesDatabase(form, components) || form.permission === '' ? undefined : (form.permission as Permission),
    description: form.description,
  };
}

export function involvesDatabase(form: IntegrationForm, catalog: CatalogComponent[]): boolean {
  return catalog.some((component) => component.type === 'database' && [form.origin_id, form.destination_id].includes(component.name));
}
