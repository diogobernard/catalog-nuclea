import type { NodeProps } from '@xyflow/react';
import type { C4NodeData } from '../../c4/nodeData';
import { NodeFrame } from './NodeFrame';
import { NodeText } from './NodeText';

export function ContainerDbNode({ data }: NodeProps) {
  const nodeData = data as C4NodeData;
  return (
    <NodeFrame data={nodeData} className="justify-center pt-3">
      <svg aria-hidden="true" viewBox="0 0 100 100" preserveAspectRatio="none" className="absolute inset-0 h-full w-full text-ink">
        <path
          d="M2 12 C2 -4 98 -4 98 12 V88 C98 104 2 104 2 88 Z M2 12 C2 28 98 28 98 12"
          fill="#ffffff"
          stroke="currentColor"
          strokeWidth="2"
          vectorEffect="non-scaling-stroke"
        />
      </svg>
      <NodeText data={nodeData} centered />
    </NodeFrame>
  );
}
