type Variant = 'primary' | 'secondary' | 'danger';

type ActionButtonProps = {
  label: string;
  accessibleName?: string;
  onClick?: () => void;
  type?: 'button' | 'submit';
  variant?: Variant;
  disabled?: boolean;
};

const BASE = 'min-h-9 rounded-md px-3 font-medium transition-colors disabled:cursor-not-allowed disabled:opacity-50';
const VARIANTS: Record<Variant, string> = {
  primary: 'bg-brand text-white hover:bg-brand-strong',
  secondary: 'border border-line bg-surface text-ink hover:bg-chrome',
  danger: 'bg-danger text-white hover:opacity-90',
};

export function ActionButton({ label, accessibleName, onClick, type = 'button', variant = 'secondary', disabled = false }: ActionButtonProps) {
  return (
    <button type={type} aria-label={accessibleName} onClick={onClick} disabled={disabled} className={`${BASE} ${VARIANTS[variant]}`}>
      {label}
    </button>
  );
}
