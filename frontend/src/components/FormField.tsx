import { type ReactNode, useId } from 'react';
import { AlertIcon } from './icons';

export type FieldProps = {
  id: string;
  'aria-describedby'?: string;
  'aria-invalid'?: boolean;
};

type FormFieldProps = {
  label: string;
  hint?: ReactNode;
  error?: string;
  required?: boolean;
  children: (field: FieldProps) => ReactNode;
};

export function FormField({ label, hint, error, required = false, children }: FormFieldProps) {
  const id = useId();
  const describedBy = [hint && `${id}-hint`, error && `${id}-error`].filter(Boolean).join(' ');
  const field = { id, 'aria-describedby': describedBy || undefined, 'aria-invalid': error ? true : undefined };
  return (
    <div className="flex flex-col gap-1">
      <label htmlFor={id} className="font-medium">
        {label}
        {required && <span className="font-normal text-ink-muted"> (obrigatório)</span>}
      </label>
      {children(field)}
      {hint && <p id={`${id}-hint`} className="text-xs text-ink-muted">{hint}</p>}
      {error && (
        <p id={`${id}-error`} className="flex items-center gap-1 text-xs font-medium text-danger">
          <AlertIcon className="h-3.5 w-3.5 shrink-0" />
          {error}
        </p>
      )}
    </div>
  );
}
