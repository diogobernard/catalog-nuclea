import { createTerm } from '../services/dictionary';
import type { ApiError } from '../services/httpClient';
import type { DictionaryCategory } from '../types/DictionaryCategory';
import { useSubmit } from './useSubmit';

export type TermCreation = {
  create: (label: string) => Promise<void>;
  creating: boolean;
  error?: ApiError;
};

export function useCreateTerm(category: DictionaryCategory, onCreated: (key: string) => void): TermCreation {
  const { submit, submitting, error } = useSubmit(createTerm);

  const create = async (label: string): Promise<void> => {
    const term = await submit({ category, label });
    if (term) {
      onCreated(term.key);
    }
  };

  return { create, creating: submitting, error };
}
