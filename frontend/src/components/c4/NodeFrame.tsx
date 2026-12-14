import { Handle, Position } from '@xyflow/react';
import type { ReactNode } from 'react';
import { Link } from 'react-router-dom';
import type { C4NodeData } from '../../c4/nodeData';

type NodeFrameProps = { data: C4NodeData; className: string; children?: ReactNode };

export function NodeFrame({ data, className, children }: NodeFrameProps) {
  return (
    <Link
      to={`/components/${encodeURIComponent(data.name)}`}
      aria-label={data.ariaLabel}
      draggable={false}
      className={`relative flex h-full w-full flex-col overflow-hidden text-ink no-underline ${className}`}
    >
      <Handle type="target" position={Position.Left} className="!h-2 !w-2 !border-ink !bg-surface" />
      {children}
      <Handle type="source" position={Position.Right} className="!h-2 !w-2 !border-ink !bg-surface" />
    </Link>
  );
}
