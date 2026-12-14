import { vi } from 'vitest';

export const API_URL = 'http://api.test';

export type SentRequest = { url: string; method?: string; body?: string; signal?: AbortSignal | null };

export function stubApi(): () => SentRequest {
  vi.stubEnv('VITE_API_URL', API_URL);
  const fetchMock = vi.fn().mockImplementation(() => Promise.resolve(Response.json({})));
  vi.stubGlobal('fetch', fetchMock);
  return () => {
    const [url, init] = fetchMock.mock.calls[0] as [string, RequestInit];
    return { url, method: init.method, body: init.body as string | undefined, signal: init.signal };
  };
}
