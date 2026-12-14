import type { CatalogComponent } from '../types/CatalogComponent';
import type { Integration } from '../types/Integration';
import type { ProductSystem } from '../types/ProductSystem';

export function makeApplication(overrides: Partial<CatalogComponent> = {}): CatalogComponent {
  return {
    name: 'connector-cd-plugin',
    type: 'application',
    info: {
      language: { name: 'java', version: '8' },
      stack: [{ name: 'jboss', version: '8' }, { name: 'atlante', available_versions: ['1', '2', '3'] }],
    },
    ...overrides,
  };
}

export function makeDatabase(overrides: Partial<CatalogComponent> = {}): CatalogComponent {
  return { name: 'db-firp-core', type: 'database', info: { technology: 'postgres', kind: 'relational', version: '16' }, ...overrides };
}

export function makeSystem(overrides: Partial<ProductSystem> = {}): ProductSystem {
  return {
    product: 'pcr',
    components: [
      { component: 'connector-cd-plugin', version: '3', stack: [{ name: 'atlante', version: '2' }] },
      { component: 'db-firp-core' },
    ],
    ...overrides,
  };
}

export function makeIntegration(overrides: Partial<Integration> = {}): Integration {
  return {
    id: '6763a1f0c2b4e91a5d0f1a20',
    product: 'pcr',
    origin_id: 'connector-cd-plugin',
    destination_id: 'db-firp-core',
    mode: 'sync',
    protocol: 'jdbc',
    permission: 'write',
    description: 'Grava as transações',
    ...overrides,
  };
}
