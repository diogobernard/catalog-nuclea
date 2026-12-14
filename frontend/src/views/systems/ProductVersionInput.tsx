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
      className="w-28 rounded-md border border-line bg-surface px-2 py-2 font-mono disabled:bg-chrome"
    />
  );
}
