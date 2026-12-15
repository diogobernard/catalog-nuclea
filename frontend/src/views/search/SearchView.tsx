import { ActionButton } from '../../components/ActionButton';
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
      {!search.error && !search.loading && (
        <>
          <SearchResults items={search.items} />
          {(search.page > 1 || search.hasNext) && (
            <nav aria-label="Páginas da busca" className="flex items-center justify-center gap-3">
              <ActionButton label="Anterior" disabled={search.page === 1} onClick={() => search.goTo(search.page - 1)} />
              <span aria-current="page">Página {search.page}</span>
              <ActionButton label="Próxima" disabled={!search.hasNext} onClick={() => search.goTo(search.page + 1)} />
            </nav>
          )}
        </>
      )}
    </section>
  );
}
