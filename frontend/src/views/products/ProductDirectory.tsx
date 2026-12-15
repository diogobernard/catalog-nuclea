import { ArrowRight, PackageOpen } from 'lucide-react';
import { Link } from 'react-router-dom';
import { ARCHITECTURE, type ArchitectureArea, productPath } from '../../components/architecture';
import { Button } from '../../components/Button';
import { LinkButton } from '../../components/LinkButton';
import { StatusBadge } from '../../components/StatusBadge';
import type { Product } from '../../types/Product';

type DirectoryProps = { products: Product[]; area?: ArchitectureArea; filtering: boolean; onClear: () => void };
type ProductRowProps = { product: Product; area?: ArchitectureArea };

const ROW = 'grid grid-cols-[1fr_auto] items-center gap-x-4 gap-y-3 px-5 py-4 min-[1220px]:grid-cols-[1.1fr_1fr_7rem_23rem]';

function Actions({ product, area }: ProductRowProps) {
  const links = area ? [area] : ARCHITECTURE;
  const layout = area ? '' : 'max-sm:grid max-sm:grid-cols-3';
  const density = area ? '' : 'max-sm:flex-col max-sm:text-xs';
  return (
    <div className={`col-span-2 flex flex-wrap items-center gap-2 min-[1220px]:col-span-1 min-[1220px]:justify-end ${layout}`}>
      {links.map((item) => {
        const label = area ? `Abrir ${item.action}` : item.label;
        return (
          <Link key={item.id} to={productPath(product.name, item)} aria-label={`${label} de ${product.name}`}
            className={`inline-flex min-h-11 items-center justify-center gap-1.5 rounded-lg font-bold text-brand transition-colors hover:bg-brand-tint sm:px-2 ${density}`}>
            <item.icon aria-hidden size={17} />
            {label}
            {area && <ArrowRight aria-hidden size={16} />}
          </Link>
        );
      })}
    </div>
  );
}

function ProductRow({ product, area }: ProductRowProps) {
  return (
    <li className={`${ROW} border-t border-line transition-colors hover:bg-canvas`}>
      <Link to={productPath(product.name, area)} aria-label={`${product.label} ${product.name}`}
        className="group flex min-w-0 flex-col items-start gap-1 rounded-sm font-bold wrap-anywhere text-route hover:text-brand">
        <span className="text-base group-hover:underline">{product.label}</span>
        <span className="font-mono text-xs font-medium text-ink-muted">{product.name}</span>
      </Link>
      <div className="col-span-2 flex min-w-0 flex-wrap gap-1 text-sm wrap-anywhere min-[1220px]:col-span-1 min-[1220px]:flex-col">
        <span><span className="sr-only">Segmentação </span>{product.segmentation}</span>
        <span className="text-ink-muted min-[1220px]:hidden">/</span>
        <span className="text-ink-muted"><span className="sr-only">Subsegmentação </span>{product.sub_segmentation}</span>
      </div>
      <div className="col-start-2 row-start-1 min-[1220px]:col-auto min-[1220px]:row-auto">
        <StatusBadge active={product.active} />
      </div>
      <Actions product={product} area={area} />
    </li>
  );
}

function Empty({ filtering, area, onClear }: Omit<DirectoryProps, 'products'>) {
  return (
    <div className="flex flex-col items-center gap-3 border-t border-line p-8 text-center">
      <PackageOpen aria-hidden size={36} className="text-route" />
      <p className="font-bold">{filtering ? 'Nenhum produto corresponde ao filtro.' : 'Nenhum produto encontrado.'}</p>
      {filtering && <Button label="Limpar filtro" variant="secondary" onClick={onClear} />}
      {!filtering && <p className="text-ink-muted">Cadastre um produto ou inclua os desativados na lista.</p>}
      {!filtering && area && <LinkButton to="/products/new" label="Novo produto" />}
    </div>
  );
}

export function ProductDirectory({ products, area, filtering, onClear }: DirectoryProps) {
  if (!products.length) return <Empty area={area} filtering={filtering} onClear={onClear} />;
  return (
    <>
      <div aria-hidden className={`${ROW} max-[1220px]:hidden border-t border-line bg-chrome text-xs font-bold text-ink-muted`}>
        <span>Produto</span><span>Segmentação / Subsegmentação</span><span>Situação</span>
        <span className="pr-2 text-right">{area ? 'Acesso' : 'Arquitetura'}</span>
      </div>
      <ul aria-label="Produtos">
        {products.map((product) => <ProductRow key={product.name} product={product} area={area} />)}
      </ul>
      <p role="status" className="border-t border-line px-5 py-3 text-xs text-ink-muted">
        {products.length === 1 ? '1 produto' : `${products.length} produtos`}
      </p>
    </>
  );
}
