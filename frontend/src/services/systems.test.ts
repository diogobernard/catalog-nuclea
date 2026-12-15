import { beforeEach, describe, expect, it } from 'vitest';
import { API_URL, stubApi } from '../test/fetchStub';
import { getProductGraph } from './graph';
import { searchCatalog } from './search';
import { createSystem, getSystem, updateSystem } from './systems';

describe('services/systems, graph e search', () => {
  let sent: ReturnType<typeof stubApi>;

  beforeEach(() => {
    sent = stubApi();
  });

  it('consulta o sistema do produto', async () => {
    await getSystem('pcr');

    expect(sent().url).toBe(`${API_URL}/systems/pcr`);
  });

  it('cria o sistema com as escolhas de versão', async () => {
    const system = { product: 'pcr', components: [{ component: 'connector-cd-plugin', stack: [{ name: 'atlante', version: '2' }] }] };

    await createSystem(system);

    expect(sent()).toMatchObject({ method: 'POST', body: JSON.stringify(system) });
  });

  it('altera o sistema com a lista completa', async () => {
    await updateSystem('pcr', { components: [{ component: 'db-firp-core' }] });

    expect(sent()).toMatchObject({ method: 'PATCH', body: '{"components":[{"component":"db-firp-core"}]}' });
  });

  it('consulta o grafo do produto', async () => {
    await getProductGraph('pcr');

    expect(sent().url).toBe(`${API_URL}/products/pcr/graph`);
  });

  it('busca com os filtros informados', async () => {
    await searchCatalog({ technology: 'atlante', version: '1' });

    expect(sent().url).toBe(`${API_URL}/search?technology=atlante&version=1&page=1`);
  });

  it('busca incluindo produtos desativados', async () => {
    await searchCatalog({ include_inactive: true });

    expect(sent().url).toBe(`${API_URL}/search?include_inactive=true&page=1`);
  });
});
