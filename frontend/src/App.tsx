import { lazy, Suspense } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { ARCHITECTURE } from './components/architecture';
import { AppLayout } from './components/AppLayout';
import { IntegrationsView } from './views/integrations/IntegrationsView';
import { SearchView } from './views/search/SearchView';
import { SystemView } from './views/systems/SystemView';
import { ComponentDetailView } from './views/components/ComponentDetailView';
import { ComponentFormView } from './views/components/ComponentFormView';
import { ComponentListView } from './views/components/ComponentListView';
import { DictionaryView } from './views/dictionary/DictionaryView';
import { NotFoundView } from './views/NotFoundView';
import { ProductDetailView } from './views/products/ProductDetailView';
import { ProductFormView } from './views/products/ProductFormView';
import { ProductListView } from './views/products/ProductListView';

const DiagramView = lazy(() => import('./views/diagram/DiagramView').then((module) => ({ default: module.DiagramView })));

function LazyDiagram() {
  return (
    <Suspense fallback={<p role="status" className="text-ink-muted">Carregando o desenho…</p>}>
      <DiagramView />
    </Suspense>
  );
}

export function App() {
  return (
    <Routes>
      <Route element={<AppLayout />}>
        <Route path="/" element={<Navigate to="/products" replace />} />
        {ARCHITECTURE.map((area) => (
          <Route key={area.id} path={area.path} element={<ProductListView key={area.id} area={area} />} />
        ))}
        <Route path="/products" element={<ProductListView />} />
        <Route path="/products/new" element={<ProductFormView />} />
        <Route path="/products/:name" element={<ProductDetailView />} />
        <Route path="/components" element={<ComponentListView />} />
        <Route path="/components/new" element={<ComponentFormView />} />
        <Route path="/components/:name" element={<ComponentDetailView />} />
        <Route path="/dictionary" element={<DictionaryView />} />
        <Route path="/products/:name/system" element={<SystemView />} />
        <Route path="/products/:name/integrations" element={<IntegrationsView />} />
        <Route path="/search" element={<SearchView />} />
        <Route path="/products/:name/diagram" element={<LazyDiagram />} />
        <Route path="*" element={<NotFoundView />} />
      </Route>
    </Routes>
  );
}
