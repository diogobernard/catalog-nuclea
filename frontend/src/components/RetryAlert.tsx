import type { ApiError } from '../services/httpClient';
import { ActionButton } from './ActionButton';
import { ProblemAlert } from './ProblemAlert';

type RetryAlertProps = { error: ApiError; onRetry: () => void };

export function RetryAlert({ error, onRetry }: RetryAlertProps) {
  return (
    <div className="flex flex-col items-start gap-2">
      <ProblemAlert error={error} />
      <ActionButton label="Tentar novamente" onClick={onRetry} />
    </div>
  );
}
