import { expect, test } from './fixtures/catalog';
import type { CatalogApi } from './fixtures/CatalogApi';

async function productWithAtlante(catalog: CatalogApi, application: string, version: string): Promise<string> {
  const product = await catalog.createProduct(`search-v${version}`);
  await catalog.createSystem(product, [{ component: application, stack: [{ name: 'atlante', version }] }]);
  return product;
}

test('o filtro por atlante na versão 1 mostra só os produtos com atlante 1', async ({ page, catalog }) => {
  const application = await catalog.createApplication('search-app', [{ name: 'atlante', available_versions: ['1', '2'] }]);
  const withVersionOne = await productWithAtlante(catalog, application, '1');
  const withVersionTwo = await productWithAtlante(catalog, application, '2');

  await page.goto('/search');
  await page.getByRole('textbox', { name: 'Componente', exact: true }).fill(application);
  await page.getByRole('textbox', { name: 'Tecnologia', exact: true }).fill('atlante');
  await page.getByRole('textbox', { name: 'Versão', exact: true }).fill('1');
  await page.getByRole('button', { name: 'Buscar' }).click();

  const results = page.getByRole('region', { name: 'Resultado da busca' });
  await expect(results.getByRole('row', { name: new RegExp(withVersionOne) })).toContainText('escolhida no produto');
  await expect(results.getByRole('row', { name: new RegExp(withVersionTwo) })).toHaveCount(0);
});

test('o filtro por jboss mostra os produtos e indica que a versão é fixa no componente', async ({ page, catalog }) => {
  const application = await catalog.createApplication('search-jboss', [{ name: 'jboss', version: '8' }]);
  const product = await catalog.createProduct('search-jboss-p');
  await catalog.createSystem(product, [{ component: application }]);

  await page.goto('/search');
  await page.getByRole('textbox', { name: 'Componente', exact: true }).fill(application);
  await page.getByRole('textbox', { name: 'Tecnologia', exact: true }).fill('jboss');
  await page.getByRole('button', { name: 'Buscar' }).click();

  const row = page.getByRole('region', { name: 'Resultado da busca' }).getByRole('row', { name: new RegExp(product) });
  await expect(row).toContainText('fixa no componente');
});

test('navega entre páginas de dez resultados mantendo o produto', async ({ page, catalog }) => {
  const product = await catalog.createProduct('paginas');
  const components = [];
  for (let index = 0; index < 11; index++) {
    components.push({ component: await catalog.createApplication(`item-${String(index).padStart(2, '0')}`) });
  }
  await catalog.createSystem(product, components);
  await page.goto(`/search?product=${product}`);
  const results = page.getByRole('region', { name: 'Resultado da busca' });
  await expect(results.getByRole('link', { name: product })).toHaveCount(10);
  await page.getByRole('button', { name: 'Próxima' }).click();
  await expect(results.getByRole('link', { name: components[10].component })).toBeVisible();
  await expect(page.getByRole('button', { name: 'Próxima' })).toBeDisabled();
  await results.getByRole('link', { name: components[10].component }).click();
  await page.getByRole('link', { name: 'Resultados da busca' }).click();
  await expect(page).toHaveURL(`/search?product=${product}&page=2`);
  await expect(results.getByRole('link', { name: components[10].component })).toBeVisible();
});
