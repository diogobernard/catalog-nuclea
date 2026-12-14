import { listTerms } from '../services/dictionary';
import type { DictionaryCategory } from '../types/DictionaryCategory';
import type { DictionaryTerm } from '../types/DictionaryTerm';
import { type Resource, useResource } from './useResource';

export type TermsState = Omit<Resource<DictionaryTerm[]>, 'data'> & { terms: DictionaryTerm[] };

export function useTerms(category: DictionaryCategory): TermsState {
  const { data, loading, error, reload } = useResource(() => listTerms(category), `terms:${category}`);
  return { terms: data ?? [], loading, error, reload };
}
