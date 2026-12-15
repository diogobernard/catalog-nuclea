import { TYPE_LABELS } from '../../components/componentLabels';
import { type Column, DataTable } from '../../components/DataTable';
import type { CatalogComponent } from '../../types/CatalogComponent';
import type { Integration } from '../../types/Integration';
import { RowActions } from './RowActions';

type IntegrationsTableProps = {
  components: CatalogComponent[];
  integrations: Integration[];
  readOnly: boolean;
  confirming?: string;
  onEdit: (integration: Integration) => void;
  onAskDelete: (id?: string) => void;
  onDelete: (id: string) => void;
};

const MODE_LABELS = { sync: 'Síncrono', async: 'Assíncrono' };
const EMPTY_MESSAGE = 'Este produto ainda não tem integrações.';

function dataColumns(components: CatalogComponent[]): Column<Integration>[] {
  const labels = new Map(components.map(({ name, type }) => [name, TYPE_LABELS[type]]));
  const endpoint = (name: string) => (
    <><span className="font-mono">{name}</span><span className="block text-xs text-ink-muted">{labels.get(name)}</span></>
  );
  return [
    { header: 'Origem', cell: (row) => endpoint(row.origin_id) },
    { header: 'Destino', cell: (row) => endpoint(row.destination_id) },
    { header: 'Modo', cell: (row) => MODE_LABELS[row.mode] },
    { header: 'Protocolo', cell: (row) => row.protocol ?? '—' },
    { header: 'Permissão', cell: (row) => row.permission ?? '—' },
    { header: 'Descrição', cell: (row) => row.description ?? '—' },
  ];
}

export function IntegrationsTable({ components, integrations, readOnly, confirming, ...actions }: IntegrationsTableProps) {
  const actionsColumn: Column<Integration> = {
    header: 'Ações',
    cell: (row) => <RowActions integration={row} confirming={confirming === row.id} {...actions} />,
  };
  const data = dataColumns(components);
  const columns = readOnly ? data : [...data, actionsColumn];
  return <DataTable caption="Lista de integrações" columns={columns} rows={integrations} rowKey={(row) => row.id} emptyMessage={EMPTY_MESSAGE} />;
}
