import { FormField } from './FormField';

export type Choice = { value: string; label: string };

type ChoiceFieldProps = {
  label: string;
  value: string;
  choices: Choice[];
  onChange: (value: string) => void;
  placeholder?: string;
  required?: boolean;
  error?: string;
  hint?: string;
  disabled?: boolean;
};

export const SELECT_CLASS =
  'w-full rounded-md border border-line bg-surface px-2 py-2 disabled:bg-chrome aria-[invalid=true]:border-danger aria-[invalid=true]:bg-danger-tint';

export function ChoiceField({ label, value, choices, onChange, placeholder, required, error, hint, disabled }: ChoiceFieldProps) {
  return (
    <FormField label={label} required={required} error={error} hint={hint}>
      {(field) => (
        <select {...field} value={value} disabled={disabled} onChange={(event) => onChange(event.target.value)} className={SELECT_CLASS}>
          {placeholder !== undefined && <option value="">{placeholder}</option>}
          {choices.map((choice) => (
            <option key={choice.value} value={choice.value}>{choice.label}</option>
          ))}
        </select>
      )}
    </FormField>
  );
}
