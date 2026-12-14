type LoadingMessageProps = { text: string };

export function LoadingMessage({ text }: LoadingMessageProps) {
  return (
    <p role="status" aria-live="polite" aria-busy="true" className="text-ink-muted">
      {text}
    </p>
  );
}
