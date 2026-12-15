import { Package } from 'lucide-react';
import { NavLink } from 'react-router-dom';
import { ARCHITECTURE, productPath } from './architecture';

const TAB = 'inline-flex min-h-11 items-center gap-2 rounded-lg px-2 text-xs font-bold sm:px-3 sm:text-sm text-ink-muted transition-colors hover:bg-chrome aria-[current=page]:hover:bg-rail aria-[current=page]:bg-rail aria-[current=page]:text-white';

export function ProductSections({ name, label = 'Seções do produto' }: { name: string; label?: string }) {
  return (
    <nav aria-label={label} className="mb-2 grid grid-cols-2 sm:flex sm:flex-wrap gap-1 border-b border-line pb-4">
      <NavLink to={productPath(name)} end className={TAB}>
        <Package size={18} aria-hidden /> Produto
      </NavLink>
      {ARCHITECTURE.map((area) => (
        <NavLink key={area.id} to={productPath(name, area)} end className={TAB}>
          <area.icon size={18} aria-hidden /> {area.label}
        </NavLink>
      ))}
    </nav>
  );
}
