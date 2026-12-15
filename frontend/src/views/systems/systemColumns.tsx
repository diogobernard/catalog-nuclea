import { TYPE_LABELS } from '../../components/componentLabels';
import { ActionButton } from '../../components/ActionButton';
import type { Column } from '../../components/DataTable';
import type { CatalogComponent } from '../../types/CatalogComponent';
import type { SystemComponent } from '../../types/SystemComponent';
import { ProductVersionInput } from './ProductVersionInput';
import { StackChoices } from './StackChoices';
import { chooseVersion, removeComponent, setProductVersion } from './systemDraft';
import type { Problem } from './systemProblems';

export type SystemColumnsSettings = {
  draft: SystemComponent[];
  catalog: CatalogComponent[];
  problems: Problem[];
  readOnly: boolean;
  onChange: (draft: SystemComponent[]) => void;
};

type SystemColumn = Column<SystemComponent>;

function componentType(catalog: CatalogComponent[], name: string): string {
  const match = catalog.find((item) => item.name === name);
  return match ? TYPE_LABELS[match.type] : '';
}

const componentColumn = (catalog: CatalogComponent[]): SystemColumn => ({
  header: 'Componente',
  cell: (item) => (
    <>
      <span className="font-mono font-medium">{item.component}</span>
      <span className="block text-xs text-ink-muted">{componentType(catalog, item.component)}</span>
    </>
  ),
});

const versionColumn = ({ draft, readOnly, onChange }: SystemColumnsSettings): SystemColumn => ({
  header: 'Versão no produto',
  cell: (item) => (
    <ProductVersionInput
      component={item.component}
      value={item.version ?? ''}
      disabled={readOnly}
      onChange={(version) => onChange(setProductVersion(draft, item.component, version))}
    />
  ),
});

const choicesColumn = ({ draft, catalog, problems, readOnly, onChange }: SystemColumnsSettings): SystemColumn => ({
  header: 'Versões escolhidas',
  cell: (item) => (
    <StackChoices
      item={item}
      catalogComponent={catalog.find((candidate) => candidate.name === item.component)}
      problems={problems}
      disabled={readOnly}
      onChoose={(technology, version) => onChange(chooseVersion(draft, item.component, technology, version))}
    />
  ),
});

const removeColumn = ({ draft, onChange }: SystemColumnsSettings): SystemColumn => ({
  header: 'Ações',
  cell: (item) => <ActionButton label="Remover" accessibleName={`Remover ${item.component}`} onClick={() => onChange(removeComponent(draft, item.component))} />,
});

export function systemColumns(settings: SystemColumnsSettings): SystemColumn[] {
  const columns = [componentColumn(settings.catalog), versionColumn(settings), choicesColumn(settings)];
  return settings.readOnly ? columns : [...columns, removeColumn(settings)];
}
