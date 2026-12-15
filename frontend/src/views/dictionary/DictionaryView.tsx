import { useState } from 'react';
import { AsyncContent } from '../../components/AsyncContent';
import { type Column, DataTable } from '../../components/DataTable';
import { PageHeader } from '../../components/PageHeader';
import { SelectField } from '../../components/SelectField';
import { StatusBadge } from '../../components/StatusBadge';
import { useTerms } from '../../hooks/useTerms';
import type { DictionaryCategory } from '../../types/DictionaryCategory';
import type { DictionaryTerm } from '../../types/DictionaryTerm';
import { CATEGORY_OPTIONS } from './categoryLabels';
import { NewTermForm } from './NewTermForm';

const COLUMNS: Column<DictionaryTerm>[] = [
  { header: 'Termo', cell: (term) => term.label },
  { header: 'Chave', cell: (term) => <span className="font-mono">{term.key}</span> },
  { header: 'Sinônimos', cell: (term) => (term.synonyms ?? []).join(', ') },
  { header: 'Situação', cell: (term) => <StatusBadge active={term.active} inactiveLabel="Inativo" /> },
];

export function DictionaryView() {
  const [category, setCategory] = useState<DictionaryCategory>('technology');
  const { terms, loading, error, reload } = useTerms(category);
  return (
    <section className="flex flex-col gap-4">
      <PageHeader title="Dicionário" description="Consulte os termos de cada categoria e cadastre novos valores." />
      <div className="max-w-xs">
        <SelectField label="Categoria" value={category} options={CATEGORY_OPTIONS} onChange={(value) => setCategory(value as DictionaryCategory)} />
      </div>
      <AsyncContent loading={loading} loadingText="Carregando termos…" error={error} onRetry={reload}>
        <DataTable caption="Termos da categoria" columns={COLUMNS} rows={terms} rowKey={(term) => term.id} emptyMessage="Nenhum termo nesta categoria. Crie o primeiro abaixo." />
      </AsyncContent>
      <NewTermForm key={category} category={category} onCreated={reload} />
    </section>
  );
}
