import type { ApiError } from '../services/httpClient';
import { AlertIcon } from './icons';
import { fieldMessages, titleFor } from './problemMessages';

type ProblemAlertProps = { error?: ApiError };

export function ProblemAlert({ error }: ProblemAlertProps) {
  if (!error) {
    return null;
  }
  return (
    <div role="alert" className="flex gap-3 rounded-md border border-danger bg-danger-tint p-3 text-sm">
      <AlertIcon className="mt-0.5 h-4 w-4 shrink-0 text-danger" />
      <div className="flex flex-col gap-1">
        <p className="font-semibold text-danger">{titleFor(error)}</p>
        <p>{error.detail}</p>
        <ul className="list-disc pl-4">
          {fieldMessages(error).map(({ field, message }) => (
            <li key={`${field}:${message}`}>{`${field}: ${message}`}</li>
          ))}
        </ul>
      </div>
    </div>
  );
}
