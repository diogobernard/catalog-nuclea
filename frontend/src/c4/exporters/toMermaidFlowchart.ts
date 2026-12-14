import type { ProductGraph } from '../../types/ProductGraph';
import { buildDiagramModel, type ModelNode } from '../diagramModel';
import { toRelText } from '../relLabel';
import type { C4Shape } from '../shapes';
import { indent, quoted } from './text';

const WRAPPERS: Record<C4Shape, (label: string) => string> = {
  Container: (label) => `[${label}]`,
  ContainerDb: (label) => `[(${label})]`,
  ContainerQueue: (label) => `>${label}]`,
  Person: (label) => `([${label}])`,
  System_Ext: (label) => `[[${label}]]`,
};

function nodeLine({ node, alias, shape }: ModelNode): string {
  return `${alias}${WRAPPERS[shape](quoted(node.name))}`;
}

function edgeLines(graph: ProductGraph, aliasByName: Map<string, string>): string[] {
  return (graph.edges ?? [])
    .filter((edge) => aliasByName.has(edge.origin_id) && aliasByName.has(edge.destination_id))
    .map((edge) => {
      const arrow = edge.mode === 'async' ? '-.->' : '-->';
      const label = quoted(toRelText(edge));
      return `${aliasByName.get(edge.origin_id)} ${arrow}|${label}| ${aliasByName.get(edge.destination_id)}`;
    });
}

export function toMermaidFlowchart(graph: ProductGraph): string {
  const { nodes, aliasByName } = buildDiagramModel(graph);
  const lines = ['flowchart LR', ...indent([...nodes.map(nodeLine), ...edgeLines(graph, aliasByName)], 1)];
  return `${lines.join('\n')}\n`;
}
