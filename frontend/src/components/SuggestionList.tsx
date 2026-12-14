import type { AutocompleteOption } from '../hooks/dictionaryOptions';

type SuggestionListProps = {
  id: string;
  label: string;
  options: AutocompleteOption[];
  activeIndex: number;
  onChoose: (index: number) => void;
};

export const optionId = (listId: string, index: number): string => `${listId}-option-${index}`;

export function SuggestionList({ id, label, options, activeIndex, onChoose }: SuggestionListProps) {
  return (
    <ul
      id={id}
      role="listbox"
      aria-label={label}
      onMouseDown={(event) => event.preventDefault()}
      className="absolute z-10 mt-1 max-h-64 w-full overflow-auto rounded-md border border-line bg-surface py-1 shadow-md"
    >
      {options.map((option, index) => (
        <li
          key={option.id}
          id={optionId(id, index)}
          role="option"
          aria-selected={index === activeIndex}
          onClick={() => onChoose(index)}
          className={`flex cursor-pointer items-baseline justify-between gap-3 px-3 py-2 ${
            index === activeIndex ? 'bg-brand-tint' : 'hover:bg-canvas'
          } ${option.creates ? 'border-t border-line font-medium text-brand' : ''}`}
        >
          <span>{option.label}</span>
          {option.detail && <span className="font-mono text-xs text-ink-muted">{option.detail}</span>}
        </li>
      ))}
    </ul>
  );
}
