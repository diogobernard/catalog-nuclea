import { Navigate, Route, Routes } from 'react-router-dom';
import { AppLayout } from './components/AppLayout';
import { ComponentDetailView } from './views/components/ComponentDetailView';
import { ComponentFormView } from './views/components/ComponentFormView';
import { ComponentListView } from './views/components/ComponentListView';
import { DictionaryView } from './views/dictionary/DictionaryView';
import { NotFoundView } from './views/NotFoundView';
import { ProductDetailView } from './views/products/ProductDetailView';
import { ProductFormView } from './views/products/ProductFormView';
import { ProductListView } from './views/products/ProductListView';

export function App() {
  return (
    <Routes>
      <Route element={<AppLayout />}>
        <Route path="/" element={<Navigate to="/products" replace />} />
        <Route path="/products" element={<ProductListView />} />
        <Route path="/products/new" element={<ProductFormView />} />
        <Route path="/products/:name" element={<ProductDetailView />} />
        <Route path="/components" element={<ComponentListView />} />
        <Route path="/components/new" element={<ComponentFormView />} />
        <Route path="/components/:name" element={<ComponentDetailView />} />
        <Route path="/dictionary" element={<DictionaryView />} />
        <Route path="*" element={<NotFoundView />} />
      </Route>
    </Routes>
  );
}
