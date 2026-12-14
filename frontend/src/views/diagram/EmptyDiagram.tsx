import type { Product } from '../../types/Product';

type EmptyDiagramProps = { product: Product };

export function EmptyDiagram({ product }: EmptyDiagramProps) {
  return (
    <div className="flex min-h-64 flex-col gap-1 rounded-xl border-2 border-dashed border-ink-muted bg-surface p-4">
      <p className="text-sm font-semibold">
        {product.label} <span className="font-mono font-normal text-ink-muted">({product.name})</span>
      </p>
      <p className="text-xs text-ink-muted">Sistema de software</p>
      <p className="mt-6 text-center text-ink-muted">Este produto ainda não tem componentes</p>
    </div>
  );
}
