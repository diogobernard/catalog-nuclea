import { Download } from 'lucide-react';
import { buttonClass } from '../../components/buttonStyles';
import { useId, useState } from 'react';
import { EXPORT_FORMATS, type ExportFormat } from '../../c4/exportFormats';

type ExportMenuProps = { disabled: boolean; onExport: (format: ExportFormat) => void };

function FormatButton({ format, onPick }: { format: ExportFormat; onPick: (format: ExportFormat) => void }) {
  return (
    <button
      type="button"
      onClick={() => onPick(format)}
      className="w-full rounded-sm px-3 py-1.5 text-left transition-colors hover:bg-brand-tint"
    >
      {format.label}
    </button>
  );
}

function FormatGroup({ group, onPick }: { group: ExportFormat['group']; onPick: (format: ExportFormat) => void }) {
  return (
    <li role="group" aria-label={group} className="border-t border-line py-1 first:border-t-0">
      <p className="px-3 py-1 text-xs font-semibold text-ink-muted">{group}</p>
      <ul>
        {EXPORT_FORMATS.filter((format) => format.group === group).map((format) => (
          <li key={format.id}><FormatButton format={format} onPick={onPick} /></li>
        ))}
      </ul>
    </li>
  );
}

export function ExportMenu({ disabled, onExport }: ExportMenuProps) {
  const [open, setOpen] = useState(false);
  const menuId = useId();
  const pick = (format: ExportFormat) => {
    setOpen(false);
    onExport(format);
  };
  return (
    <div className="relative" onKeyDown={(event) => event.key === 'Escape' && setOpen(false)}>
      <button
        type="button"
        disabled={disabled}
        aria-expanded={open}
        aria-controls={menuId}
        onClick={() => setOpen(!open)}
        className={buttonClass('primary')}
      >
        <Download size={18} aria-hidden /> Exportar
      </button>
      {open && (
        <ul id={menuId} aria-label="Formatos de exportação" className="absolute right-0 z-10 max-sm:right-auto max-sm:left-0 mt-1 w-56 rounded-md border border-line bg-surface shadow-md">
          <FormatGroup group="Imagem" onPick={pick} />
          <FormatGroup group="Texto" onPick={pick} />
        </ul>
      )}
    </div>
  );
}
