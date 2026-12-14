import { Link } from 'react-router-dom';
import type { ComponentUsages, UsageIntegration, UsageProduct } from '../types/ComponentUsages';

function ProductItem({ product }: { product: UsageProduct }) {
  return (
    <li>
      <Link to={`/products/${encodeURIComponent(product.name)}`} className="font-medium text-brand underline underline-offset-2">
        {product.label}
      </Link>{' '}
      <span className="font-mono text-ink-muted">{product.name}</span>
      {!product.active && <span className="text-warning"> (desativado)</span>}
    </li>
  );
}

function IntegrationItem({ integration }: { integration: UsageIntegration }) {
  return (
    <li>
      <span className="font-mono">{integration.origin_id}</span> → <span className="font-mono">{integration.destination_id}</span>{' '}
      <span className="text-ink-muted">no produto {integration.product}</span>
    </li>
  );
}

export function UsageList({ usages }: { usages: ComponentUsages }) {
  const products = usages.products ?? [];
  const integrations = usages.integrations ?? [];
  if (products.length === 0 && integrations.length === 0) {
    return <p className="text-ink-muted">Nenhum produto nem integração usa este componente.</p>;
  }
  return (
    <div className="flex flex-col gap-3">
      <section aria-label="Produtos que usam o componente">
        <h3 className="font-semibold">Produtos ({products.length})</h3>
        <ul className="list-disc pl-5">{products.map((product) => <ProductItem key={product.name} product={product} />)}</ul>
      </section>
      <section aria-label="Integrações que usam o componente">
        <h3 className="font-semibold">Integrações ({integrations.length})</h3>
        <ul className="list-disc pl-5">{integrations.map((item) => <IntegrationItem key={item.id} integration={item} />)}</ul>
      </section>
    </div>
  );
}
