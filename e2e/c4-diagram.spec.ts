import { expect, test } from './fixtures/catalog';
import type { CatalogApi } from './fixtures/CatalogApi';

type Drawing = { product: string; application: string; database: string; queue: string; person: string; external: string };

async function seedDrawing(catalog: CatalogApi): Promise<Drawing> {
  const product = await catalog.createProduct('c4');
  const drawing = {
    product,
    application: await catalog.createApplication('c4-app'),
    database: await catalog.createDatabase('c4-db'),
    queue: await catalog.createMessaging('c4-queue'),
    person: await catalog.createExternal('c4-person', 'person'),
    external: await catalog.createExternal('c4-ext', 'system'),
  };
  const { application, database, queue, person, external } = drawing;
  await catalog.createSystem(product, [application, database, queue, person, external].map((component) => ({ component })));
  const link = { product, protocol: 'jdbc' };
  await catalog.createIntegration({ ...link, origin_id: application, destination_id: database, permission: 'read', description: 'grava pedidos' });
  await catalog.createIntegration({ ...link, origin_id: application, destination_id: queue, mode: 'async', protocol: 'http' });
  await catalog.createIntegration({ ...link, origin_id: person, destination_id: application, protocol: 'http' });
  return drawing;
}

test('cada elemento tem a forma C4 do tipo e cada integração mostra descrição, modo e protocolo', async ({ page, catalog }) => {
  const { product, application, database, queue, person, external } = await seedDrawing(catalog);

  await page.goto(`/products/${product}/diagram`);

  await expect(page.getByRole('link', { name: `${application} (Container)` })).toBeVisible();
  await expect(page.getByRole('link', { name: `${database} (ContainerDb)` })).toBeVisible();
  await expect(page.getByRole('link', { name: `${queue} (ContainerQueue)` })).toBeVisible();
  await expect(page.getByRole('link', { name: `${person} (Person)` })).toBeVisible();
  await expect(page.getByRole('link', { name: `${external} (System_Ext)` })).toBeVisible();
  const drawing = page.getByRole('region', { name: 'Desenho C4 do produto' });
  await expect(drawing.getByText('Elemento externo · Pessoa')).toBeVisible();
  await expect(drawing.getByText('Elemento externo · Sistema')).toBeVisible();
  await expect(drawing.getByText('grava pedidos')).toBeVisible();
  await expect(drawing.getByText('sync · jdbc')).toBeVisible();
  await expect(drawing.getByText('async · http')).toBeVisible();
});

test('a alternativa textual lista os componentes e as integrações do desenho', async ({ page, catalog }) => {
  const { product, application, database } = await seedDrawing(catalog);

  await page.goto(`/products/${product}/diagram`);

  const components = page.getByRole('region', { name: 'Componentes do desenho' });
  await expect(components.getByRole('row', { name: new RegExp(database) })).toContainText('Banco de dados');
  const integrations = page.getByRole('region', { name: 'Integrações do desenho' });
  await expect(integrations.getByRole('row', { name: new RegExp(`${application} ${database}`) })).toContainText('grava pedidos');
});

test('o link do produto abre o desenho e o clique em um componente abre o seu cadastro', async ({ page, catalog }) => {
  const { product, application } = await seedDrawing(catalog);

  await page.goto(`/products/${product}`);
  await page.getByRole('navigation', { name: 'Relacionados ao produto' }).getByRole('link', { name: 'Desenho C4' }).click();
  await page.getByRole('link', { name: `${application} (Container)` }).click();

  await expect(page).toHaveURL(new RegExp(`/components/${application}$`));
  await expect(page.getByRole('heading', { name: application })).toBeVisible();
});

test('o selo do React Flow tem contraste suficiente sobre o fundo branco', async ({ page, catalog }) => {
  const { product } = await seedDrawing(catalog);

  await page.goto(`/products/${product}/diagram`);

  const attribution = page.getByRole('link', { name: 'React Flow attribution' });
  await expect(attribution).toHaveCSS('color', 'rgb(74, 92, 100)');
});
