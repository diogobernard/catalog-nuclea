import { BookOpen, Boxes, ChevronRight, Package, Search, type LucideIcon } from 'lucide-react';
import { Link, matchPath, useLocation } from 'react-router-dom';
import { ARCHITECTURE } from './architecture';

type Destination = { title: string; path: string; icon: LucideIcon; id?: string };
const GROUPS = [
  { title: 'Catálogo', items: [
    { path: '/products', title: 'Produtos', icon: Package },
    { path: '/components', title: 'Componentes', icon: Boxes },
    { path: '/dictionary', title: 'Dicionário', icon: BookOpen },
  ] },
  { title: 'Arquitetura', items: ARCHITECTURE },
  { title: 'Consulta', items: [{ path: '/search', title: 'Busca', icon: Search }] },
];

function isCurrent(pathname: string, item: Destination): boolean {
  const match = matchPath('/products/:name/:area', pathname);
  if (match) return item.id === match.params.area;
  return !!matchPath({ path: item.path, end: false }, pathname);
}

function NavigationItem({ item }: { item: Destination }) {
  const { pathname } = useLocation();
  const current = isCurrent(pathname, item);
  return (
    <li>
      <Link to={item.path} aria-current={current ? 'page' : undefined}
        className="flex min-h-11 items-center gap-3 rounded-lg px-3 font-semibold text-rail-text transition-colors hover:bg-white/10 hover:text-white aria-[current=page]:hover:bg-mint aria-[current=page]:hover:text-rail aria-[current=page]:bg-mint aria-[current=page]:text-rail">
        <item.icon aria-hidden size={19} strokeWidth={1.8} />
        {item.title}
        {current && <ChevronRight size={16} aria-hidden className="ml-auto" />}
      </Link>
    </li>
  );
}

export function MainNavigation() {
  return (
    <nav aria-label="Principal" className="grid gap-5 px-4 pb-5 sm:grid-cols-3 lg:grid-cols-1 lg:gap-8">
      {GROUPS.map(({ title, items }) => (
        <div key={title}>
          <p className="mb-2 px-3 text-xs font-bold tracking-widest text-rail-muted uppercase">{title}</p>
          <ul className="space-y-1">
            {items.map((item) => <NavigationItem key={item.path} item={item} />)}
          </ul>
        </div>
      ))}
    </nav>
  );
}
