import { type Column, DataTable } from '../../components/DataTable';
import type { Integration } from '../../types/Integration';
import { RowActions } from './RowActions';

type IntegrationsTableProps = {
  integrations: Integration[];
  readOnly: boolean;
  confirming?: string;
  onEdit: (integration: Integration) => void;
  onAskDelete: (id?: string) => void;
  onDelete: (id: string) => void;
};

const MODE_LABELS = { sync: 'Síncrono', async: 'Assíncrono' };
const EMPTY_MESSAGE = 'Este produto ainda não tem integrações.';

const DATA_COLUMNS: Column<Integration>[] = [
  { header: 'Origem', cell: (row) => <span className="font-mono">{row.origin_id}</span> },
  { header: 'Destino', cell: (row) => <span className="font-mono">{row.destination_id}</span> },
  { header: 'Modo', cell: (row) => MODE_LABELS[row.mode] },
  { header: 'Protocolo', cell: (row) => row.protocol },
  { header: 'Permissão', cell: (row) => row.permission ?? '—' },
  { header: 'Descrição', cell: (row) => row.description ?? '—' },
];

export function IntegrationsTable({ integrations, readOnly, confirming, ...actions }: IntegrationsTableProps) {
  const actionsColumn: Column<Integration> = {
    header: 'Ações',
    cell: (row) => <RowActions integration={row} confirming={confirming === row.id} {...actions} />,
  };
  const columns = readOnly ? DATA_COLUMNS : [...DATA_COLUMNS, actionsColumn];
  return <DataTable caption="Integrações do produto" columns={columns} rows={integrations} rowKey={(row) => row.id} emptyMessage={EMPTY_MESSAGE} />;
}
