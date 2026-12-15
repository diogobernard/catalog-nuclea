import { Search } from 'lucide-react';
import { useState } from 'react';
import { AsyncContent } from '../../components/AsyncContent';
import type { ArchitectureArea } from '../../components/architecture';
import { LinkButton } from '../../components/LinkButton';
import { PageHeader } from '../../components/PageHeader';
import { useProducts } from '../../hooks/useProducts';
import { ArchitectureGuide } from './ArchitectureGuide';
import { ProductDirectory } from './ProductDirectory';
import { filterProducts } from './productFilter';

const INTRODUCTION = 'Consulte os produtos e acesse a arquitetura de cada um.';

function ProductFilter({ query, onFilter }: { query: string; onFilter: (query: string) => void }) {
  return (
    <label className="relative w-full sm:max-w-sm">
      <Search size={18} aria-hidden className="absolute top-1/2 left-3 -translate-y-1/2 text-ink-muted" />
      <input type="search" className="field pl-10 placeholder:text-ink-muted" aria-label="Filtrar produtos"
        placeholder="Nome, sigla ou segmento" value={query} onChange={(event) => onFilter(event.target.value)} />
    </label>
  );
}

export function ProductListView({ area }: { area?: ArchitectureArea }) {
  const [includeInactive, setIncludeInactive] = useState(false);
  const [query, setQuery] = useState('');
  const { products, loading, error, reload } = useProducts(includeInactive);
  const filtered = filterProducts(products, query);
  return (
    <section className="flex flex-col gap-5">
      <PageHeader title={area?.title ?? 'Produtos'} description={area?.description ?? INTRODUCTION}>
        {!area && <LinkButton to="/products/new" label="Novo produto" />}
      </PageHeader>
      <div className="overflow-hidden rounded-2xl border border-line bg-surface">
        <div className="flex flex-wrap items-center justify-between gap-4 p-5">
          <ProductFilter query={query} onFilter={setQuery} />
          <label className="flex cursor-pointer items-center gap-2 text-sm">
            <input type="checkbox" className="size-4 accent-brand" checked={includeInactive} onChange={(event) => setIncludeInactive(event.target.checked)} />
            Incluir desativados
          </label>
        </div>
        <div className={error || loading ? 'p-5' : undefined}>
          <AsyncContent loading={loading} loadingText="Carregando produtos…" error={error} onRetry={reload}>
            <ProductDirectory products={filtered} area={area} filtering={!!query.trim()} onClear={() => setQuery('')} />
          </AsyncContent>
        </div>
      </div>
      {!area && <ArchitectureGuide />}
    </section>
  );
}
