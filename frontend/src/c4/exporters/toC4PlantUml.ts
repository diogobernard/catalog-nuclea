import type { ProductGraph } from '../../types/ProductGraph';
import { c4Body } from './c4Body';

const HEADER = ['@startuml', '!include <C4/C4_Container>', 'LAYOUT_LEFT_RIGHT()'];
const FOOTER = ['@enduml'];

export function toC4PlantUml(graph: ProductGraph): string {
  const title = `title ${graph.product.label} (${graph.product.name})`;
  return [...HEADER, title, ...c4Body(graph), ...FOOTER, ''].join('\n');
}
