import { Background, Controls, ReactFlow, useNodesState } from '@xyflow/react';
import '@xyflow/react/dist/style.css';
import type { Ref } from 'react';
import type { FlowElements } from '../../c4/toFlowElements';
import { ARIA_LABELS, EDGE_TYPES, NODE_TYPES } from './flowTypes';

type DiagramCanvasProps = { elements: FlowElements; canvasRef: Ref<HTMLDivElement> };

export function DiagramCanvas({ elements, canvasRef }: DiagramCanvasProps) {
  const [nodes, , onNodesChange] = useNodesState(elements.nodes);
  return (
    <div ref={canvasRef} role="region" aria-label="Desenho C4 do produto" className="h-[70vh] min-h-96 overflow-hidden rounded-2xl border border-line bg-surface">
      <ReactFlow
        nodes={nodes}
        edges={elements.edges}
        onNodesChange={onNodesChange}
        nodeTypes={NODE_TYPES}
        edgeTypes={EDGE_TYPES}
        ariaLabelConfig={ARIA_LABELS}
        nodesFocusable={false}
        edgesFocusable={false}
        nodesConnectable={false}
        elementsSelectable={false}
        deleteKeyCode={null}
        minZoom={0.2}
        maxZoom={2}
        fitView
      >
        <Background gap={20} size={1} color="#c7d3e1" />
        <Controls showInteractive={false} />
      </ReactFlow>
    </div>
  );
}
