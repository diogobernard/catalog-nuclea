import type { ProductGraph } from '../../types/ProductGraph';

const JSON_INDENT = 2;

export function toGraphJson(graph: ProductGraph): string {
  return `${JSON.stringify(graph, null, JSON_INDENT)}\n`;
}
