import ELK, { type ElkNode } from 'elkjs/lib/elk.bundled.js';
import type { GraphEdge } from '../types/GraphEdge';
import type { GraphNode } from '../types/GraphNode';
import { boundaryAround, EMPTY_BOUNDS } from './bounds';
import { NODE_HEIGHT, NODE_WIDTH } from './dimensions';
import type { PositionedGraph } from './layoutTypes';

const LAYOUT_OPTIONS = {
  'elk.algorithm': 'layered',
  'elk.direction': 'RIGHT',
  'elk.edgeRouting': 'ORTHOGONAL',
  'elk.layered.spacing.nodeNodeBetweenLayers': '220',
  'elk.spacing.nodeNode': '56',
  'elk.spacing.edgeNode': '32',
};

const elk = new ELK();

function toElkGraph(nodes: GraphNode[], edges: GraphEdge[]): ElkNode {
  const names = new Set(nodes.map(({ name }) => name));
  return {
    id: 'root',
    layoutOptions: LAYOUT_OPTIONS,
    children: nodes.map(({ name }) => ({ id: name, width: NODE_WIDTH, height: NODE_HEIGHT })),
    edges: edges
      .filter((edge) => names.has(edge.origin_id) && names.has(edge.destination_id))
      .map((edge) => ({ id: edge.id, sources: [edge.origin_id], targets: [edge.destination_id] })),
  };
}

export async function layoutGraph(nodes: GraphNode[], edges: GraphEdge[]): Promise<PositionedGraph> {
  if (nodes.length === 0) {
    return { positions: {}, bounds: EMPTY_BOUNDS };
  }
  const laidOut = await elk.layout(toElkGraph(nodes, edges));
  const entries = (laidOut.children ?? []).map(({ id, x = 0, y = 0 }) => [id, { x, y }] as const);
  const positions = Object.fromEntries(entries);
  return { positions, bounds: boundaryAround(Object.values(positions)) };
}
