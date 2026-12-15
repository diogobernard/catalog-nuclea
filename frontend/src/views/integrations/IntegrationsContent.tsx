import { useState } from 'react';
import { InactiveProductNotice } from '../../components/InactiveProductNotice';
import { ProblemAlert } from '../../components/ProblemAlert';
import type { IntegrationsState } from '../../hooks/useIntegrations';
import type { Integration } from '../../types/Integration';
import type { Product } from '../../types/Product';
import { IntegrationFormSlot } from './IntegrationFormSlot';
import { IntegrationsTable } from './IntegrationsTable';

type IntegrationsContentProps = { product: Product; state: IntegrationsState };

export function IntegrationsContent({ product, state }: IntegrationsContentProps) {
  const [editing, setEditing] = useState<Integration>();
  const [confirming, setConfirming] = useState<string>();
  const [formKey, setFormKey] = useState(0);
  const readOnly = !product.active;
  const remove = async (id: string): Promise<void> => {
    if (await state.removing.submit(id)) {
      setConfirming(undefined);
    }
  };
  const finishForm = (): void => {
    setEditing(undefined);
    setFormKey(formKey + 1);
  };
  return (
    <>
      {readOnly && <InactiveProductNotice productName={product.name} />}
      <IntegrationsTable components={state.systemComponents} integrations={state.integrations} readOnly={readOnly} confirming={confirming} onEdit={setEditing} onAskDelete={setConfirming} onDelete={(id) => void remove(id)} />
      <ProblemAlert error={state.removing.error} />
      {!readOnly && (
        <IntegrationFormSlot key={`${formKey}:${editing?.id ?? 'new'}`} product={product.name} components={state.systemComponents} editing={editing} saving={state.saving} onDone={finishForm} />
      )}
    </>
  );
}
