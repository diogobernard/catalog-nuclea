import { AlertIcon } from '../../components/icons';

type PendingNoticeProps = { count: number };

export function PendingNotice({ count }: PendingNoticeProps) {
  if (count === 0) {
    return null;
  }
  return (
    <div role="status" className="flex gap-3 rounded-md border border-warning bg-warning-tint p-3">
      <AlertIcon className="mt-0.5 h-4 w-4 shrink-0 text-warning" />
      <p>
        <strong className="font-semibold text-warning">{count === 1 ? '1 escolha de versão pendente.' : `${count} escolhas de versão pendentes.`}</strong>{' '}
        Escolha a versão de cada campo destacado para salvar o sistema.
      </p>
    </div>
  );
}
