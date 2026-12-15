import type { ReactNode } from 'react';
import { FormField } from './FormField';

type TextFieldProps = {
  label: string;
  value: string;
  onChange: (value: string) => void;
  identifier?: boolean;
  hint?: ReactNode;
  required?: boolean;
  readOnly?: boolean;
};

export function TextField({ label, value, onChange, hint, identifier, required, readOnly = false }: TextFieldProps) {
  const normalize = () => {
    if (identifier && !readOnly) onChange(value.trim().replace(/\s+/g, '-'));
  };
  return (
    <FormField label={label} hint={hint} required={required}>
      {(field) => (
        <input
          id={field.id}
          aria-describedby={field['aria-describedby']}
          type="text"
          value={value}
          readOnly={readOnly}
          onBlur={normalize}
          onKeyDown={(event) => { if (event.key === 'Enter') normalize(); }}
          onChange={(event) => onChange(event.target.value)}
          className="field"
        />
      )}
    </FormField>
  );
}
