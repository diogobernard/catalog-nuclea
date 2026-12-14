import { type FormEvent, useState } from 'react';
import { Button } from '../../components/Button';
import { ProblemAlert } from '../../components/ProblemAlert';
import { TextField } from '../../components/TextField';
import { useSubmit } from '../../hooks/useSubmit';
import { createTerm } from '../../services/dictionary';
import type { DictionaryCategory } from '../../types/DictionaryCategory';
import type { DictionaryTerm } from '../../types/DictionaryTerm';

type NewTermFormProps = { category: DictionaryCategory; onCreated: () => void };

export function NewTermForm({ category, onCreated }: NewTermFormProps) {
  const [label, setLabel] = useState('');
  const [created, setCreated] = useState<DictionaryTerm>();
  const { submit, submitting, error } = useSubmit(createTerm);
  const create = async (event: FormEvent): Promise<void> => {
    event.preventDefault();
    const term = await submit({ category, label });
    setCreated(term);
    if (term) {
      setLabel('');
      onCreated();
    }
  };
  return (
    <form onSubmit={create} className="flex flex-col gap-3 rounded-md border border-line bg-surface p-4">
      <h2 className="text-lg font-semibold">Novo termo</h2>
      <TextField label="Nome do termo" required hint="Variações de um termo existente são gravadas como esse termo." value={label} onChange={setLabel} />
      <ProblemAlert error={error} />
      {created && <p role="status" className="text-brand">{`Termo gravado como ${created.label} (${created.key}).`}</p>}
      <div><Button type="submit" label="Criar termo" disabled={submitting || label.trim() === ''} /></div>
    </form>
  );
}
