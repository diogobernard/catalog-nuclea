import { type FormEvent, useState } from 'react';
import { InactiveProductNotice } from '../../components/InactiveProductNotice';
import { ProblemAlert } from '../../components/ProblemAlert';
import type { SystemState } from '../../hooks/useSystem';
import type { Product } from '../../types/Product';
import { AddComponent } from './AddComponent';
import { SaveBar } from './SaveBar';
import { SystemTable } from './SystemTable';
import { addComponent, hasChanges } from './systemDraft';
import { PendingNotice } from './PendingNotice';
import { problemsFromError, problemsFromPending, unresolved } from './systemProblems';

type SystemEditorProps = { product: Product; state: SystemState };

export function SystemEditor({ product, state }: SystemEditorProps) {
  const { system, catalog, saving, revision } = state;
  const [draft, setDraft] = useState(() => system?.components ?? []);
  const readOnly = !product.active;
  const problems = [...problemsFromPending(system?.pending_choices ?? []), ...problemsFromError(saving.error)];
  const dirty = hasChanges(system, draft);
  const available = catalog.filter((component) => !draft.some((item) => item.component === component.name));
  const status = saving.submitting ? 'Salvando…' : revision > 0 && !dirty ? 'Sistema salvo.' : '';
  const submit = (event: FormEvent): void => {
    event.preventDefault();
    void saving.submit(draft);
  };
  return (
    <>
      {readOnly && <InactiveProductNotice productName={product.name} />}
      {!readOnly && <PendingNotice count={unresolved(problems, draft).length} />}
      {!readOnly && <AddComponent available={available} onAdd={(name) => setDraft(addComponent(draft, name))} />}
      <form onSubmit={submit} aria-label="Composição do sistema" className="flex flex-col gap-3">
        <SystemTable draft={draft} catalog={catalog} problems={problems} readOnly={readOnly} onChange={setDraft} />
        <ProblemAlert error={saving.error} />
        {!readOnly && <SaveBar label={system ? 'Salvar sistema' : 'Criar sistema'} disabled={!dirty || saving.submitting} status={status} />}
      </form>
    </>
  );
}
