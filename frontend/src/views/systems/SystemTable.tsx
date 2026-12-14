import { DataTable } from '../../components/DataTable';
import { type SystemColumnsSettings, systemColumns } from './systemColumns';

const EMPTY_MESSAGE = 'Nenhum componente no sistema. Adicione os componentes que fazem parte deste produto.';

export function SystemTable(settings: SystemColumnsSettings) {
  return (
    <DataTable
      caption="Componentes do sistema"
      columns={systemColumns(settings)}
      rows={settings.draft}
      rowKey={(item) => item.component}
      emptyMessage={EMPTY_MESSAGE}
    />
  );
}
