import { Link } from 'react-router-dom';
import { type Column, DataTable } from '../../components/DataTable';
import { ComponentTypeLabel } from '../../components/ComponentTypeLabel';
import { VersionSourceBadge } from '../../components/VersionSourceBadge';
import type { SearchResultItem } from '../../types/SearchResult';
import type { TechnologyVersion } from '../../types/TechnologyVersion';

const EMPTY_MESSAGE = 'Nenhum resultado para estes filtros. Remova um filtro ou confira a grafia da tecnologia.';

function Technology({ technology }: { technology: TechnologyVersion }) {
  return (
    <li className="flex flex-wrap items-center gap-2">
      <span className="font-mono">{technology.name}</span>
      <span className="font-mono">{technology.version ?? 'sem versão escolhida'}</span>
      <VersionSourceBadge source={technology.source} />
    </li>
  );
}

const COLUMNS: Column<SearchResultItem>[] = [
  { header: 'Produto', cell: (row) => (row.product ? <Link className="font-mono text-brand underline" to={`/products/${encodeURIComponent(row.product)}`}>{row.product}</Link> : '—') },
  {
    header: 'Componente',
    cell: (row) => <Link to={`/components/${encodeURIComponent(row.component)}`} className="font-mono font-medium text-brand underline underline-offset-2">{row.component}</Link>,
  },
  { header: 'Tipo', cell: (row) => <ComponentTypeLabel type={row.type} /> },
  { header: 'Tecnologias e versões', cell: (row) => <ul className="flex flex-col gap-1">{(row.technologies ?? []).map((technology) => <Technology key={technology.name} technology={technology} />)}</ul> },
];

export function SearchResults({ items }: { items: SearchResultItem[] }) {
  return (
    <>
      <p role="status">{items.length === 1 ? '1 resultado' : `${items.length} resultados`}</p>
      <DataTable caption="Resultado da busca" columns={COLUMNS} rows={items} rowKey={(row) => `${row.product ?? ''}/${row.component}`} emptyMessage={EMPTY_MESSAGE} />
    </>
  );
}
