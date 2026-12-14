import { INPUT_CLASS } from './buttonStyles';
import { FormField } from './FormField';

export type SelectOption = { value: string; label: string };

type SelectFieldProps = {
  label: string;
  value: string;
  options: SelectOption[];
  onChange: (value: string) => void;
  required?: boolean;
};

export function SelectField({ label, value, options, onChange, required }: SelectFieldProps) {
  return (
    <FormField label={label} required={required}>
      {(field) => (
        <select id={field.id} value={value} onChange={(event) => onChange(event.target.value)} className={INPUT_CLASS}>
          {options.map((option) => (
            <option key={option.value} value={option.value}>{option.label}</option>
          ))}
        </select>
      )}
    </FormField>
  );
}
