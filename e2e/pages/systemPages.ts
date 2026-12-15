import { expect, type Page } from '@playwright/test';

export async function addComponentsToSystem(page: Page, names: string[]): Promise<void> {
  for (const name of names) {
    await page.getByRole('combobox', { name: /^Adicionar componente/ }).selectOption(name);
    await page.getByRole('button', { name: 'Adicionar', exact: true }).click();
  }
  await expect(page.getByRole('region', { name: 'Componentes do sistema' }).getByRole('row')).toHaveCount(names.length + 1);
}

export async function expectPendingAtlanteChoice(page: Page, application: string): Promise<void> {
  await page.getByRole('button', { name: 'Criar sistema' }).click();
  const choice = page.getByRole('combobox', { name: `atlante em ${application}` });
  await expect(page.getByRole('alert')).toContainText('Escolha a versão do atlante');
  await expect(choice).toHaveAttribute('aria-invalid', 'true');
  await expect(choice.getByRole('option')).toHaveText(['Escolha a versão', '1', '2', '3']);
}

export async function chooseAtlanteAndSave(page: Page, application: string): Promise<void> {
  await page.getByRole('combobox', { name: `atlante em ${application}` }).selectOption('2');
  await page.getByRole('button', { name: 'Criar sistema' }).click();
  await expect(page.getByText('Sistema salvo.')).toBeVisible();
}
