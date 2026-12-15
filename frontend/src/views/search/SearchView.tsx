import { PageHeader } from '../../components/PageHeader';
import { LoadingMessage } from '../../components/LoadingMessage';
import { RetryAlert } from '../../components/RetryAlert';
import { useProducts } from '../../hooks/useProducts';
import { useSearch } from '../../hooks/useSearch';
import { SearchForm } from './SearchForm';
import { SearchResults } from './SearchResults';

export function SearchView() {
  const search = useSearch();
  const { products } = useProducts(true);
  return (
    <section aria-labelledby="search-title" className="flex flex-col gap-4">
      <PageHeader id="search-title" title="Busca" description="Encontre produtos e componentes por tecnologia e versão." />
      <SearchForm key={search.queryKey} initial={search.filters} products={products} onSearch={search.apply} />
      {search.error && <RetryAlert error={search.error} onRetry={search.reload} />}
      {!search.error && search.loading && <LoadingMessage text="Buscando…" />}
      {!search.error && !search.loading && <SearchResults items={search.items} />}
    </section>
  );
}
