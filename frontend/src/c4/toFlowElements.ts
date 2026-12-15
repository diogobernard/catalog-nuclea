import { type Edge, MarkerType, type Node } from '@xyflow/react';
import type { GraphEdge } from '../types/GraphEdge';
import type { GraphNode } from '../types/GraphNode';
import type { ProductGraph } from '../types/ProductGraph';
import { NODE_HEIGHT, NODE_WIDTH } from './dimensions';
import type { PositionedGraph } from './layoutTypes';
import type { BoundaryData, C4NodeData, RelData } from './nodeData';
import { toRelLabel } from './relLabel';
import { SHAPE_DESCRIPTIONS, toC4Shape } from './shapes';
import { toTechnologyText } from './technologies';

export const BOUNDARY_NODE_ID = '__product-boundary__';
const ORIGIN = { x: 0, y: 0 };

export type FlowElements = { nodes: Node[]; edges: Edge[] };

function toNode(node: GraphNode, layout: PositionedGraph): Node<C4NodeData> {
  const shape = toC4Shape(node);
  const data: C4NodeData = {
    name: node.name,
    shape,
    shapeLabel: SHAPE_DESCRIPTIONS[shape],
    ariaLabel: `${node.name} (${shape})`,
    technology: toTechnologyText(node),
    description: node.description ?? '',
    version: node.version ?? '',
  };
  return { id: node.name, type: shape, position: layout.positions[node.name] ?? ORIGIN, width: NODE_WIDTH, height: NODE_HEIGHT, data };
}

function toEdge(edge: GraphEdge): Edge<RelData> {
  return {
    id: edge.id,
    source: edge.origin_id,
    target: edge.destination_id,
    type: 'rel',
    data: toRelLabel(edge),
    style: edge.mode === 'async' ? { strokeDasharray: '2 6', strokeLinecap: 'round' } : undefined,
    markerEnd: { type: MarkerType.ArrowClosed },
  };
}

function toBoundary(graph: ProductGraph, layout: PositionedGraph): Node<BoundaryData> {
  const { x, y, width, height } = layout.productBounds ?? layout.bounds;
  return {
    id: BOUNDARY_NODE_ID,
    type: 'boundary',
    position: { x, y },
    data: { label: graph.product.label, name: graph.product.name },
    style: { width, height },
    draggable: false,
    selectable: false,
    focusable: false,
    zIndex: -1,
  };
}

export function toFlowElements(graph: ProductGraph, layout: PositionedGraph): FlowElements {
  const components = (graph.nodes ?? []).map((node) => toNode(node, layout));
  const nodes = components.length === 0 ? [] : [toBoundary(graph, layout), ...components];
  return { nodes, edges: (graph.edges ?? []).map(toEdge) };
}
