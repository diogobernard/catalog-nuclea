import { beforeEach, describe, expect, it } from 'vitest';
import { API_URL, stubApi } from '../test/fetchStub';
import { createProduct, getProduct, listProducts, updateProduct } from './products';

describe('services/products', () => {
  let sent: ReturnType<typeof stubApi>;

  beforeEach(() => {
    sent = stubApi();
  });

  it('lista só os produtos ativos por padrão', async () => {
    await listProducts();

    expect(sent()).toMatchObject({ url: `${API_URL}/products`, method: 'GET' });
  });

  it('inclui os desativados quando pedido', async () => {
    await listProducts(true);

    expect(sent().url).toBe(`${API_URL}/products?include_inactive=true`);
  });

  it('consulta o produto pela sigla', async () => {
    await getProduct('pcr');

    expect(sent().url).toBe(`${API_URL}/products/pcr`);
  });

  it('cria o produto sem campos vazios', async () => {
    await createProduct({ name: 'pcr', label: 'Pagamentos', segmentation: 'pagamentos', sub_segmentation: 'cartoes' });

    expect(sent()).toMatchObject({
      method: 'POST',
      body: '{"name":"pcr","label":"Pagamentos","segmentation":"pagamentos","sub_segmentation":"cartoes"}',
    });
  });

  it('altera o produto só com o corpo do patch', async () => {
    await updateProduct('pcr', { active: false });

    expect(sent()).toMatchObject({ url: `${API_URL}/products/pcr`, method: 'PATCH', body: '{"active":false}' });
  });
});
