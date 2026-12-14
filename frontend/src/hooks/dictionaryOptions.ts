import type { TermSuggestion } from '../types/TermSuggestion';

export type AutocompleteOption = {
  id: string;
  label: string;
  detail?: string;
  value: string;
  creates: boolean;
};

export function buildOptions(suggestions: TermSuggestion[], typed: string, loading: boolean): AutocompleteOption[] {
  const terms = suggestions.map((suggestion) => ({
    id: suggestion.id,
    label: suggestion.label,
    detail: suggestion.key,
    value: suggestion.key,
    creates: false,
  }));
  const text = typed.trim();
  const hasExact = suggestions.some((suggestion) => suggestion.exact);
  if (text === '' || loading || hasExact) {
    return terms;
  }
  return [...terms, { id: 'new-term', label: `Salvar "${text}" como termo novo`, value: text, creates: true }];
}

export function describeStatus(suggestions: TermSuggestion[], typed: string, loading: boolean): string {
  if (loading) {
    return 'Buscando sugestões…';
  }
  const exact = suggestions.find((suggestion) => suggestion.exact);
  if (exact && exact.key !== typed.trim()) {
    return `Será gravado como ${exact.key}`;
  }
  const count = suggestions.length;
  return count === 0 ? '' : `${count} ${count === 1 ? 'sugestão disponível' : 'sugestões disponíveis'}`;
}
