import { Link } from 'react-router-dom';
import type { ExportFormat } from '../../c4/exportFormats';
import type { Product } from '../../types/Product';
import { ExportMenu } from './ExportMenu';

type DiagramHeaderProps = { product: Product; canExport: boolean; onExport: (format: ExportFormat) => void };

export function DiagramHeader({ product, canExport, onExport }: DiagramHeaderProps) {
  return (
    <header className="flex flex-wrap items-start justify-between gap-3">
      <div className="flex flex-col gap-1">
        <h1 className="text-xl font-semibold">Desenho C4: {product.label}</h1>
        <p className="text-ink-muted">
          Produto <span className="font-mono">{product.name}</span>{' · '}
          <Link to={`/products/${encodeURIComponent(product.name)}`} className="font-medium text-brand underline underline-offset-2">
            Ver o produto
          </Link>
        </p>
      </div>
      <ExportMenu disabled={!canExport} onExport={onExport} />
    </header>
  );
}
