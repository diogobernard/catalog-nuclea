import { expect, type Page } from '@playwright/test';
import { pickSuggestion } from './autocomplete';

export type ProductForm = { name: string; label: string };

export async function createProductThroughUi(page: Page, product: ProductForm): Promise<void> {
  await page.goto('/products/new');
  await page.getByRole('textbox', { name: /^Sigla/ }).fill(product.name);
  await page.getByRole('textbox', { name: /^Rótulo/ }).fill(product.label);
  await pickSuggestion(page, page.getByRole('combobox', { name: /^Segmentação/ }), { typed: 'pag', option: /pagamentos/ });
  await pickSuggestion(page, page.getByRole('combobox', { name: /^Subsegmentação/ }), { typed: 'cart', option: /cartoes/ });
  await page.getByRole('button', { name: 'Criar produto' }).click();
  await expect(page.getByRole('heading', { name: product.name })).toBeVisible();
}

export async function openProductLink(page: Page, link: string): Promise<void> {
  await page.getByRole('navigation', { name: 'Relacionados ao produto' }).getByRole('link', { name: link }).click();
}
