import type { ProblemDetail } from '../types/ProblemDetail';

type QueryValue = string | number | boolean | undefined;

type RequestOptions = {
  method?: string;
  body?: unknown;
  query?: Record<string, QueryValue | QueryValue[]>;
  signal?: AbortSignal;
};

const JSON_TYPE = 'application/json';
const MERGE_PATCH_TYPE = 'application/merge-patch+json';
const NO_CONTENT_STATUS = 204;
const NETWORK_ERROR_STATUS = 0;
const NETWORK_ERROR_DETAIL = 'Não foi possível conectar à API. Verifique se o backend está em execução e tente novamente.';
const STANDARD_FIELDS = ['type', 'title', 'status', 'detail', 'instance', 'code'];
const UNEXPECTED_ERROR_DETAIL = 'A API recusou a operação sem detalhar o motivo. Tente novamente em instantes.';

export class ApiError extends Error {
  readonly status: number;
  readonly code?: string;
  readonly detail: string;
  readonly extensions: Record<string, unknown>;

  constructor(status: number, detail: string, code?: string, extensions: Record<string, unknown> = {}) {
    super(detail);
    this.name = 'ApiError';
    this.status = status;
    this.code = code;
    this.detail = detail;
    this.extensions = extensions;
  }
}

function buildUrl(path: string, query: RequestOptions['query'] = {}): string {
  const params = new URLSearchParams();
  Object.entries(query).forEach(([name, value]) => {
    [value].flat().forEach((item) => item !== undefined && params.append(name, String(item)));
  });
  const queryString = params.toString();
  return `${import.meta.env.VITE_API_URL}${path}${queryString ? `?${queryString}` : ''}`;
}

async function toApiError(response: Response): Promise<ApiError> {
  const problem = (await response.json().catch(() => undefined)) as ProblemDetail | undefined;
  if (!problem || typeof problem !== 'object') {
    return new ApiError(response.status, UNEXPECTED_ERROR_DETAIL);
  }
  const extensions = Object.fromEntries(Object.entries(problem).filter(([field]) => !STANDARD_FIELDS.includes(field)));
  return new ApiError(response.status, problem.detail ?? problem.title ?? UNEXPECTED_ERROR_DETAIL, problem.code, extensions);
}

async function send(url: string, options: RequestOptions): Promise<Response> {
  const { method = 'GET', body, signal } = options;
  const contentType = method === 'PATCH' ? MERGE_PATCH_TYPE : JSON_TYPE;
  const headers: Record<string, string> =
    body === undefined ? { Accept: JSON_TYPE } : { Accept: JSON_TYPE, 'Content-Type': contentType };
  try {
    return await fetch(url, { method, headers, signal, body: body === undefined ? undefined : JSON.stringify(body) });
  } catch (error: unknown) {
    if (error instanceof DOMException && error.name === 'AbortError') {
      throw error;
    }
    throw new ApiError(NETWORK_ERROR_STATUS, NETWORK_ERROR_DETAIL);
  }
}

export async function request<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const response = await send(buildUrl(path, options.query), options);
  if (!response.ok) {
    throw await toApiError(response);
  }
  return response.status === NO_CONTENT_STATUS ? (undefined as T) : ((await response.json()) as T);
}
