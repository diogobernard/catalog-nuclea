import { beforeEach, describe, expect, it, vi } from 'vitest';
import { ApiError, request } from './httpClient';

const API = 'http://api.test';

function stubFetch(response: Response) {
  const fetchMock = vi.fn().mockResolvedValue(response);
  vi.stubGlobal('fetch', fetchMock);
  return fetchMock;
}

describe('request', () => {
  beforeEach(() => {
    vi.stubEnv('VITE_API_URL', API);
  });

  it('monta a URL a partir de VITE_API_URL e da consulta, repetindo parâmetros de lista', async () => {
    const fetchMock = stubFetch(Response.json([]));

    await request('/dictionary/suggestions', { query: { category: ['framework', 'technology'], prefix: 'a b', skip: undefined } });

    expect(fetchMock.mock.calls[0][0]).toBe(`${API}/dictionary/suggestions?category=framework&category=technology&prefix=a+b`);
  });

  it('envia o corpo como JSON e usa merge-patch no PATCH', async () => {
    const fetchMock = stubFetch(Response.json({}));

    await request('/products/pcr', { method: 'PATCH', body: { label: 'Novo' } });

    expect(fetchMock).toHaveBeenCalledWith(
      `${API}/products/pcr`,
      expect.objectContaining({
        method: 'PATCH',
        body: '{"label":"Novo"}',
        headers: expect.objectContaining({ 'Content-Type': 'application/merge-patch+json' }),
      }),
    );
  });

  it('devolve undefined quando a resposta é 204', async () => {
    stubFetch(new Response(null, { status: 204 }));

    await expect(request('/components/x', { method: 'DELETE' })).resolves.toBeUndefined();
  });

  it('converte o ProblemDetail em ApiError com status, code, detail e extensões', async () => {
    const problem = { status: 422, title: 'Versão', detail: 'A versão 4 não está disponível', code: 'version-not-available', available_versions: ['1'] };
    stubFetch(Response.json(problem, { status: 422 }));

    const error = await request('/systems').catch((failure: unknown) => failure);

    expect(error).toBeInstanceOf(ApiError);
    expect(error).toMatchObject({ status: 422, code: 'version-not-available', detail: problem.detail, extensions: { available_versions: ['1'] } });
  });

  it('usa uma mensagem padrão quando a recusa não traz ProblemDetail', async () => {
    stubFetch(new Response('erro', { status: 500 }));

    await expect(request('/products')).rejects.toMatchObject({ status: 500, detail: expect.stringContaining('recusou') });
  });

  it('informa a falha de rede com status 0', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('failed')));

    await expect(request('/products')).rejects.toMatchObject({ status: 0 });
  });

  it('repassa o cancelamento da requisição', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new DOMException('abortada', 'AbortError')));

    await expect(request('/products')).rejects.toMatchObject({ name: 'AbortError' });
  });
});
