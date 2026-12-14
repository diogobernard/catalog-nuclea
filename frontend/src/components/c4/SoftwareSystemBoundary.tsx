import type { NodeProps } from '@xyflow/react';
import type { BoundaryData } from '../../c4/nodeData';

export function SoftwareSystemBoundary({ data }: NodeProps) {
  const { label, name } = data as BoundaryData;
  return (
    <div aria-hidden="true" className="h-full w-full rounded-xl border-2 border-dashed border-ink-muted">
      <p className="px-4 pt-3 text-sm font-semibold">
        {label} <span className="font-mono font-normal text-ink-muted">({name})</span>
      </p>
      <p className="px-4 text-xs text-ink-muted">Sistema de software</p>
    </div>
  );
}
