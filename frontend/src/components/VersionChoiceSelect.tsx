import { type Choice, ChoiceField } from './ChoiceField';

type VersionChoiceSelectProps = {
  label: string;
  versions: string[];
  value: string;
  onChange: (version: string) => void;
  error?: string;
  disabled?: boolean;
};

const PLACEHOLDER = 'Escolha a versão';

export function VersionChoiceSelect({ label, versions, value, onChange, error, disabled }: VersionChoiceSelectProps) {
  const choices: Choice[] = versions.map((version) => ({ value: version, label: version }));
  return (
    <ChoiceField
      label={label}
      value={value}
      choices={choices}
      placeholder={PLACEHOLDER}
      onChange={onChange}
      error={error}
      disabled={disabled}
    />
  );
}
