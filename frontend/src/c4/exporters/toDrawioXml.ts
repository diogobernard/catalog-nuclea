import type { ProductGraph } from '../../types/ProductGraph';
import { NODE_HEIGHT, NODE_WIDTH } from '../dimensions';
import { buildDiagramModel, type ModelNode } from '../diagramModel';
import type { PositionedGraph } from '../layoutTypes';
import { toRelText } from '../relLabel';
import type { C4Shape } from '../shapes';

const BASE = 'whiteSpace=wrap;html=1;fontSize=12;strokeColor=#1c2a30;';
const STYLES: Record<C4Shape, string> = {
  Container: `${BASE}rounded=1;fillColor=#ffffff;`,
  ContainerDb: `${BASE}shape=cylinder3;fillColor=#ffffff;`,
  ContainerQueue: `${BASE}shape=cylinder3;direction=south;fillColor=#ffffff;`,
  Person: `${BASE}shape=actor;fillColor=#ffe68a;`,
  System_Ext: `${BASE}fillColor=#ffe68a;`,
};
const BOUNDARY_STYLE = `${BASE}rounded=1;dashed=1;fillColor=none;verticalAlign=top;align=left;spacingLeft=8;fontStyle=1;`;
const EDGE_STYLE = 'edgeStyle=orthogonalEdgeStyle;html=1;endArrow=block;fontSize=11;';
const XML_ESCAPES: Record<string, string> = { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' };

function escapeXml(text: string): string {
  return text.replace(/[&<>"]/g, (character) => XML_ESCAPES[character]);
}

function cell(attributes: string, geometry: string): string {
  return `<mxCell ${attributes}><mxGeometry ${geometry} as="geometry"/></mxCell>`;
}

function nodeCell({ node, shape }: ModelNode, layout: PositionedGraph): string {
  const { x, y } = layout.positions[node.name] ?? { x: 0, y: 0 };
  const attributes = `id="${escapeXml(node.name)}" value="${escapeXml(node.name)}" style="${STYLES[shape]}" vertex="1" parent="1"`;
  return cell(attributes, `x="${x}" y="${y}" width="${NODE_WIDTH}" height="${NODE_HEIGHT}"`);
}

function edgeCells(graph: ProductGraph, names: Set<string>): string[] {
  return (graph.edges ?? [])
    .filter((edge) => names.has(edge.origin_id) && names.has(edge.destination_id))
    .map((edge) => {
      const ends = `source="${escapeXml(edge.origin_id)}" target="${escapeXml(edge.destination_id)}"`;
      const attributes = `id="${escapeXml(edge.id)}" value="${escapeXml(toRelText(edge))}" style="${EDGE_STYLE}${edge.mode === 'async' ? 'dashed=1;dashPattern=1 4;' : ''}" edge="1" parent="1" ${ends}`;
      return `<mxCell ${attributes}><mxGeometry relative="1" as="geometry"/></mxCell>`;
    });
}

export function toDrawioXml(graph: ProductGraph, layout: PositionedGraph): string {
  const { nodes } = buildDiagramModel(graph);
  const { x, y, width, height } = layout.productBounds ?? layout.bounds;
  const boundary = cell(
    `id="boundary" value="${escapeXml(graph.product.label)}" style="${BOUNDARY_STYLE}" vertex="1" parent="1"`,
    `x="${x}" y="${y}" width="${width}" height="${height}"`,
  );
  const cells = [boundary, ...nodes.map((node) => nodeCell(node, layout)), ...edgeCells(graph, new Set(nodes.map((n) => n.node.name)))];
  const root = ['<mxCell id="0"/>', '<mxCell id="1" parent="0"/>', ...cells].map((line) => `        ${line}`).join('\n');
  const model = `<mxGraphModel><root>\n${root}\n      </root></mxGraphModel>`;
  return `<mxfile><diagram name="${escapeXml(graph.product.name)}">${model}</diagram></mxfile>\n`;
}
