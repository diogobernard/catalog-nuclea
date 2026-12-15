type StatusBadgeProps = { active: boolean; inactiveLabel?: string };

export function StatusBadge({ active, inactiveLabel = 'Desativado' }: StatusBadgeProps) {
  const colors = active ? 'bg-brand-tint text-brand' : 'bg-warning-tint text-warning';
  return (
    <span className={`inline-flex w-fit items-center gap-1.5 rounded-full px-2.5 py-1 text-xs font-bold ${colors}`}>
      <span className="size-1.5 rounded-full bg-current" />
      {active ? 'Ativo' : inactiveLabel}
    </span>
  );
}
