import { type ButtonVariant, buttonClass } from './buttonStyles';

type ButtonProps = {
  label: string;
  variant?: ButtonVariant;
  type?: 'button' | 'submit';
  disabled?: boolean;
  autoFocus?: boolean;
  onClick?: () => void;
};

export function Button({ label, variant = 'primary', type = 'button', disabled = false, autoFocus = false, onClick }: ButtonProps) {
  return (
    <button type={type} disabled={disabled} autoFocus={autoFocus} onClick={onClick} className={buttonClass(variant)}>
      {label}
    </button>
  );
}
