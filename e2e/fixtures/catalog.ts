import { test as base } from '@playwright/test';
import { backendUrl } from '../env';
import { CatalogApi } from './CatalogApi';
import { BASE_TERMS } from './terms';

const SUFFIX_LENGTH = 10;

function suffixOf(testId: string, retry: number): string {
  return `${testId.replace(/[^a-z0-9]/g, '').slice(-SUFFIX_LENGTH)}r${retry}`;
}

export const test = base.extend<{ catalog: CatalogApi }>({
  catalog: async ({ playwright }, use, testInfo) => {
    const request = await playwright.request.newContext({ baseURL: backendUrl });
    const catalog = new CatalogApi(request, suffixOf(testInfo.testId, testInfo.retry));
    await Promise.all(BASE_TERMS.map(({ category, label }) => catalog.createTerm(category, label)));
    await use(catalog);
    await request.dispose();
  },
});

export { expect } from '@playwright/test';
