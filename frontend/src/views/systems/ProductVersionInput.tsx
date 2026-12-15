type ProductVersionInputProps = {
  component: string;
  value: string;
  disabled: boolean;
  onChange: (version: string) => void;
};

export function ProductVersionInput({ component, value, disabled, onChange }: ProductVersionInputProps) {
  return (
    <input
      type="text"
      aria-label={`Versão de ${component} no produto`}
      value={value}
      disabled={disabled}
      onChange={(event) => onChange(event.target.value)}
      className="field w-28 font-mono"
    />
  );
}
