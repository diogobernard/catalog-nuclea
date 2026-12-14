import type { PositionedGraph } from '../c4/layoutTypes';
import type { CatalogComponent } from '../types/CatalogComponent';
import type { Product } from '../types/Product';
import type { TermSuggestion } from '../types/TermSuggestion';
import type { ProductGraph } from '../types/ProductGraph';

export function makeProduct(overrides: Partial<Product> = {}): Product {
  return { name: 'pcr', label: 'Pagamentos com Cartão', segmentation: 'pagamentos', sub_segmentation: 'cartoes', active: true, ...overrides };
}

export function makeSuggestion(overrides: Partial<TermSuggestion> = {}): TermSuggestion {
  return { id: 'technology:postgres', category: 'technology', key: 'postgres', label: 'PostgreSQL', exact: false, ...overrides };
}

export function makeProductGraph(overrides: Partial<ProductGraph> = {}): ProductGraph {
  return {
    product: makeProduct(),
    nodes: [
      { name: 'cliente', type: 'external', kind: 'person', description: 'Portador do cartão' },
      { name: 'connector-cd-plugin', type: 'application', description: 'Conector de crédito e débito', version: '3',
        technologies: [{ name: 'java', version: '8', source: 'component' }, { name: 'atlante', version: '2', source: 'product' }] },
      { name: 'db-firp-core', type: 'database', kind: 'relational', technologies: [{ name: 'postgres', version: '16', source: 'component' }] },
      { name: 'queue-firp-events', type: 'messaging', kind: 'queue' },
      { name: 'atl.client.batch.01', type: 'external', kind: 'system', description: 'Lote "externo"' },
    ],
    edges: [
      { id: 'e1', origin_id: 'cliente', destination_id: 'connector-cd-plugin', mode: 'sync', protocol: 'https', description: 'Solicita' },
      { id: 'e2', origin_id: 'connector-cd-plugin', destination_id: 'db-firp-core', mode: 'sync', protocol: 'jdbc', permission: 'write' },
      { id: 'e3', origin_id: 'connector-cd-plugin', destination_id: 'queue-firp-events', mode: 'async', protocol: 'amqp', description: 'Publica' },
      { id: 'e4', origin_id: 'queue-firp-events', destination_id: 'atl.client.batch.01', mode: 'async', protocol: 'amqp' },
    ],
    ...overrides,
  };
}

export const LAYOUT: PositionedGraph = {
  positions: { cliente: { x: 0, y: 0 }, 'connector-cd-plugin': { x: 300, y: 0 }, 'db-firp-core': { x: 600, y: 0 }, 'queue-firp-events': { x: 600, y: 200 }, 'atl.client.batch.01': { x: 900, y: 200 } },
  bounds: { x: -40, y: -72, width: 1204, height: 432 },
};

export function makeComponent(overrides: Partial<CatalogComponent> = {}): CatalogComponent {
  return {
    name: 'connector-cd-plugin',
    type: 'application',
    description: 'Conector de cartões',
    info: { language: { name: 'java', version: '8' }, stack: [{ name: 'jboss', version: '8' }] },
    ...overrides,
  };
}
