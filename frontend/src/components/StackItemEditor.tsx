import { Button } from './Button';
import { StackItemRow } from './StackItemRow';
import { type StackItemDraft, EMPTY_STACK_ITEM } from '../views/components/componentDraft';

type StackItemEditorProps = { items: StackItemDraft[]; onChange: (items: StackItemDraft[]) => void };

export function StackItemEditor({ items, onChange }: StackItemEditorProps) {
  const replace = (index: number, item: StackItemDraft): void =>
    onChange(items.map((current, position) => (position === index ? item : current)));
  return (
    <fieldset className="flex flex-col gap-3">
      <legend className="font-medium">Stack</legend>
      {items.length === 0 && <p className="text-ink-muted">Nenhuma tecnologia na stack.</p>}
      {items.map((item, index) => (
        <StackItemRow
          key={index}
          position={index + 1}
          item={item}
          onChange={(changed) => replace(index, changed)}
          onRemove={() => onChange(items.filter((_, position) => position !== index))}
        />
      ))}
      <div>
        <Button label="Adicionar tecnologia" variant="secondary" onClick={() => onChange([...items, EMPTY_STACK_ITEM])} />
      </div>
    </fieldset>
  );
}
