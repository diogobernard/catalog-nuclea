import type { DictionaryCategory } from './DictionaryCategory';

export type DictionaryTerm = {
  id: string;
  category: DictionaryCategory;
  key: string;
  label: string;
  synonyms?: string[];
  active: boolean;
};
