import type { NodeProps } from '@xyflow/react';
import type { C4NodeData } from '../../c4/nodeData';
import { NodeFrame } from './NodeFrame';
import { NodeText } from './NodeText';

function PersonGlyph() {
  return (
    <svg aria-hidden="true" viewBox="0 0 32 28" fill="none" stroke="currentColor" strokeWidth="2" className="mx-auto mb-1 h-7 w-8">
      <circle cx="16" cy="7" r="5" fill="#ffffff" />
      <path d="M4 27 C4 15 28 15 28 27 Z" fill="#ffffff" strokeLinejoin="round" />
    </svg>
  );
}

export function PersonNode({ data }: NodeProps) {
  const nodeData = data as C4NodeData;
  return (
    <NodeFrame data={nodeData} className="items-center justify-center rounded-3xl border-2 border-ink bg-brand-tint">
      <PersonGlyph />
      <NodeText data={nodeData} centered />
    </NodeFrame>
  );
}
