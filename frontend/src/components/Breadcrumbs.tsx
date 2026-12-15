import { ChevronRight } from 'lucide-react';
import { Link, useLocation, useMatch } from 'react-router-dom';
import { ARCHITECTURE } from './architecture';

export function Breadcrumbs() {
  const { state } = useLocation();
  const query: unknown = state?.searchQuery;
  const fromSearch = typeof query === 'string';
  const product = useMatch('/products/:name/:area?');
  const component = useMatch('/components/:name');
  const name = product?.params.name ?? component?.params.name;
  if (!name) return null;

  const area = ARCHITECTURE.find(({ id }) => id === product?.params.area);
  const path = area?.path ?? (product ? '/products' : '/components');
  const list = area?.id === 'diagram' ? 'desenhos C4' : area?.title.toLowerCase();
  const title = list ?? (product ? 'produtos' : 'componentes');
  const item = name === 'new' ? (product ? 'Novo produto' : 'Novo componente') : name;
  return (
    <nav aria-label="Caminho de navegação" className="mb-4 flex flex-wrap items-center gap-2 text-sm text-ink-muted">
      <Link className="font-medium text-brand underline underline-offset-4" to={fromSearch ? { pathname: '/search', search: query } : path}>
        {fromSearch ? 'Resultados da busca' : `Lista de ${title}`}
      </Link>
      <ChevronRight aria-hidden size={16} />
      <span aria-current="page" className="break-all">{area ? `${area.label} de ${name}` : item}</span>
    </nav>
  );
}
