import type { ReactNode } from 'react';
import type { ApiError } from '../services/httpClient';
import { Button } from './Button';
import { LoadingMessage } from './LoadingMessage';
import { ProblemAlert } from './ProblemAlert';

type AsyncContentProps = {
  loading: boolean;
  loadingText: string;
  error?: ApiError;
  onRetry: () => void;
  children: ReactNode;
};

export function AsyncContent({ loading, loadingText, error, onRetry, children }: AsyncContentProps) {
  if (loading) {
    return <LoadingMessage text={loadingText} />;
  }
  if (error) {
    return (
      <div className="flex flex-col items-start gap-2">
        <ProblemAlert error={error} />
        <Button label="Tentar novamente" variant="secondary" onClick={onRetry} />
      </div>
    );
  }
  return <>{children}</>;
}
