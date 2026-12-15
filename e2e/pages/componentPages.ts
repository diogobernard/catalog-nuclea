import { expect, type Page } from '@playwright/test';
import { pickSuggestion } from './autocomplete';

export async function createApplicationWithAtlante(page: Page, name: string): Promise<void> {
  await page.goto('/components/new');
  await page.getByRole('textbox', { name: /^Nome/ }).fill(name);
  await pickSuggestion(page, page.getByRole('combobox', { name: /^Linguagem/ }), { typed: 'jav', option: /java/ });
  await page.getByRole('textbox', { name: /^Versão da linguagem/ }).fill('8');
  await page.getByRole('button', { name: 'Adicionar tecnologia' }).click();
  await pickSuggestion(page, page.getByRole('combobox', { name: /^Tecnologia 1/ }), { typed: 'atl', option: /atlante/ });
  await page.getByRole('combobox', { name: 'Forma da versão 1' }).selectOption('variable');
  await page.getByRole('textbox', { name: /^Versões disponíveis 1/ }).fill('1, 2, 3');
  await page.getByRole('button', { name: 'Criar componente' }).click();
  await expect(page.getByRole('heading', { name })).toBeVisible();
}

export async function fillPostgresDatabase(page: Page, name: string, typed = 'post'): Promise<void> {
  await page.goto('/components/new');
  await page.getByRole('textbox', { name: /^Nome/ }).fill(name);
  await page.getByRole('combobox', { name: /^Tipo/ }).selectOption('database');
  await pickSuggestion(page, page.getByRole('combobox', { name: /^Tecnologia/ }), { typed, option: /postgres/ });
  await page.getByRole('combobox', { name: /^Subtipo/ }).selectOption('relational');
  await page.getByRole('textbox', { name: 'Versão', exact: true }).fill('16');
}

export async function createPostgresDatabase(page: Page, name: string, typed = 'post'): Promise<void> {
  await fillPostgresDatabase(page, name, typed);
  await page.getByRole('button', { name: 'Criar componente' }).click();
  await expect(page.getByRole('heading', { name })).toBeVisible();
}
