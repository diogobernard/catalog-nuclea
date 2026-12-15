import type { ExportFormat } from '../../c4/exportFormats';
import { ProductPageHeader } from '../../components/ProductPageHeader';
import type { Product } from '../../types/Product';
import { ExportMenu } from './ExportMenu';

type DiagramHeaderProps = { product: Product; canExport: boolean; onExport: (format: ExportFormat) => void };

export function DiagramHeader({ product, canExport, onExport }: DiagramHeaderProps) {
  return (
    <ProductPageHeader id="diagram-title" title="Desenho C4" productName={product.name} productLabel={product.label}>
      <ExportMenu disabled={!canExport} onExport={onExport} />
    </ProductPageHeader>
  );
}
