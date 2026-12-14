import { ActionButton } from '../../components/ActionButton';

type SaveBarProps = {
  label: string;
  disabled: boolean;
  status: string;
};

export function SaveBar({ label, disabled, status }: SaveBarProps) {
  return (
    <div className="flex items-center gap-3">
      <ActionButton type="submit" variant="primary" label={label} disabled={disabled} />
      <p role="status" className="text-ink-muted">{status}</p>
    </div>
  );
}
