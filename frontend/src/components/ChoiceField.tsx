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

export function ChoiceField({ label, value, choices, onChange, placeholder, required, error, hint, disabled }: ChoiceFieldProps) {
  return (
    <FormField label={label} required={required} error={error} hint={hint}>
      {(field) => (
        <select {...field} value={value} disabled={disabled} onChange={(event) => onChange(event.target.value)} className="field">
          {placeholder !== undefined && <option value="">{placeholder}</option>}
          {choices.map((choice) => (
            <option key={choice.value} value={choice.value}>{choice.label}</option>
          ))}
        </select>
      )}
    </FormField>
  );
}
