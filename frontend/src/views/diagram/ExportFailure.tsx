import { AlertIcon } from '../../components/icons';

export function ExportFailure({ message }: { message?: string }) {
  if (!message) {
    return null;
  }
  return (
    <div role="alert" className="flex gap-3 rounded-md border border-danger bg-danger-tint p-3 text-sm">
      <AlertIcon className="mt-0.5 h-4 w-4 shrink-0 text-danger" />
      <p>{message} Tente novamente ou use outro formato.</p>
    </div>
  );
}
