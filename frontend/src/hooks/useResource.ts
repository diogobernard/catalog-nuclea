import { useEffect, useRef, useState } from 'react';
import type { ApiError } from '../services/httpClient';
import { asApiError } from './asApiError';

type Settled<T> = { requestKey: string; data?: T; error?: ApiError };

export type Resource<T> = {
  data?: T;
  loading: boolean;
  error?: ApiError;
  reload: () => void;
};

export function useResource<T>(load: () => Promise<T>, key: string): Resource<T> {
  const [attempt, setAttempt] = useState(0);
  const [settled, setSettled] = useState<Settled<T>>();
  const loader = useRef(load);
  const requestKey = `${key}#${attempt}`;

  useEffect(() => {
    loader.current = load;
  });

  useEffect(() => {
    let current = true;
    loader.current().then(
      (data) => current && setSettled({ requestKey, data }),
      (error: unknown) => current && setSettled({ requestKey, error: asApiError(error) }),
    );
    return () => {
      current = false;
    };
  }, [requestKey]);

  const ready = settled?.requestKey === requestKey ? settled : undefined;
  return { data: ready?.data, loading: !ready, error: ready?.error, reload: () => setAttempt(attempt + 1) };
}
