import { useState } from 'react';
import { useSubmit } from '../../hooks/useSubmit';
import { updateComponent } from '../../services/components';
import { toMergePatch } from '../../services/requestBody';
import type { CatalogComponent } from '../../types/CatalogComponent';
import { ComponentForm } from './ComponentForm';

type ComponentEditorProps = { component: CatalogComponent; onSaved: (component: CatalogComponent) => void };

export function ComponentEditor({ component, onSaved }: ComponentEditorProps) {
  const [saved, setSaved] = useState(false);
  const { submit, submitting, error } = useSubmit((edited: CatalogComponent) =>
    updateComponent(component.name, toMergePatch(component, edited)),
  );
  const save = async (edited: CatalogComponent): Promise<void> => {
    const updated = await submit(edited);
    setSaved(updated !== undefined);
    if (updated) {
      onSaved(updated);
    }
  };
  return (
    <div className="flex flex-col gap-2">
      <ComponentForm original={component} submitLabel="Salvar alterações" submitting={submitting} error={error} onSubmit={save} />
      {saved && <p role="status" className="text-brand">Alterações salvas.</p>}
    </div>
  );
}
