import type { KeyboardEventHandler } from 'react';
import type { FieldProps } from './FormField';
import { optionId } from './SuggestionList';

type AutocompleteInputProps = {
  field: FieldProps;
  listId: string;
  value: string;
  expanded: boolean;
  activeIndex: number;
  onType: (text: string) => void;
  onKeyDown: KeyboardEventHandler<HTMLInputElement>;
  onBlur: () => void;
};

export function AutocompleteInput({ field, listId, value, expanded, activeIndex, onType, onKeyDown, onBlur }: AutocompleteInputProps) {
  const activeId = expanded && activeIndex >= 0 ? optionId(listId, activeIndex) : undefined;
  return (
    <input
      id={field.id}
      aria-describedby={field['aria-describedby']}
      aria-invalid={field['aria-invalid']}
      type="text"
      role="combobox"
      autoComplete="off"
      value={value}
      aria-expanded={expanded}
      aria-controls={listId}
      aria-autocomplete="list"
      aria-activedescendant={activeId}
      onChange={(event) => onType(event.target.value)}
      onKeyDown={onKeyDown}
      onBlur={onBlur}
      className="w-full rounded-md border border-line bg-surface px-3 py-2 aria-[invalid=true]:border-danger"
    />
  );
}
