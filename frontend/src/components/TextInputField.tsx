import { FormField } from './FormField';

type TextInputFieldProps = {
  label: string;
  value: string;
  onChange: (value: string) => void;
  required?: boolean;
  error?: string;
  hint?: string;
  disabled?: boolean;
};

export function TextInputField({ label, value, onChange, required, error, hint, disabled }: TextInputFieldProps) {
  return (
    <FormField label={label} required={required} error={error} hint={hint}>
      {(field) => (
        <input
          {...field}
          type="text"
          value={value}
          disabled={disabled}
          onChange={(event) => onChange(event.target.value)}
          className="field"
        />
      )}
    </FormField>
  );
}
