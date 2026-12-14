import type { NodeProps } from '@xyflow/react';
import type { C4NodeData } from '../../c4/nodeData';
import { NodeFrame } from './NodeFrame';
import { NodeText } from './NodeText';

export function ContainerNode({ data }: NodeProps) {
  const nodeData = data as C4NodeData;
  return (
    <NodeFrame data={nodeData} className="justify-center rounded-lg border-2 border-ink bg-surface">
      <NodeText data={nodeData} />
    </NodeFrame>
  );
}
