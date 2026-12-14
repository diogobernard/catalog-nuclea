import { beforeEach, describe, expect, it } from 'vitest';
import { API_URL, stubApi } from '../test/fetchStub';
import { createTerm, listTerms, suggestTerms } from './dictionary';
import { createIntegration, deleteIntegration, listIntegrations, updateIntegration } from './integrations';

describe('services/integrations e dictionary', () => {
  let sent: ReturnType<typeof stubApi>;

  beforeEach(() => {
    sent = stubApi();
  });

  it('lista as integrações do produto', async () => {
    await listIntegrations('pcr');

    expect(sent().url).toBe(`${API_URL}/integrations?product=pcr`);
  });

  it('cria a integração sem a descrição vazia', async () => {
    const input = { product: 'pcr', origin_id: 'a', destination_id: 'b', mode: 'sync' as const, protocol: 'https', description: '' };

    await createIntegration(input);

    expect(sent().body).toBe('{"product":"pcr","origin_id":"a","destination_id":"b","mode":"sync","protocol":"https"}');
  });

  it('remove a permissão com patch null e exclui a integração', async () => {
    await updateIntegration('abc', { permission: null });
    expect(sent()).toMatchObject({ url: `${API_URL}/integrations/abc`, method: 'PATCH', body: '{"permission":null}' });

    sent = stubApi();
    await deleteIntegration('abc');
    expect(sent().method).toBe('DELETE');
  });

  it('pede sugestões com categorias repetidas, prefixo e sinal de cancelamento', async () => {
    const controller = new AbortController();

    await suggestTerms({ categories: ['framework', 'technology'], prefix: 'post' }, controller.signal);

    expect(sent().url).toBe(`${API_URL}/dictionary/suggestions?category=framework&category=technology&prefix=post`);
    expect(sent().signal).toBe(controller.signal);
  });

  it('cria e lista termos do dicionário', async () => {
    await createTerm({ category: 'technology', label: 'Kafka' });
    expect(sent().body).toBe('{"category":"technology","label":"Kafka"}');

    sent = stubApi();
    await listTerms('technology');
    expect(sent().url).toBe(`${API_URL}/dictionary/terms?category=technology`);
  });
});
