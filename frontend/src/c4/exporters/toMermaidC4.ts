import type { ProductGraph } from '../../types/ProductGraph';
import { c4Body } from './c4Body';
import { indent } from './text';

export function toMermaidC4(graph: ProductGraph): string {
  const title = `title ${graph.product.label} (${graph.product.name})`;
  return ['C4Container', ...indent([title, ...c4Body(graph)], 1)].join('\n') + '\n';
}
