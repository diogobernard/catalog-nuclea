import { createApplicationWithAtlante, createPostgresDatabase, fillPostgresDatabase } from './pages/componentPages';
import { createDatabaseIntegration } from './pages/integrationPages';
import { createProductThroughUi, openProductLink } from './pages/productPages';
import { addComponentsToSystem, chooseAtlanteAndSave, expectPendingAtlanteChoice } from './pages/systemPages';
import { expect, test } from './fixtures/catalog';

test('cadastra produto, componentes, sistema e integração pela interface, nessa ordem', async ({ page, catalog }) => {
  const product = catalog.uniqueName('reg');
  const application = catalog.uniqueName('reg-app');
  const database = catalog.uniqueName('reg-db');

  await test.step('cadastra o produto', () => createProductThroughUi(page, { name: product, label: `Produto ${product}` }));
  await test.step('cadastra a aplicação com atlante e o banco', async () => {
    await createApplicationWithAtlante(page, application);
    await createPostgresDatabase(page, database);
  });
  await test.step('monta o sistema e indica a escolha de atlante pendente', async () => {
    await page.goto(`/products/${product}`);
    await openProductLink(page, 'Sistema');
    await addComponentsToSystem(page, [application, database]);
    await expectPendingAtlanteChoice(page, application);
  });
  await test.step('escolhe uma das versões disponíveis e salva', () => chooseAtlanteAndSave(page, application));
  await test.step('cadastra a integração com o banco', async () => {
    await page.goto(`/products/${product}`);
    await openProductLink(page, 'Integrações');
    await createDatabaseIntegration(page, { origin: application, destination: database, description: `grava ${product}` });
  });
});

test('o nome de componente em uso exibe a mensagem da API', async ({ page, catalog }) => {
  const existing = await catalog.createDatabase('reg-dup');

  await fillPostgresDatabase(page, existing);
  await page.getByRole('button', { name: 'Criar componente' }).click();

  await expect(page.getByRole('alert')).toContainText(`O nome ${existing} já está em uso por outro componente`);
});

test('editar só o rótulo do produto mantém as segmentações', async ({ page, catalog }) => {
  const product = await catalog.createProduct('reg-edit');

  await page.goto(`/products/${product}`);
  await page.getByRole('textbox', { name: /^Rótulo/ }).fill('Rótulo novo');
  await page.getByRole('button', { name: 'Salvar alterações' }).click();
  await expect(page.getByText('Alterações salvas.')).toBeVisible();
  await page.reload();

  await expect(page.getByRole('textbox', { name: /^Rótulo/ })).toHaveValue('Rótulo novo');
  await expect(page.getByRole('combobox', { name: /^Segmentação/ })).toHaveValue('pagamentos');
  await expect(page.getByRole('combobox', { name: /^Subsegmentação/ })).toHaveValue('cartoes');
});

test('a exclusão de componente em uso exibe os produtos e as integrações que o usam', async ({ page, catalog }) => {
  const product = await catalog.createProduct('reg-use');
  const application = await catalog.createApplication('reg-use-app');
  const database = await catalog.createDatabase('reg-use-db');
  await catalog.createSystem(product, [{ component: application }, { component: database }]);
  await catalog.createIntegration({ product, origin_id: application, destination_id: database, protocol: 'jdbc', permission: 'read' });

  await page.goto(`/components/${database}`);
  await page.getByRole('button', { name: 'Excluir componente' }).click();
  await page.getByRole('button', { name: 'Confirmar exclusão' }).click();

  await expect(page.getByRole('alert')).toContainText('Conflito com o estado atual');
  await expect(page.getByRole('region', { name: 'Produtos que usam o componente' })).toContainText(product);
  await expect(page.getByRole('region', { name: 'Integrações que usam o componente' })).toContainText(application);
});

test('converte espaços no nome do componente ao sair do campo', async ({ page }) => {
  await page.goto('/components/new');
  const name = page.getByRole('textbox', { name: /^Nome/ });
  await name.fill('sistema  externo');
  await name.blur();
  await expect(name).toHaveValue('sistema-externo');
});
