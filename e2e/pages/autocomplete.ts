import type { Locator, Page } from '@playwright/test';

export async function pickSuggestion(page: Page, field: Locator, selection: { typed: string; option: RegExp }): Promise<void> {
  await field.fill(selection.typed);
  await page.getByRole('option', { name: selection.option }).click();
}
