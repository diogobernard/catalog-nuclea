import { useState } from 'react';
import type { ApiError } from '../services/httpClient';
import { listComponents } from '../services/components';
import { createIntegration, deleteIntegration, listIntegrations, updateIntegration } from '../services/integrations';
import { toMergePatch } from '../services/requestBody';
import type { CatalogComponent } from '../types/CatalogComponent';
import type { Integration } from '../types/Integration';
import type { IntegrationInput } from '../types/IntegrationInput';
import { loadSystem } from './loadSystem';
import { useResource } from './useResource';
import { type Submission, useSubmit } from './useSubmit';

export type IntegrationChange = { editing?: Integration; input: IntegrationInput };

export type IntegrationsState = {
  integrations: Integration[];
  systemComponents: CatalogComponent[];
  loading: boolean;
  error?: ApiError;
  saving: Submission<IntegrationChange, Integration>;
  removing: Submission<string, string>;
  reload: () => void;
};

function patchFor(editing: Integration, input: IntegrationInput) {
  const original = Object.fromEntries(Object.entries(editing).filter(([field]) => field !== 'id'));
  return toMergePatch(original, input);
}

async function loadIntegrationsData(product: string) {
  const [integrations, system, catalog] = await Promise.all([listIntegrations(product), loadSystem(product), listComponents()]);
  const inSystem = new Set((system?.components ?? []).map((item) => item.component));
  return { integrations, systemComponents: catalog.filter((component) => inSystem.has(component.name)) };
}

export function useIntegrations(product: string): IntegrationsState {
  const loaded = useResource(() => loadIntegrationsData(product), `integrations:${product}`);
  const [local, setLocal] = useState<Integration[]>();
  const integrations = local ?? loaded.data?.integrations ?? [];

  const saving = useSubmit(async ({ editing, input }: IntegrationChange) => {
    const result = editing ? await updateIntegration(editing.id, patchFor(editing, input)) : await createIntegration(input);
    setLocal(editing ? integrations.map((item) => (item.id === result.id ? result : item)) : [...integrations, result]);
    return result;
  });
  const removing = useSubmit(async (id: string) => {
    await deleteIntegration(id);
    setLocal(integrations.filter((item) => item.id !== id));
    return id;
  });

  return {
    integrations,
    systemComponents: loaded.data?.systemComponents ?? [],
    loading: loaded.loading,
    error: loaded.error,
    saving,
    removing,
    reload: loaded.reload,
  };
}
