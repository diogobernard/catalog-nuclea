import { beforeEach, describe, expect, it } from 'vitest';
import { API_URL, stubApi } from '../test/fetchStub';
import { createComponent, deleteComponent, getComponent, getUsages, listComponents, updateComponent } from './components';

describe('services/components', () => {
  let sent: ReturnType<typeof stubApi>;

  beforeEach(() => {
    sent = stubApi();
  });

  it('filtra a lista pelo tipo', async () => {
    await listComponents('database');

    expect(sent().url).toBe(`${API_URL}/components?type=database`);
  });

  it('lista sem filtro', async () => {
    await listComponents();

    expect(sent().url).toBe(`${API_URL}/components`);
  });

  it('consulta o componente e os usos pelo nome', async () => {
    await getComponent('atl.client.batch.01');

    expect(sent().url).toBe(`${API_URL}/components/atl.client.batch.01`);
  });

  it('consulta os usos do componente', async () => {
    await getUsages('db-firp-core');

    expect(sent().url).toBe(`${API_URL}/components/db-firp-core/usages`);
  });

  it('cria o componente sem campos vazios', async () => {
    await createComponent({ name: 'cliente', type: 'external', description: '', info: { kind: 'person' } });

    expect(sent()).toMatchObject({ method: 'POST', body: '{"name":"cliente","type":"external","info":{"kind":"person"}}' });
  });

  it('altera o componente com o patch', async () => {
    await updateComponent('cliente', { description: null });

    expect(sent()).toMatchObject({ method: 'PATCH', body: '{"description":null}' });
  });

  it('exclui o componente', async () => {
    await deleteComponent('cliente');

    expect(sent()).toMatchObject({ url: `${API_URL}/components/cliente`, method: 'DELETE' });
  });
});
