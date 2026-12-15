import { type ButtonVariant, buttonClass } from './buttonStyles';

type ActionButtonProps = {
  label: string;
  accessibleName?: string;
  onClick?: () => void;
  type?: 'button' | 'submit';
  variant?: ButtonVariant;
  disabled?: boolean;
};

export function ActionButton({ label, accessibleName, onClick, type = 'button', variant = 'secondary', disabled = false }: ActionButtonProps) {
  return (
    <button type={type} aria-label={accessibleName} onClick={onClick} disabled={disabled} className={buttonClass(variant)}>
      {label}
    </button>
  );
}
