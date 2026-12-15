import type { NodeProps } from '@xyflow/react';
import type { C4NodeData } from '../../c4/nodeData';
import { NodeFrame } from './NodeFrame';
import { NodeText } from './NodeText';

export function SystemExtNode({ data }: NodeProps) {
  const nodeData = data as C4NodeData;
  return (
    <NodeFrame data={nodeData} className="justify-center border-2 border-ink-muted bg-amber-200">
      <NodeText data={nodeData} />
    </NodeFrame>
  );
}
