import { Outlet } from 'react-router-dom';
import { MainNavigation } from './MainNavigation';

export function AppLayout() {
  return (
    <>
      <a href="#conteudo" className="sr-only focus:not-sr-only focus:absolute focus:left-2 focus:top-2 focus:z-20 focus:rounded-md focus:bg-surface focus:px-3 focus:py-2">
        Ir para o conteúdo
      </a>
      <header className="border-b border-line bg-chrome">
        <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-x-6 gap-y-2 px-4 py-2">
          <p className="text-base font-semibold">Catálogo de aplicações</p>
          <MainNavigation />
        </div>
      </header>
      <main id="conteudo" className="mx-auto flex max-w-7xl flex-col gap-6 px-4 py-6">
        <Outlet />
      </main>
    </>
  );
}
