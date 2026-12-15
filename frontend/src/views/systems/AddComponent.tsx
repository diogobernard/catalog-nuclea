import { Link } from 'react-router-dom';
import { useState } from 'react';
import { ActionButton } from '../../components/ActionButton';
import { ChoiceField } from '../../components/ChoiceField';
import type { CatalogComponent } from '../../types/CatalogComponent';

type AddComponentProps = {
  available: CatalogComponent[];
  onAdd: (name: string) => void;
};

export function AddComponent({ available, onAdd }: AddComponentProps) {
  const [selected, setSelected] = useState('');
  const choices = available.map((component) => ({ value: component.name, label: component.name }));
  const add = (): void => {
    onAdd(selected);
    setSelected('');
  };
  return (
    <div className="panel flex flex-wrap items-end gap-3">
      <div className="w-full max-w-sm">
        <ChoiceField label="Adicionar componente" value={selected} choices={choices} placeholder="Escolha um componente" onChange={setSelected} />
      </div>
      <ActionButton label="Adicionar" variant="primary" disabled={selected === ''} onClick={add} />
      <Link to="/components/new" className="inline-flex min-h-11 items-center px-2 font-bold text-brand underline">Novo componente</Link>
    </div>
  );
}
