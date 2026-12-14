import type { ProductGraph } from '../../types/ProductGraph';
import { buildDiagramModel, type ModelNode } from '../diagramModel';
import { toRelLabel } from '../relLabel';
import { isInsideBoundary } from '../shapes';
import { toTechnologyText } from '../technologies';
import { indent, quoted } from './text';

function elementLine({ node, alias, shape }: ModelNode): string {
  const name = quoted(node.name);
  const description = quoted(node.description);
  if (shape === 'Person' || shape === 'System_Ext') {
    return `${shape}(${alias}, ${name}, ${description})`;
  }
  return `${shape}(${alias}, ${name}, ${quoted(toTechnologyText(node))}, ${description})`;
}

function relLines(graph: ProductGraph, aliasByName: Map<string, string>): string[] {
  return (graph.edges ?? [])
    .filter((edge) => aliasByName.has(edge.origin_id) && aliasByName.has(edge.destination_id))
    .map((edge) => {
      const { label, technology } = toRelLabel(edge);
      const ends = `${aliasByName.get(edge.origin_id)}, ${aliasByName.get(edge.destination_id)}`;
      return `Rel(${ends}, ${quoted(label)}, ${quoted(technology)})`;
    });
}

export function c4Body(graph: ProductGraph): string[] {
  const { productAlias, nodes, aliasByName } = buildDiagramModel(graph);
  const outside = nodes.filter(({ shape }) => !isInsideBoundary(shape)).map(elementLine);
  const inside = nodes.filter(({ shape }) => isInsideBoundary(shape)).map(elementLine);
  const boundary = [`System_Boundary(${productAlias}, ${quoted(graph.product.label)}) {`, ...indent(inside, 1), '}'];
  return [...outside, ...boundary, ...relLines(graph, aliasByName)];
}
