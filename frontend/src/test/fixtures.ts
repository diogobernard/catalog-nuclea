import type { CatalogComponent } from '../types/CatalogComponent';
import type { Product } from '../types/Product';
import type { TermSuggestion } from '../types/TermSuggestion';

export function makeProduct(overrides: Partial<Product> = {}): Product {
  return { name: 'pcr', label: 'Pagamentos com Cartão', segmentation: 'pagamentos', sub_segmentation: 'cartoes', active: true, ...overrides };
}

export function makeSuggestion(overrides: Partial<TermSuggestion> = {}): TermSuggestion {
  return { id: 'technology:postgres', category: 'technology', key: 'postgres', label: 'PostgreSQL', exact: false, ...overrides };
}

export function makeComponent(overrides: Partial<CatalogComponent> = {}): CatalogComponent {
  return {
    name: 'connector-cd-plugin',
    type: 'application',
    description: 'Conector de cartões',
    info: { language: { name: 'java', version: '8' }, stack: [{ name: 'jboss', version: '8' }] },
    ...overrides,
  };
}
