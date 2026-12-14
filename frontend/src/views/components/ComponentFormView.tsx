import { useNavigate } from 'react-router-dom';
import { PageHeader } from '../../components/PageHeader';
import { useSubmit } from '../../hooks/useSubmit';
import { createComponent } from '../../services/components';
import type { CatalogComponent } from '../../types/CatalogComponent';
import { ComponentForm } from './ComponentForm';

export function ComponentFormView() {
  const navigate = useNavigate();
  const { submit, submitting, error } = useSubmit(createComponent);
  const create = async (input: CatalogComponent): Promise<void> => {
    const created = await submit(input);
    if (created) {
      navigate(`/components/${encodeURIComponent(created.name)}`);
    }
  };
  return (
    <section className="flex flex-col gap-4">
      <PageHeader title="Novo componente" />
      <ComponentForm submitLabel="Criar componente" submitting={submitting} error={error} onSubmit={create} />
    </section>
  );
}
