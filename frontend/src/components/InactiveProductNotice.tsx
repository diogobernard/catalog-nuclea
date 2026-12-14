import { AlertIcon } from './icons';

type InactiveProductNoticeProps = { productName: string };

export function InactiveProductNotice({ productName }: InactiveProductNoticeProps) {
  return (
    <div role="status" className="flex gap-3 rounded-md border border-warning bg-warning-tint p-3 text-sm">
      <AlertIcon className="mt-0.5 h-4 w-4 shrink-0 text-warning" />
      <p>
        <strong className="font-semibold text-warning">Produto desativado.</strong>{' '}
        O produto <span className="font-mono">{productName}</span> continua com o desenho C4, mas o sistema e as
        integrações ficam somente leitura. Reative o produto para alterá-los.
      </p>
    </div>
  );
}
