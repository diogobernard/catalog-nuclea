import { deleteComponent } from '../services/components';
import type { ApiError } from '../services/httpClient';
import type { ComponentUsages } from '../types/ComponentUsages';
import { useSubmit } from './useSubmit';

export type ComponentDeletion = {
  remove: () => Promise<boolean>;
  removing: boolean;
  error?: ApiError;
  refusedUsages?: ComponentUsages;
};

function usagesOf(error?: ApiError): ComponentUsages | undefined {
  const usages = error?.extensions.usages;
  return typeof usages === 'object' && usages !== null ? (usages as ComponentUsages) : undefined;
}

export function useComponentDeletion(name: string): ComponentDeletion {
  const { submit, submitting, error } = useSubmit(async (): Promise<boolean> => {
    await deleteComponent(name);
    return true;
  });
  const remove = async (): Promise<boolean> => (await submit(undefined)) === true;
  return { remove, removing: submitting, error, refusedUsages: usagesOf(error) };
}
