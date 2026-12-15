import type { GraphEdge } from '../types/GraphEdge';

export type RelLabel = { label: string; technology: string };

const TECHNOLOGY_SEPARATOR = ' · ';

export function toRelLabel(edge: Pick<GraphEdge, 'description' | 'mode' | 'protocol'>): RelLabel {
  return {
    label: edge.description ?? '',
    technology: [edge.mode, edge.protocol].filter(Boolean).join(TECHNOLOGY_SEPARATOR),
  };
}

export function toRelText(edge: Pick<GraphEdge, 'description' | 'mode' | 'protocol'>): string {
  const { label, technology } = toRelLabel(edge);
  return label ? `${label} (${technology})` : technology;
}
