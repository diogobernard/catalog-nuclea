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
          className="w-full rounded-md border border-line bg-surface px-3 py-2 disabled:bg-chrome aria-[invalid=true]:border-danger"
        />
      )}
    </FormField>
  );
}
