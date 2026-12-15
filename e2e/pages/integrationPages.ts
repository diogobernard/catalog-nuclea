import { expect, type Page } from '@playwright/test';
import { pickSuggestion } from './autocomplete';

export type IntegrationForm = { origin: string; destination: string; description: string };

export async function createDatabaseIntegration(page: Page, integration: IntegrationForm): Promise<void> {
  await page.getByRole('combobox', { name: /^Origem/ }).selectOption(integration.origin);
  await page.getByRole('combobox', { name: /^Destino/ }).selectOption(integration.destination);
  await pickSuggestion(page, page.getByRole('combobox', { name: /^Protocolo/ }), { typed: 'jd', option: /jdbc/ });
  await page.getByRole('combobox', { name: /^Permissão/ }).selectOption('read');
  await page.getByRole('textbox', { name: 'Descrição' }).fill(integration.description);
  await page.getByRole('button', { name: 'Criar integração' }).click();
  const table = page.getByRole('region', { name: 'Integrações do produto' });
  await expect(table.getByRole('row', { name: new RegExp(integration.description) })).toBeVisible();
}
