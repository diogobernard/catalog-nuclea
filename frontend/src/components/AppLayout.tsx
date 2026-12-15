import { Menu, X } from 'lucide-react';
import { useState } from 'react';
import { Link, Outlet, useLocation } from 'react-router-dom';
import { Breadcrumbs } from './Breadcrumbs';
import { MainNavigation } from './MainNavigation';
import { RouteMap } from './RouteMap';

function Sidebar() {
  const [open, setOpen] = useState(false);
  const ToggleIcon = open ? X : Menu;
  return (
    <header className="flex flex-col bg-rail text-white lg:sticky lg:top-0 lg:h-dvh lg:overflow-y-auto">
      <div className="flex items-center justify-between gap-3 px-5 py-4 lg:mb-5 lg:px-7 lg:py-8">
        <Link to="/products" className="flex items-center gap-3 text-lg leading-tight font-extrabold tracking-tight">
          <img src="/catalog.svg" alt="" width="39" height="42" />
          <span>Catálogo <span className="text-base font-medium block text-rail-text sm:inline lg:block">de produtos e seus componentes</span></span>
        </Link>
        <button type="button" aria-expanded={open} aria-controls="menu" onClick={() => setOpen(!open)}
          className="flex items-center gap-2 rounded-lg bg-white/10 px-3 py-2 font-semibold lg:hidden">
          <ToggleIcon aria-hidden size={18} /> Menu
        </button>
      </div>
      <div id="menu" className={open ? 'block' : 'hidden lg:block'}><MainNavigation /></div>
      <RouteMap />
    </header>
  );
}

export function AppLayout() {
  const { pathname } = useLocation();
  return (
    <div className="lg:grid lg:grid-cols-[15.5rem_minmax(0,1fr)]">
      <a href="#conteudo" className="sr-only focus:not-sr-only focus:absolute focus:left-2 focus:top-2 focus:z-20 focus:rounded-md focus:bg-surface focus:px-3 focus:py-2">
        Ir para o conteúdo
      </a>
      <Sidebar key={pathname} />
      <main id="conteudo" className="mx-auto w-full min-w-0 max-w-[90rem] px-4 py-7 sm:px-8 sm:py-10 xl:px-12 xl:py-12">
        <Breadcrumbs />
        <Outlet />
      </main>
    </div>
  );
}
