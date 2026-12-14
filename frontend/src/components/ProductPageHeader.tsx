import { NavLink } from 'react-router-dom';

type ProductPageHeaderProps = { id: string; title: string; productName: string; productLabel?: string };

const SECTIONS = [
  { path: '', label: 'Produto' },
  { path: '/system', label: 'Sistema' },
  { path: '/integrations', label: 'Integrações' },
  { path: '/diagram', label: 'Desenho C4' },
];

export function ProductPageHeader({ id, title, productName, productLabel }: ProductPageHeaderProps) {
  const base = `/products/${encodeURIComponent(productName)}`;
  return (
    <header className="flex flex-col gap-2">
      <h1 id={id} className="text-xl font-semibold">{title}</h1>
      <p className="text-ink-muted">
        <span className="font-mono">{productName}</span>
        {productLabel && ` · ${productLabel}`}
      </p>
      <nav aria-label="Seções do produto" className="flex flex-wrap gap-x-4 gap-y-1">
        {SECTIONS.map(({ path, label }) => (
          <NavLink key={label} to={`${base}${path}`} end className="font-medium text-brand underline-offset-2 hover:underline aria-[current=page]:text-ink aria-[current=page]:no-underline">
            {label}
          </NavLink>
        ))}
      </nav>
    </header>
  );
}
