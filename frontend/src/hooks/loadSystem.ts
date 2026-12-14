import { ApiError } from '../services/httpClient';
import { getSystem } from '../services/systems';
import type { ProductSystem } from '../types/ProductSystem';

const SYSTEM_NOT_FOUND = 'system-not-found';

export async function loadSystem(product: string): Promise<ProductSystem | undefined> {
  try {
    return await getSystem(product);
  } catch (error: unknown) {
    if (error instanceof ApiError && error.code === SYSTEM_NOT_FOUND) {
      return undefined;
    }
    throw error;
  }
}
