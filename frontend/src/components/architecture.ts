import { Cable, Network, Workflow } from 'lucide-react';

export const ARCHITECTURE = [
  { id: 'system', label: 'Sistema', title: 'Sistemas', action: 'sistema', path: '/systems', icon: Network,
    description: 'Escolha um produto para montar o sistema e definir as versões dos componentes.' },
  { id: 'integrations', label: 'Integrações', title: 'Integrações', action: 'integrações', path: '/integrations', icon: Cable,
    description: 'Escolha um produto para cadastrar ou consultar as conexões entre seus componentes.' },
  { id: 'diagram', label: 'Desenho C4', title: 'Desenho C4', action: 'desenho C4', path: '/diagram', icon: Workflow,
    description: 'Escolha um produto para visualizar a arquitetura e exportar o desenho.' },
] as const;

export type ArchitectureArea = typeof ARCHITECTURE[number];

export function productPath(name: string, area?: ArchitectureArea): string {
  const base = `/products/${encodeURIComponent(name)}`;
  return area ? `${base}/${area.id}` : base;
}
