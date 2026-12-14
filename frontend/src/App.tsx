import { Navigate, Route, Routes } from 'react-router-dom';
import { AppLayout } from './components/AppLayout';
import { IntegrationsView } from './views/integrations/IntegrationsView';
import { NotFoundView } from './views/NotFoundView';
import { SearchView } from './views/search/SearchView';
import { SystemView } from './views/systems/SystemView';

export function App() {
  return (
    <Routes>
      <Route element={<AppLayout />}>
        <Route path="/" element={<Navigate to="/products" replace />} />
        <Route path="/products/:name/system" element={<SystemView />} />
        <Route path="/products/:name/integrations" element={<IntegrationsView />} />
        <Route path="/search" element={<SearchView />} />
        <Route path="*" element={<NotFoundView />} />
      </Route>
    </Routes>
  );
}
