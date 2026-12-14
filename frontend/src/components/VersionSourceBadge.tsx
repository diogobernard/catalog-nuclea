import type { VersionSource } from '../types/TechnologyVersion';

type VersionSourceBadgeProps = { source: VersionSource };

const LABELS: Record<VersionSource, string> = {
  component: 'fixa no componente',
  product: 'escolhida no produto',
};
const STYLES: Record<VersionSource, string> = {
  component: 'border-line bg-chrome text-ink',
  product: 'border-brand bg-brand-tint text-brand-strong',
};

export function VersionSourceBadge({ source }: VersionSourceBadgeProps) {
  return (
    <span className={`inline-block whitespace-nowrap rounded-full border px-2 py-0.5 text-xs font-medium ${STYLES[source]}`}>
      {LABELS[source]}
    </span>
  );
}
