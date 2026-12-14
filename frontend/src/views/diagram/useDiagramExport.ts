import { useState } from 'react';
import { type ExportContext, type ExportFormat } from '../../c4/exportFormats';

export type DiagramExport = { exporting: boolean; failure?: string; exportAs: (format: ExportFormat) => void };

const FAILURE_PREFIX = 'Não foi possível exportar';

function failureMessage(format: ExportFormat, error: unknown): string {
  const reason = error instanceof Error ? error.message : 'erro inesperado';
  return `${FAILURE_PREFIX} em ${format.label}: ${reason}`;
}

export function useDiagramExport(context: () => ExportContext): DiagramExport {
  const [exporting, setExporting] = useState(false);
  const [failure, setFailure] = useState<string>();

  const exportAs = (format: ExportFormat) => {
    setFailure(undefined);
    setExporting(true);
    format
      .run(context())
      .catch((error: unknown) => setFailure(failureMessage(format, error)))
      .finally(() => setExporting(false));
  };

  return { exporting, failure, exportAs };
}
