import { lazy, Suspense } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { AppLayout } from './components/AppLayout';
import { NotFoundView } from './views/NotFoundView';

const DiagramView = lazy(() => import('./views/diagram/DiagramView').then((module) => ({ default: module.DiagramView })));

export function App() {
  return (
    <Routes>
      <Route element={<AppLayout />}>
        <Route path="/" element={<Navigate to="/products" replace />} />
        <Route
          path="/products/:name/diagram"
          element={
            <Suspense fallback={<p role="status" className="text-ink-muted">Carregando o desenho…</p>}>
              <DiagramView />
            </Suspense>
          }
        />
        <Route path="*" element={<NotFoundView />} />
      </Route>
    </Routes>
  );
}
