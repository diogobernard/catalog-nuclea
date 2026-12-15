import { Link } from 'react-router-dom';
import type { Product } from '../../types/Product';

type EmptyDiagramProps = { product: Product };

export function EmptyDiagram({ product }: EmptyDiagramProps) {
  return (
    <div className="flex min-h-64 flex-col gap-1 rounded-xl border-2 border-dashed border-ink-muted bg-surface p-4">
      <p className="text-sm font-semibold">
        {product.label} <span className="font-mono font-normal text-ink-muted">({product.name})</span>
      </p>
      <p className="text-xs text-ink-muted">Sistema de software</p>
      <p className="mt-10 text-center text-ink-muted">Este produto ainda não tem componentes</p>
      {product.active && (
        <Link to={`/products/${encodeURIComponent(product.name)}/system`} className="mx-auto mt-2 font-bold text-brand underline">
          Montar sistema
        </Link>
      )}
    </div>
  );
}
