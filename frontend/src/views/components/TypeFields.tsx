import { DictionaryAutocomplete } from '../../components/DictionaryAutocomplete';
import { SelectField } from '../../components/SelectField';
import { StackItemEditor } from '../../components/StackItemEditor';
import { TextField } from '../../components/TextField';
import type { DraftFieldsProps } from './componentDraft';
import { kindOptions } from './componentOptions';

function ApplicationFields({ draft, onChange }: DraftFieldsProps) {
  return (
    <>
      <div className="grid gap-3 sm:grid-cols-2">
        <DictionaryAutocomplete label="Linguagem" categories={['language']} value={draft.languageName} onChange={(languageName) => onChange({ languageName })} />
        <TextField label="Versão da linguagem" value={draft.languageVersion} onChange={(languageVersion) => onChange({ languageVersion })} />
      </div>
      <StackItemEditor items={draft.stack} onChange={(stack) => onChange({ stack })} />
    </>
  );
}

function TechnologyFields({ draft, onChange }: DraftFieldsProps) {
  return (
    <div className="grid gap-3 sm:grid-cols-3">
      <DictionaryAutocomplete label="Tecnologia" categories={['technology']} value={draft.technology} onChange={(technology) => onChange({ technology })} />
      <SelectField label="Subtipo" value={draft.kind} options={kindOptions(draft.type)} onChange={(kind) => onChange({ kind })} />
      <TextField label="Versão" value={draft.version} onChange={(version) => onChange({ version })} />
    </div>
  );
}

function ExternalFields({ draft, onChange }: DraftFieldsProps) {
  return <SelectField label="Subtipo" value={draft.kind} options={kindOptions('external')} onChange={(kind) => onChange({ kind })} />;
}

export function TypeFields(props: DraftFieldsProps) {
  if (props.draft.type === 'application') {
    return <ApplicationFields draft={props.draft} onChange={props.onChange} />;
  }
  if (props.draft.type === 'external') {
    return <ExternalFields draft={props.draft} onChange={props.onChange} />;
  }
  return <TechnologyFields draft={props.draft} onChange={props.onChange} />;
}
