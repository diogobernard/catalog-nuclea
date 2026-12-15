import { ArrowRight } from 'lucide-react';
import { type FormEvent, useState } from 'react';
import { Button } from '../../components/Button';
import { ProblemAlert } from '../../components/ProblemAlert';
import { SelectField } from '../../components/SelectField';
import { TextField } from '../../components/TextField';
import type { ApiError } from '../../services/httpClient';
import { toMergePatch } from '../../services/requestBody';
import type { CatalogComponent } from '../../types/CatalogComponent';
import type { ComponentType } from '../../types/ComponentType';
import { type ComponentDraft, EMPTY_DRAFT, toComponent, toDraft } from './componentDraft';
import { TYPE_OPTIONS } from './componentOptions';
import { TypeFields } from './TypeFields';

type ComponentFormProps = {
  original?: CatalogComponent;
  submitLabel: string;
  submitting: boolean;
  error?: ApiError;
  onSubmit: (component: CatalogComponent) => void;
};

function NameHint() {
  return (
    <span className="mt-1 flex flex-col gap-1 text-xs">
      <span className="sr-only">Ao sair do campo, app process file vira app-process-file. </span>
      <span aria-hidden="true" className="flex flex-wrap items-center gap-1">
        <span className="whitespace-nowrap">app process file</span>
        <ArrowRight size={14} aria-hidden="true" />
        <code className="whitespace-nowrap font-semibold text-brand">app-process-file</code>
      </span>
      <span className="text-[0.75rem] leading-[1.125rem] text-[#496785]">
        Use letras minúsculas sem acento e números. Ponto, hífen e sublinhado só após o primeiro caractere.
      </span>
    </span>
  );
}

export function ComponentForm({ original, submitLabel, submitting, error, onSubmit }: ComponentFormProps) {
  const [draft, setDraft] = useState<ComponentDraft>(original ? toDraft(original) : EMPTY_DRAFT);
  const change = (changes: Partial<ComponentDraft>): void => setDraft({ ...draft, ...changes });
  const dirty = !original || Object.keys(toMergePatch(original, toComponent(draft))).length > 0;
  const submit = (event: FormEvent): void => {
    event.preventDefault();
    onSubmit(toComponent(draft));
  };
  return (
    <form onSubmit={submit} className="flex flex-col gap-4 panel">
      <div className="grid gap-3 sm:grid-cols-2">
        <TextField label="Nome" identifier required readOnly={original !== undefined} value={draft.name} onChange={(name) => change({ name })} hint={original ? 'O nome identifica o componente e não pode ser alterado.' : <NameHint />} />
        <SelectField label="Tipo" value={draft.type} options={TYPE_OPTIONS} onChange={(type) => change({ type: type as ComponentType, kind: '' })} />
      </div>
      <TextField label="Descrição" value={draft.description} onChange={(description) => change({ description })} />
      <TypeFields draft={draft} onChange={change} />
      <ProblemAlert error={error} />
      <div><Button type="submit" label={submitLabel} disabled={submitting || !dirty} /></div>
    </form>
  );
}
