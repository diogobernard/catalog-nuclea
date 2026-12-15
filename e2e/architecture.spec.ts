import { expect, test } from './fixtures/catalog';

test('abre as áreas de arquitetura pelo menu móvel e mantém o produto nas abas', async ({ page, catalog }) => {
  const product = await catalog.createProduct('menu');
  const application = await catalog.createApplication('menu-app');
  await catalog.createSystem(product, [{ component: application }]);
  await page.setViewportSize({ width: 390, height: 844 });
  await page.goto('/');

  await page.getByRole('button', { name: 'Menu' }).click();
  const menu = page.getByRole('navigation', { name: 'Principal' });
  await menu.getByRole('link', { name: 'Sistemas' }).click();
  await page.getByRole('searchbox', { name: 'Filtrar produtos' }).fill(product);
  await page.getByRole('link', { name: `Abrir sistema de ${product}`, exact: true }).click();

  await expect(page.getByRole('heading', { name: 'Sistema do produto' })).toBeVisible();
  await expect(page.getByRole('button', { name: 'Menu' })).toHaveAttribute('aria-expanded', 'false');
  const sections = page.getByRole('navigation', { name: 'Seções do produto' });
  await sections.getByRole('link', { name: 'Integrações' }).click();
  await expect(page).toHaveURL(`/products/${product}/integrations`);
  await expect(page.getByText(/pelo menos dois componentes/)).toBeVisible();
  await sections.getByRole('link', { name: 'Desenho C4' }).click();
  await expect(page.getByRole('link', { name: `${application} (Container)` })).toBeVisible();
  await expect(page.getByRole('button', { name: 'Exportar' })).toBeEnabled();
  await page.getByRole('link', { name: 'Lista de desenhos C4' }).click();
  await expect(page).toHaveURL('/diagram');
});
