import { useState } from 'react';
import type { ApiError } from '../services/httpClient';
import { asApiError } from './asApiError';

export type Submission<Input, Result> = {
  submit: (input: Input) => Promise<Result | undefined>;
  submitting: boolean;
  error?: ApiError;
  clearError: () => void;
};

export function useSubmit<Input, Result>(action: (input: Input) => Promise<Result>): Submission<Input, Result> {
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<ApiError>();

  const submit = async (input: Input): Promise<Result | undefined> => {
    setSubmitting(true);
    setError(undefined);
    try {
      return await action(input);
    } catch (failure: unknown) {
      setError(asApiError(failure));
      return undefined;
    } finally {
      setSubmitting(false);
    }
  };

  return { submit, submitting, error, clearError: () => setError(undefined) };
}
