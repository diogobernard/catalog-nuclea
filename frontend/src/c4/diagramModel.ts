import type { GraphNode } from '../types/GraphNode';
import type { ProductGraph } from '../types/ProductGraph';
import { toAliases } from './identifiers';
import { type C4Shape, toC4Shape } from './shapes';

export type ModelNode = { node: GraphNode; alias: string; shape: C4Shape };

export type DiagramModel = {
  productAlias: string;
  nodes: ModelNode[];
  aliasByName: Map<string, string>;
};

export function buildDiagramModel(graph: ProductGraph): DiagramModel {
  const graphNodes = graph.nodes ?? [];
  const [productAlias, ...aliases] = toAliases([graph.product.name, ...graphNodes.map((node) => node.name)]);
  const nodes = graphNodes.map((node, index) => ({ node, alias: aliases[index], shape: toC4Shape(node) }));
  const aliasByName = new Map(nodes.map(({ node, alias }) => [node.name, alias]));
  return { productAlias, nodes, aliasByName };
}
