import { Link } from 'react-router-dom';
import { toRelLabel } from '../../c4/relLabel';
import { SHAPE_DESCRIPTIONS, toC4Shape } from '../../c4/shapes';
import { toTechnologyText } from '../../c4/technologies';
import { type Column, DataTable } from '../../components/DataTable';
import type { GraphEdge } from '../../types/GraphEdge';
import type { GraphNode } from '../../types/GraphNode';
import type { ProductGraph } from '../../types/ProductGraph';

const NODE_COLUMNS: Column<GraphNode>[] = [
  {
    header: 'Componente',
    cell: (node) => <Link to={`/components/${encodeURIComponent(node.name)}`} className="font-mono font-medium text-brand underline underline-offset-2">{node.name}</Link>,
  },
  { header: 'Forma C4', cell: (node) => SHAPE_DESCRIPTIONS[toC4Shape(node)] },
  { header: 'Tecnologias', cell: (node) => <span className="font-mono">{toTechnologyText(node) || '—'}</span> },
  { header: 'Descrição', cell: (node) => node.description ?? '—' },
];

const EDGE_COLUMNS: Column<GraphEdge>[] = [
  { header: 'Origem', cell: (edge) => <span className="font-mono">{edge.origin_id}</span> },
  { header: 'Destino', cell: (edge) => <span className="font-mono">{edge.destination_id}</span> },
  { header: 'Descrição', cell: (edge) => toRelLabel(edge).label || '—' },
  { header: 'Modo', cell: (edge) => edge.mode },
  { header: 'Protocolo', cell: (edge) => <span className="font-mono">{edge.protocol ?? '—'}</span> },
];

export function TextAlternative({ graph }: { graph: ProductGraph }) {
  return (
    <section aria-labelledby="text-alternative-title" className="flex flex-col gap-3">
      <h2 id="text-alternative-title" className="text-lg font-semibold">Alternativa textual</h2>
      <DataTable caption="Componentes do desenho" columns={NODE_COLUMNS} rows={graph.nodes ?? []} rowKey={(node) => node.name} emptyMessage="Nenhum componente no sistema deste produto." />
      <DataTable caption="Integrações do desenho" columns={EDGE_COLUMNS} rows={graph.edges ?? []} rowKey={(edge) => edge.id} emptyMessage="Nenhuma integração cadastrada neste produto." />
    </section>
  );
}
