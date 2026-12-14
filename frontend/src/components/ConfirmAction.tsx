import { useState } from 'react';
import { Button } from './Button';

type ConfirmActionProps = {
  label: string;
  question: string;
  confirmLabel: string;
  busy: boolean;
  onConfirm: () => void;
};

export function ConfirmAction({ label, question, confirmLabel, busy, onConfirm }: ConfirmActionProps) {
  const [asking, setAsking] = useState(false);
  const confirm = (): void => {
    setAsking(false);
    onConfirm();
  };
  if (!asking) {
    return <Button label={label} variant="secondary" disabled={busy} onClick={() => setAsking(true)} />;
  }
  return (
    <div role="group" aria-label={label} className="flex flex-col gap-2 rounded-md border border-warning bg-warning-tint p-3">
      <p>{question}</p>
      <div className="flex gap-2">
        <Button label={confirmLabel} variant="danger" onClick={confirm} />
        <Button label="Cancelar" variant="secondary" autoFocus onClick={() => setAsking(false)} />
      </div>
    </div>
  );
}
