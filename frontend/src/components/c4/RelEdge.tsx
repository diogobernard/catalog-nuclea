import { BaseEdge, EdgeLabelRenderer, type EdgeProps, getSmoothStepPath } from '@xyflow/react';
import type { RelData } from '../../c4/nodeData';

const CORNER_RADIUS = 8;

export function RelEdge(props: EdgeProps) {
  const { label, technology } = props.data as RelData;
  const [path, labelX, labelY] = getSmoothStepPath({ ...props, borderRadius: CORNER_RADIUS });
  return (
    <>
      <BaseEdge id={props.id} path={path} markerEnd={props.markerEnd} style={{ stroke: '#1c2a30', strokeWidth: 1.5, ...props.style }} />
      <EdgeLabelRenderer>
        <div
          style={{ transform: `translate(-50%, -50%) translate(${labelX}px, ${labelY}px)` }}
          className="absolute max-w-48 rounded-sm border border-line bg-surface px-1.5 py-0.5 text-center text-xs text-ink"
        >
          {label && <p className="font-medium leading-tight">{label}</p>}
          <p className="font-mono leading-tight text-ink-muted">{technology}</p>
        </div>
      </EdgeLabelRenderer>
    </>
  );
}
