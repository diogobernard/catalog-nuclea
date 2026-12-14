import type { DictionaryCategory } from './DictionaryCategory';

export type TermSuggestion = {
  id: string;
  category: DictionaryCategory;
  key: string;
  label: string;
  exact: boolean;
};
