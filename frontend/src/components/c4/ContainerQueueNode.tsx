import type { NodeProps } from '@xyflow/react';
import type { C4NodeData } from '../../c4/nodeData';
import { NodeFrame } from './NodeFrame';
import { NodeText } from './NodeText';

export function ContainerQueueNode({ data }: NodeProps) {
  const nodeData = data as C4NodeData;
  return (
    <NodeFrame data={nodeData} className="justify-center pr-9">
      <svg aria-hidden="true" viewBox="0 0 100 100" preserveAspectRatio="none" className="absolute inset-0 h-full w-full text-ink">
        <path
          d="M12 2 H88 C104 2 104 98 88 98 H12 C-4 98 -4 2 12 2 Z M88 2 C72 2 72 98 88 98"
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
