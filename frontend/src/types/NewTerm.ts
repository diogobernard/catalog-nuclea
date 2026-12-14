import type { DictionaryCategory } from './DictionaryCategory';

export type NewTerm = {
  category: DictionaryCategory;
  label: string;
  key?: string;
};
