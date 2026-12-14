import type { DictionaryCategory } from '../types/DictionaryCategory';
import type { DictionaryTerm } from '../types/DictionaryTerm';
import type { NewTerm } from '../types/NewTerm';
import type { TermSuggestion } from '../types/TermSuggestion';
import { request } from './httpClient';
import { withoutEmptyFields } from './requestBody';

export type SuggestionQuery = {
  categories: DictionaryCategory[];
  prefix: string;
  limit?: number;
};

export function suggestTerms(query: SuggestionQuery, signal?: AbortSignal): Promise<TermSuggestion[]> {
  const { categories, prefix, limit } = query;
  return request<TermSuggestion[]>('/dictionary/suggestions', { query: { category: categories, prefix, limit }, signal });
}

export function createTerm(input: NewTerm): Promise<DictionaryTerm> {
  return request<DictionaryTerm>('/dictionary/terms', { method: 'POST', body: withoutEmptyFields(input) });
}

export function listTerms(category: DictionaryCategory): Promise<DictionaryTerm[]> {
  return request<DictionaryTerm[]>('/dictionary/terms', { query: { category } });
}
