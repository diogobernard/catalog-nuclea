import { Link } from 'react-router-dom';
import { type ButtonVariant, buttonClass } from './buttonStyles';

type LinkButtonProps = { to: string; label: string; variant?: ButtonVariant };

export function LinkButton({ to, label, variant = 'primary' }: LinkButtonProps) {
  return (
    <Link to={to} className={buttonClass(variant)}>
      {label}
    </Link>
  );
}
