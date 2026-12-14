import { useState } from 'react';
import { listComponents } from '../services/components';
import type { ApiError } from '../services/httpClient';
import { toMergePatch } from '../services/requestBody';
import { createSystem, updateSystem } from '../services/systems';
import type { CatalogComponent } from '../types/CatalogComponent';
import type { ProductSystem } from '../types/ProductSystem';
import type { SystemComponent } from '../types/SystemComponent';
import { loadSystem } from './loadSystem';
import { useResource } from './useResource';
import { type Submission, useSubmit } from './useSubmit';

export type SystemState = {
  system?: ProductSystem;
  catalog: CatalogComponent[];
  loading: boolean;
  error?: ApiError;
  revision: number;
  saving: Submission<SystemComponent[], ProductSystem>;
  reload: () => void;
};

async function loadSystemAndCatalog(product: string) {
  const [system, catalog] = await Promise.all([loadSystem(product), listComponents()]);
  return { system, catalog };
}

export function useSystem(product: string): SystemState {
  const loaded = useResource(() => loadSystemAndCatalog(product), `system:${product}`);
  const [saved, setSaved] = useState<{ system: ProductSystem; revision: number }>();
  const current = saved?.system ?? loaded.data?.system;

  const persist = async (components: SystemComponent[]): Promise<ProductSystem> => {
    const result = current
      ? await updateSystem(product, toMergePatch({ components: current.components ?? [] }, { components }))
      : await createSystem({ product, components });
    setSaved({ system: result, revision: (saved?.revision ?? 0) + 1 });
    return result;
  };

  return {
    system: current,
    catalog: loaded.data?.catalog ?? [],
    loading: loaded.loading,
    error: loaded.error,
    revision: saved?.revision ?? 0,
    saving: useSubmit(persist),
    reload: loaded.reload,
  };
}
