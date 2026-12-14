import { useState } from 'react';
import { Link } from 'react-router-dom';
import { AsyncContent } from '../../components/AsyncContent';
import { type Column, DataTable } from '../../components/DataTable';
import { LinkButton } from '../../components/LinkButton';
import { PageHeader } from '../../components/PageHeader';
import { useProducts } from '../../hooks/useProducts';
import type { Product } from '../../types/Product';

const COLUMNS: Column<Product>[] = [
  {
    header: 'Sigla',
    cell: (product) => (
      <Link to={`/products/${encodeURIComponent(product.name)}`} className="font-mono font-medium text-brand underline underline-offset-2">
        {product.name}
      </Link>
    ),
  },
  { header: 'Rótulo', cell: (product) => product.label },
  { header: 'Segmentação', cell: (product) => product.segmentation },
  { header: 'Subsegmentação', cell: (product) => product.sub_segmentation },
  { header: 'Situação', cell: (product) => (product.active ? 'Ativo' : 'Desativado') },
];

export function ProductListView() {
  const [includeInactive, setIncludeInactive] = useState(false);
  const { products, loading, error, reload } = useProducts(includeInactive);
  return (
    <section className="flex flex-col gap-4">
      <PageHeader title="Produtos">
        <LinkButton to="/products/new" label="Novo produto" />
      </PageHeader>
      <label className="flex w-fit items-center gap-2">
        <input type="checkbox" className="accent-brand" checked={includeInactive} onChange={(event) => setIncludeInactive(event.target.checked)} />
        Incluir desativados
      </label>
      <AsyncContent loading={loading} loadingText="Carregando produtos…" error={error} onRetry={reload}>
        <DataTable
          caption="Produtos"
          columns={COLUMNS}
          rows={products}
          rowKey={(product) => product.name}
          emptyMessage="Nenhum produto encontrado. Use “Novo produto” para cadastrar o primeiro."
        />
      </AsyncContent>
    </section>
  );
}
