import { useState } from 'react';
import { useParams } from 'react-router-dom';
import { AsyncContent } from '../../components/AsyncContent';
import { PageHeader } from '../../components/PageHeader';
import { useComponent } from '../../hooks/useComponent';
import type { CatalogComponent } from '../../types/CatalogComponent';
import { ComponentEditor } from './ComponentEditor';
import { ComponentUsagesPanel } from './ComponentUsagesPanel';

function ComponentPage({ name }: { name: string }) {
  const { component, loading, error, reload } = useComponent(name);
  const [updated, setUpdated] = useState<CatalogComponent>();
  const shown = updated ?? component;
  return (
    <section className="flex flex-col gap-4">
      <PageHeader title={name} mono />
      <AsyncContent loading={loading} loadingText="Carregando componente…" error={error} onRetry={reload}>
        {shown && <ComponentEditor component={shown} onSaved={setUpdated} />}
        <ComponentUsagesPanel name={name} />
      </AsyncContent>
    </section>
  );
}

export function ComponentDetailView() {
  const { name = '' } = useParams();
  return <ComponentPage key={name} name={name} />;
}
