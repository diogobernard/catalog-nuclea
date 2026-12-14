import { INPUT_CLASS } from './buttonStyles';
import { FormField } from './FormField';

type TextFieldProps = {
  label: string;
  value: string;
  onChange: (value: string) => void;
  hint?: string;
  required?: boolean;
  readOnly?: boolean;
};

export function TextField({ label, value, onChange, hint, required, readOnly = false }: TextFieldProps) {
  return (
    <FormField label={label} hint={hint} required={required}>
      {(field) => (
        <input
          id={field.id}
          aria-describedby={field['aria-describedby']}
          type="text"
          value={value}
          readOnly={readOnly}
          onChange={(event) => onChange(event.target.value)}
          className={INPUT_CLASS}
        />
      )}
    </FormField>
  );
}
