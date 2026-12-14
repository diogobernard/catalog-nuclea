import { useId } from 'react';
import { useAutocomplete } from '../hooks/useAutocomplete';
import type { DictionaryCategory } from '../types/DictionaryCategory';
import { AutocompleteInput } from './AutocompleteInput';
import { FormField } from './FormField';
import { ProblemAlert } from './ProblemAlert';
import { SuggestionList } from './SuggestionList';

type DictionaryAutocompleteProps = {
  label: string;
  categories: DictionaryCategory[];
  value: string;
  onChange: (value: string) => void;
  required?: boolean;
  createCategory?: DictionaryCategory;
};

export function DictionaryAutocomplete({ label, required, ...settings }: DictionaryAutocompleteProps) {
  const listId = useId();
  const autocomplete = useAutocomplete(settings);
  const { navigation, options, expanded } = autocomplete;
  return (
    <FormField label={label} required={required} error={autocomplete.searchError}>
      {(field) => (
        <div className="relative">
          <AutocompleteInput
            field={field}
            listId={listId}
            value={settings.value}
            expanded={expanded}
            activeIndex={navigation.activeIndex}
            onType={autocomplete.type}
            onKeyDown={(event) => navigation.onKeyDown(event, autocomplete.choose)}
            onBlur={navigation.close}
          />
          {expanded && (
            <SuggestionList id={listId} label={label} options={options} activeIndex={navigation.activeIndex} onChoose={autocomplete.choose} />
          )}
          <p role="status" className="mt-1 min-h-4 text-xs text-ink-muted">{autocomplete.status}</p>
          <ProblemAlert error={autocomplete.creationError} />
        </div>
      )}
    </FormField>
  );
}
