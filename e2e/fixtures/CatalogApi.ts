import type { APIRequestContext } from '@playwright/test';
import { SEGMENTATION, SUB_SEGMENTATION } from './terms';

const ACCEPTED_TERM_STATUSES = [200, 201, 409];

export type StackSeed = { name: string; version?: string; available_versions?: string[] };
export type SystemItem = { component: string; version?: string; stack?: { name: string; version: string }[] };
export type IntegrationSeed = {
  product: string;
  origin_id: string;
  destination_id: string;
  protocol: string;
  mode?: string;
  permission?: string;
  description?: string;
};

export class CatalogApi {
  constructor(
    private readonly request: APIRequestContext,
    private readonly suffix: string,
  ) {}

  uniqueName(base: string): string {
    return `${base}-${this.suffix}`;
  }

  async createTerm(category: string, label: string): Promise<void> {
    const response = await this.request.post('/dictionary/terms', { data: { category, label } });
    if (!ACCEPTED_TERM_STATUSES.includes(response.status())) {
      throw new Error(`Termo ${category}:${label} recusado com status ${response.status()}`);
    }
  }

  async createProduct(base = 'prod'): Promise<string> {
    const name = this.uniqueName(base);
    const data = { name, label: `Produto ${name}`, segmentation: SEGMENTATION, sub_segmentation: SUB_SEGMENTATION };
    await this.post('/products', data);
    return name;
  }

  async createApplication(base: string, stack: StackSeed[] = []): Promise<string> {
    return this.createComponent(base, 'application', { language: { name: 'java', version: '8' }, stack });
  }

  async createDatabase(base: string): Promise<string> {
    return this.createComponent(base, 'database', { technology: 'postgres', kind: 'relational', version: '16' });
  }

  async createMessaging(base: string): Promise<string> {
    return this.createComponent(base, 'messaging', { technology: 'rabbitmq', kind: 'queue', version: '1' });
  }

  async createExternal(base: string, kind: 'person' | 'system'): Promise<string> {
    return this.createComponent(base, 'external', { kind });
  }

  private async createComponent(base: string, type: string, info: object): Promise<string> {
    const name = this.uniqueName(base);
    await this.post('/components', { name, type, info });
    return name;
  }

  async createSystem(product: string, components: SystemItem[]): Promise<void> {
    await this.post('/systems', { product, components });
  }

  async createIntegration(seed: IntegrationSeed): Promise<void> {
    await this.post('/integrations', { mode: 'sync', ...seed });
  }

  private async post(path: string, data: object): Promise<void> {
    const response = await this.request.post(path, { data });
    if (!response.ok()) {
      throw new Error(`POST ${path} recusado com status ${response.status()}: ${await response.text()}`);
    }
  }
}
