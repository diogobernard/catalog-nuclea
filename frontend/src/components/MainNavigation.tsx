import { NavLink } from 'react-router-dom';

const LINKS = [
  { to: '/products', label: 'Produtos' },
  { to: '/components', label: 'Componentes' },
  { to: '/dictionary', label: 'Dicionário' },
  { to: '/search', label: 'Busca' },
];

export function MainNavigation() {
  return (
    <nav aria-label="Principal">
      <ul className="flex flex-wrap gap-1">
        {LINKS.map(({ to, label }) => (
          <li key={to}>
            <NavLink
              to={to}
              className={({ isActive }) =>
                `block rounded-md px-3 py-1.5 font-medium transition-colors ${
                  isActive ? 'bg-brand text-white' : 'text-ink hover:bg-line'
                }`
              }
            >
              {label}
            </NavLink>
          </li>
        ))}
      </ul>
    </nav>
  );
}
