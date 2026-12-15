import type { ApiError } from '../services/httpClient';
import type { DictionaryCategory } from '../types/DictionaryCategory';
import { type AutocompleteOption, buildOptions, describeStatus } from './dictionaryOptions';
import { useCreateTerm } from './useCreateTerm';
import { useDictionarySuggestions } from './useDictionarySuggestions';
import { type ListNavigation, useListNavigation } from './useListNavigation';

export type AutocompleteSettings = {
  categories: DictionaryCategory[];
  value: string;
  createCategory?: DictionaryCategory;
  onChange: (value: string) => void;
};

export type Autocomplete = {
  options: AutocompleteOption[];
  navigation: ListNavigation;
  expanded: boolean;
  status: string;
  searchError?: string;
  creationError?: ApiError;
  choose: (index: number) => void;
  type: (text: string) => void;
};

export function useAutocomplete(settings: AutocompleteSettings): Autocomplete {
  const { categories, value, createCategory, onChange } = settings;
  const { suggestions, loading, error } = useDictionarySuggestions(categories, value);
  const options = buildOptions(suggestions, value, loading);
  const navigation = useListNavigation(options.length);
  const creation = useCreateTerm(createCategory ?? categories[0], onChange);
  const choose = (index: number): void => {
    const option = options[index];
    navigation.close();
    if (!option.creates) {
      onChange(option.value);
      return;
    }
    void creation.create(option.value);
  };
  const type = (text: string): void => {
    onChange(text);
    navigation.show();
  };
  return {
    options,
    navigation,
    expanded: navigation.open && options.length > 0,
    status: creation.creating ? 'Salvando termo…' : describeStatus(suggestions, value, loading),
    searchError: error,
    creationError: creation.error,
    choose,
    type,
  };
}
