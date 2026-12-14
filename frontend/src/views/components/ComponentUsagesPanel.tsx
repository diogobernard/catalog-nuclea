import { useNavigate } from 'react-router-dom';
import { AsyncContent } from '../../components/AsyncContent';
import { ConfirmAction } from '../../components/ConfirmAction';
import { ProblemAlert } from '../../components/ProblemAlert';
import { UsageList } from '../../components/UsageList';
import { useComponentDeletion } from '../../hooks/useComponentDeletion';
import { useComponentUsages } from '../../hooks/useComponentUsages';

export function ComponentUsagesPanel({ name }: { name: string }) {
  const navigate = useNavigate();
  const { usages, loading, error, reload } = useComponentUsages(name);
  const deletion = useComponentDeletion(name);
  const remove = async (): Promise<void> => {
    if (await deletion.remove()) {
      navigate('/components');
    }
  };
  const shown = deletion.refusedUsages ?? usages;
  return (
    <section aria-labelledby="usages-title" className="flex flex-col gap-3 rounded-md border border-line bg-surface p-4">
      <h2 id="usages-title" className="text-lg font-semibold">Usos do componente</h2>
      <ProblemAlert error={deletion.error} />
      <AsyncContent loading={loading} loadingText="Carregando usos…" error={error} onRetry={reload}>
        {shown && <UsageList usages={shown} />}
      </AsyncContent>
      <div>
        <ConfirmAction
          label="Excluir componente"
          question={`Excluir o componente ${name}? Esta ação não pode ser desfeita.`}
          confirmLabel="Confirmar exclusão"
          busy={deletion.removing}
          onConfirm={remove}
        />
      </div>
    </section>
  );
}
