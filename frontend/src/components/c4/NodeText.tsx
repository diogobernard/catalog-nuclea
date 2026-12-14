import type { C4NodeData } from '../../c4/nodeData';

type NodeTextProps = { data: C4NodeData; centered?: boolean };

export function NodeText({ data, centered = false }: NodeTextProps) {
  const detail = [data.shapeLabel, data.technology].filter(Boolean).join(' · ');
  return (
    <span className={`relative z-10 flex flex-col gap-0.5 px-4 ${centered ? 'items-center text-center' : ''}`}>
      <span className="break-words font-mono text-sm font-semibold leading-tight">{data.name}</span>
      <span className="text-xs text-ink-muted">{detail}</span>
      {data.description && <span className="line-clamp-2 text-xs leading-snug">{data.description}</span>}
    </span>
  );
}
