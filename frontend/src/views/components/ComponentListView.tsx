import { useState } from 'react';
import { Link } from 'react-router-dom';
import { AsyncContent } from '../../components/AsyncContent';
import { type Column, DataTable } from '../../components/DataTable';
import { LinkButton } from '../../components/LinkButton';
import { PageHeader } from '../../components/PageHeader';
import { SelectField } from '../../components/SelectField';
import { useComponents } from '../../hooks/useComponents';
import type { CatalogComponent } from '../../types/CatalogComponent';
import type { ComponentType } from '../../types/ComponentType';
import { ComponentTypeLabel } from '../../components/ComponentTypeLabel';
import { TYPE_OPTIONS } from './componentOptions';

const ALL_TYPES = { value: '', label: 'Todos os tipos' };

const COLUMNS: Column<CatalogComponent>[] = [
  {
    header: 'Nome',
    cell: (component) => (
      <Link to={`/components/${encodeURIComponent(component.name)}`} className="font-mono font-medium text-brand underline underline-offset-2">
        {component.name}
      </Link>
    ),
  },
  { header: 'Tipo', cell: (component) => <ComponentTypeLabel type={component.type} /> },
  {
    header: 'Linguagem ou tecnologia',
    cell: ({ info }) => [info.language?.name ?? info.technology, info.language?.version ?? info.version].filter(Boolean).join(' ') || '—',
  },
  { header: 'Descrição', cell: (component) => component.description ?? '—' },
];

export function ComponentListView() {
  const [type, setType] = useState<ComponentType>();
  const { components, loading, error, reload } = useComponents(type);
  return (
    <section className="flex flex-col gap-4">
      <PageHeader title="Componentes" description="Gerencie aplicações, bancos de dados, mensageria e elementos externos.">
        <LinkButton to="/components/new" label="Novo componente" />
      </PageHeader>
      <div className="max-w-xs">
        <SelectField label="Filtrar por tipo" value={type ?? ''} options={[ALL_TYPES, ...TYPE_OPTIONS]} onChange={(value) => setType(value === '' ? undefined : (value as ComponentType))} />
      </div>
      <AsyncContent loading={loading} loadingText="Carregando componentes…" error={error} onRetry={reload}>
        <DataTable
          caption="Componentes"
          columns={COLUMNS}
          rows={components}
          rowKey={(component) => component.name}
          emptyMessage="Nenhum componente encontrado. Use “Novo componente” para cadastrar o primeiro."
        />
      </AsyncContent>
    </section>
  );
}
