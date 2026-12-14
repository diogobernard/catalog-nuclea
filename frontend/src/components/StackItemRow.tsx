import type { StackItemDraft } from '../views/components/componentDraft';
import { Button } from './Button';
import { DictionaryAutocomplete } from './DictionaryAutocomplete';
import { SelectField } from './SelectField';
import { TextField } from './TextField';

const FORMS = [
  { value: 'fixed', label: 'Versão fixa' },
  { value: 'variable', label: 'Versões disponíveis' },
];

type StackItemRowProps = {
  position: number;
  item: StackItemDraft;
  onChange: (item: StackItemDraft) => void;
  onRemove: () => void;
};

export function StackItemRow({ position, item, onChange, onRemove }: StackItemRowProps) {
  const fixed = item.fixed;
  return (
    <div role="group" aria-label={`Tecnologia ${position}`} className="grid gap-3 rounded-md border border-line bg-surface p-3 sm:grid-cols-3">
      <DictionaryAutocomplete
        label={`Tecnologia ${position}`}
        categories={['framework', 'technology']}
        createCategory="technology"
        value={item.name}
        onChange={(name) => onChange({ ...item, name })}
      />
      <SelectField label={`Forma da versão ${position}`} value={fixed ? 'fixed' : 'variable'} options={FORMS} onChange={(form) => onChange({ ...item, fixed: form === 'fixed' })} />
      <TextField
        label={fixed ? `Versão ${position}` : `Versões disponíveis ${position}`}
        hint={fixed ? undefined : 'Separe as versões por vírgula, como 1, 2, 3.'}
        value={fixed ? item.version : item.versions}
        onChange={(value) => onChange(fixed ? { ...item, version: value } : { ...item, versions: value })}
      />
      <div className="sm:col-span-3">
        <Button label={`Remover tecnologia ${position}`} variant="secondary" onClick={onRemove} />
      </div>
    </div>
  );
}
