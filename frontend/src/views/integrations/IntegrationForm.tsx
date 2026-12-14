import { useState } from 'react';
import { ActionButton } from '../../components/ActionButton';
import { ProblemAlert } from '../../components/ProblemAlert';
import type { IntegrationChange } from '../../hooks/useIntegrations';
import type { Submission } from '../../hooks/useSubmit';
import type { CatalogComponent } from '../../types/CatalogComponent';
import type { Integration } from '../../types/Integration';
import { IntegrationFields } from './IntegrationFields';
import { EMPTY_FORM, type IntegrationForm as FormValues, formFromIntegration, toInput } from './integrationValues';

type IntegrationFormProps = {
  product: string;
  components: CatalogComponent[];
  editing?: Integration;
  saving: Submission<IntegrationChange, Integration>;
  onDone: () => void;
};

export function IntegrationForm({ product, components, editing, saving, onDone }: IntegrationFormProps) {
  const [form, setForm] = useState<FormValues>(() => (editing ? formFromIntegration(editing) : EMPTY_FORM));
  const title = editing ? `Editar integração ${editing.origin_id} → ${editing.destination_id}` : 'Nova integração';
  const submit = async (event: React.FormEvent): Promise<void> => {
    event.preventDefault();
    if (await saving.submit({ editing, input: toInput(product, form) })) {
      onDone();
    }
  };
  return (
    <form onSubmit={(event) => void submit(event)} aria-label={title} className="flex flex-col gap-3 rounded-md border border-line bg-surface p-4">
      <h2 className="text-lg font-semibold">{title}</h2>
      <IntegrationFields form={form} components={components} onChange={(change) => setForm({ ...form, ...change })} />
      <ProblemAlert error={saving.error} />
      <div className="flex gap-2">
        <ActionButton type="submit" variant="primary" label={editing ? 'Salvar alterações' : 'Criar integração'} disabled={saving.submitting} />
        {editing && <ActionButton label="Cancelar edição" onClick={onDone} />}
      </div>
    </form>
  );
}
