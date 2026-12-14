import { ApiError } from '../services/httpClient';

const UNKNOWN_ERROR_STATUS = 0;
const UNKNOWN_ERROR_DETAIL = 'Ocorreu um erro inesperado. Tente novamente.';

export function asApiError(error: unknown): ApiError {
  return error instanceof ApiError ? error : new ApiError(UNKNOWN_ERROR_STATUS, UNKNOWN_ERROR_DETAIL);
}
