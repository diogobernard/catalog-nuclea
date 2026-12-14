import { VersionChoiceSelect } from '../../components/VersionChoiceSelect';
import type { CatalogComponent } from '../../types/CatalogComponent';
import type { SystemComponent } from '../../types/SystemComponent';
import { chosenVersion, variableItems } from './systemDraft';
import { type Problem, problemFor } from './systemProblems';

type StackChoicesProps = {
  item: SystemComponent;
  catalogComponent?: CatalogComponent;
  problems: Problem[];
  disabled: boolean;
  onChoose: (technology: string, version: string) => void;
};

export function StackChoices({ item, catalogComponent, problems, disabled, onChoose }: StackChoicesProps) {
  const items = variableItems(catalogComponent);
  if (items.length === 0) {
    return <span className="text-ink-muted">Sem tecnologias que variam por produto</span>;
  }
  return (
    <div className="flex flex-wrap gap-3">
      {items.map((stackItem) => {
        const value = chosenVersion(item, stackItem.name);
        return (
          <div key={stackItem.name} className="min-w-44">
            <VersionChoiceSelect
              label={`${stackItem.name} em ${item.component}`}
              versions={stackItem.available_versions ?? []}
              value={value}
              error={problemFor(problems, item.component, stackItem.name, value)?.message}
              disabled={disabled}
              onChange={(version) => onChoose(stackItem.name, version)}
            />
          </div>
        );
      })}
    </div>
  );
}
