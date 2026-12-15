import { createPostgresDatabase } from './pages/componentPages';
import { expect, test } from './fixtures/catalog';

test('digitar post sugere postgres', async ({ page }) => {
  await page.goto('/components/new');
  await page.getByRole('combobox', { name: /^Tipo/ }).selectOption('database');

  await page.getByRole('combobox', { name: /^Tecnologia/ }).fill('post');

  await expect(page.getByRole('option', { name: /postgres/ })).toBeVisible();
});

test('informar POSTGRES grava e exibe postgres', async ({ page, catalog }) => {
  const database = catalog.uniqueName('dict-db');

  await createPostgresDatabase(page, database, 'POSTGRES');

  await expect(page.getByRole('combobox', { name: /^Tecnologia/ })).toHaveValue('postgres');
});

test('um termo sem correspondência é salvo só pelo teclado e passa a ser sugerido', async ({ page, catalog }) => {
  const term = `varejo${catalog.uniqueName('t').replace(/-/g, '')}`;
  await page.goto('/products/new');
  await page.getByRole('textbox', { name: /^Sigla/ }).focus();

  await page.keyboard.type(catalog.uniqueName('dict-prod'));
  await page.keyboard.press('Tab');
  await page.keyboard.type('Produto do dicionário');
  await page.keyboard.press('Tab');
  await page.keyboard.type(term);
  await expect(page.getByRole('option', { name: /como termo novo/ })).toBeVisible();
  await page.keyboard.press('ArrowDown');
  await page.keyboard.press('Enter');
  await expect(page.getByRole('combobox', { name: /^Segmentação/ })).toHaveValue(term);
  await page.keyboard.press('ControlOrMeta+A');
  await page.keyboard.type(term.slice(0, 6));

  await expect(page.getByRole('option', { name: new RegExp(term) })).toBeVisible();
});
