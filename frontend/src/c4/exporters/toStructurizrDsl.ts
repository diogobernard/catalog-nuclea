import type { ProductGraph } from '../../types/ProductGraph';
import { buildDiagramModel, type ModelNode } from '../diagramModel';
import { toRelLabel } from '../relLabel';
import { isInsideBoundary } from '../shapes';
import { toTechnologyText } from '../technologies';
import { indent, quoted } from './text';

const TAGS = { ContainerDb: 'Database', ContainerQueue: 'Queue', System_Ext: 'External' } as const;

function withTag(line: string, tag?: string): string[] {
  return tag ? [`${line} {`, ...indent([`tags ${quoted(tag)}`], 1), '}'] : [line];
}

function elementLines({ node, alias, shape }: ModelNode): string[] {
  const head = `${alias} =`;
  const name = quoted(node.name);
  const description = quoted(node.description);
  if (shape === 'Person') {
    return [`${head} person ${name} ${description}`];
  }
  if (shape === 'System_Ext') {
    return withTag(`${head} softwareSystem ${name} ${description}`, TAGS.System_Ext);
  }
  const line = `${head} container ${name} ${description} ${quoted(toTechnologyText(node))}`;
  return withTag(line, shape === 'Container' ? undefined : TAGS[shape]);
}

function relLines(graph: ProductGraph, aliasByName: Map<string, string>): string[] {
  return (graph.edges ?? [])
    .filter((edge) => aliasByName.has(edge.origin_id) && aliasByName.has(edge.destination_id))
    .map((edge) => {
      const { label, technology } = toRelLabel(edge);
      const ends = `${aliasByName.get(edge.origin_id)} -> ${aliasByName.get(edge.destination_id)}`;
      return `${ends} ${quoted(label)} ${quoted(technology)}`;
    });
}

export function toStructurizrDsl(graph: ProductGraph): string {
  const { productAlias, nodes, aliasByName } = buildDiagramModel(graph);
  const outside = nodes.filter(({ shape }) => !isInsideBoundary(shape)).flatMap(elementLines);
  const inside = nodes.filter(({ shape }) => isInsideBoundary(shape)).flatMap(elementLines);
  const system = [`${productAlias} = softwareSystem ${quoted(graph.product.label)} {`, ...indent(inside, 1), '}'];
  const model = ['model {', ...indent([...outside, ...system, ...relLines(graph, aliasByName)], 1), '}'];
  const views = ['views {', ...indent([`container ${productAlias} {`, '  include *', '  autolayout lr', '}'], 1), '}'];
  return `${['workspace {', ...indent([...model, ...views], 1), '}'].join('\n')}\n`;
}
