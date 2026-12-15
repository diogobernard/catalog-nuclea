import type { ReactNode } from 'react';

export type Column<Row> = { header: string; cell: (row: Row) => ReactNode };

type DataTableProps<Row> = {
  caption: string;
  columns: Column<Row>[];
  rows: Row[];
  rowKey: (row: Row) => string;
  emptyMessage: string;
};

function TableRow<Row>({ row, columns }: { row: Row; columns: Column<Row>[] }) {
  return (
    <tr className="border-t border-line transition-colors hover:bg-canvas focus-within:bg-canvas">
      {columns.map((column) => (
        <td key={column.header} className="px-5 py-4 align-middle">{column.cell(row)}</td>
      ))}
    </tr>
  );
}

export function DataTable<Row>({ caption, columns, rows, rowKey, emptyMessage }: DataTableProps<Row>) {
  return (
    <div role="region" aria-label={caption} tabIndex={0} className="overflow-x-auto rounded-2xl border border-line bg-surface">
      <table className="w-full border-collapse text-left">
        <caption className="sr-only">{caption}</caption>
        <thead className="bg-chrome">
          <tr>
            {columns.map((column) => (
              <th key={column.header} scope="col" className="px-5 py-3 text-xs font-bold text-ink-muted">{column.header}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((row) => <TableRow key={rowKey(row)} row={row} columns={columns} />)}
        </tbody>
      </table>
      {rows.length === 0 && <p className="px-5 py-9 text-center text-ink-muted">{emptyMessage}</p>}
    </div>
  );
}
