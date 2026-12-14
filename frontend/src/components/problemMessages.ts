import type { ApiError } from '../services/httpClient';

export type FieldMessage = { field: string; message: string };

const TITLES: Record<number, string> = {
  0: 'Sem conexão com a API',
  400: 'Dados inválidos',
  404: 'Não encontrado',
  409: 'Conflito com o estado atual',
  422: 'Regra do catálogo não atendida',
  503: 'Banco indisponível',
};
const DEFAULT_TITLE = 'Não foi possível concluir a operação';

export function titleFor(error: ApiError): string {
  return TITLES[error.status] ?? DEFAULT_TITLE;
}

function isFieldMessage(value: unknown): value is FieldMessage {
  return typeof value === 'object' && value !== null && 'field' in value && 'message' in value;
}

export function fieldMessages(error: ApiError): FieldMessage[] {
  const errors = error.extensions.errors;
  return Array.isArray(errors) ? errors.filter(isFieldMessage) : [];
}
