import { useEffect, useState } from 'react';
import { suggestTerms } from '../services/dictionary';
import type { DictionaryCategory } from '../types/DictionaryCategory';
import type { TermSuggestion } from '../types/TermSuggestion';
import { asApiError } from './asApiError';

type Settled = { searchKey: string; suggestions: TermSuggestion[]; error?: string };

export type DictionarySuggestions = {
  suggestions: TermSuggestion[];
  loading: boolean;
  error?: string;
};

const CATEGORY_SEPARATOR = '|';

export function useDictionarySuggestions(categories: DictionaryCategory[], typed: string): DictionarySuggestions {
  const [settled, setSettled] = useState<Settled>();
  const prefix = typed.trim();
  const categoryKey = categories.join(CATEGORY_SEPARATOR);
  const searchKey = `${categoryKey}:${prefix}`;

  useEffect(() => {
    if (prefix === '') {
      return undefined;
    }
    const controller = new AbortController();
    const query = { categories: categoryKey.split(CATEGORY_SEPARATOR) as DictionaryCategory[], prefix };
    suggestTerms(query, controller.signal).then(
      (suggestions) => !controller.signal.aborted && setSettled({ searchKey, suggestions }),
      (failure: unknown) =>
        !controller.signal.aborted && setSettled({ searchKey, suggestions: [], error: asApiError(failure).detail }),
    );
    return () => controller.abort();
  }, [searchKey, prefix, categoryKey]);

  const current = prefix !== '' && settled?.searchKey === searchKey ? settled : undefined;
  return { suggestions: current?.suggestions ?? [], loading: prefix !== '' && !current, error: current?.error };
}
