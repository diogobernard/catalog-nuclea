type IconProps = { className: string };

export function AlertIcon({ className }: IconProps) {
  return (
    <svg aria-hidden="true" viewBox="0 0 20 20" fill="none" stroke="currentColor" strokeWidth="1.75" className={className}>
      <path d="M10 2.5 18 16.5H2L10 2.5Z" strokeLinejoin="round" />
      <path d="M10 8v4M10 14.25v.01" strokeLinecap="round" />
    </svg>
  );
}
