import { useState } from 'react';
import { useParams } from 'react-router-dom';
import { AsyncContent } from '../../components/AsyncContent';
import { InactiveProductNotice } from '../../components/InactiveProductNotice';
import { PageHeader } from '../../components/PageHeader';
import { useProduct } from '../../hooks/useProduct';
import type { Product } from '../../types/Product';
import { ProductActivation } from './ProductActivation';
import { ProductEditor } from './ProductEditor';
import { ProductSections } from '../../components/ProductSections';

function ProductPage({ name }: { name: string }) {
  const { product, loading, error, reload } = useProduct(name);
  const [updated, setUpdated] = useState<Product>();
  const shown = updated ?? product;
  return (
    <section className="flex flex-col gap-4">
      <PageHeader title={name} description={shown?.label} mono />
      <AsyncContent loading={loading} loadingText="Carregando produto…" error={error} onRetry={reload}>
        {shown && !shown.active && <InactiveProductNotice productName={shown.name} />}
        <ProductSections name={name} label="Relacionados ao produto" />
        {shown && <ProductEditor product={shown} onSaved={setUpdated} />}
        {shown && <ProductActivation product={shown} onChanged={setUpdated} />}
      </AsyncContent>
    </section>
  );
}

export function ProductDetailView() {
  const { name = '' } = useParams();
  return <ProductPage key={name} name={name} />;
}
