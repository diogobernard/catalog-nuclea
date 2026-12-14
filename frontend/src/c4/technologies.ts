import type { GraphNode } from '../types/GraphNode';

export function toTechnologyText(node: GraphNode): string {
  return (node.technologies ?? [])
    .map((technology) => (technology.version ? `${technology.name} ${technology.version}` : technology.name))
    .join(', ');
}
