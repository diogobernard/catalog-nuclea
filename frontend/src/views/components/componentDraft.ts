import type { CatalogComponent } from '../../types/CatalogComponent';
import type { ComponentInfo } from '../../types/ComponentInfo';
import type { ComponentKind } from '../../types/ComponentKind';
import type { ComponentType } from '../../types/ComponentType';
import type { StackItem } from '../../types/StackItem';

export type StackItemDraft = { name: string; fixed: boolean; version: string; versions: string };

export type ComponentDraft = {
  name: string;
  type: ComponentType;
  description: string;
  languageName: string;
  languageVersion: string;
  stack: StackItemDraft[];
  technology: string;
  kind: string;
  version: string;
};

export type DraftFieldsProps = {
  draft: ComponentDraft;
  onChange: (changes: Partial<ComponentDraft>) => void;
};

export const EMPTY_STACK_ITEM: StackItemDraft = { name: '', fixed: true, version: '', versions: '' };

export const EMPTY_DRAFT: ComponentDraft = {
  name: '',
  type: 'application',
  description: '',
  languageName: '',
  languageVersion: '',
  stack: [],
  technology: '',
  kind: '',
  version: '',
};

const SEPARATOR = ',';

function toStackItem(item: StackItemDraft): StackItem {
  if (item.fixed) {
    return { name: item.name, version: item.version };
  }
  const versions = item.versions.split(SEPARATOR).map((version) => version.trim());
  return { name: item.name, available_versions: versions.filter((version) => version !== '') };
}

function technologyInfo(draft: ComponentDraft): ComponentInfo {
  return { technology: draft.technology, kind: draft.kind as ComponentKind, version: draft.version };
}

const INFO_BY_TYPE: Record<ComponentType, (draft: ComponentDraft) => ComponentInfo> = {
  application: (draft) => ({
    language: { name: draft.languageName, version: draft.languageVersion },
    stack: draft.stack.map(toStackItem),
  }),
  database: technologyInfo,
  messaging: technologyInfo,
  external: (draft) => ({ kind: draft.kind as ComponentKind }),
};

export function toComponent(draft: ComponentDraft): CatalogComponent {
  return { name: draft.name, type: draft.type, description: draft.description, info: INFO_BY_TYPE[draft.type](draft) };
}

function toStackDraft(item: StackItem): StackItemDraft {
  const fixed = item.available_versions === undefined;
  return { name: item.name, fixed, version: item.version ?? '', versions: (item.available_versions ?? []).join(`${SEPARATOR} `) };
}

export function toDraft(component: CatalogComponent): ComponentDraft {
  const { info } = component;
  return {
    name: component.name,
    type: component.type,
    description: component.description ?? '',
    languageName: info.language?.name ?? '',
    languageVersion: info.language?.version ?? '',
    stack: (info.stack ?? []).map(toStackDraft),
    technology: info.technology ?? '',
    kind: info.kind ?? '',
    version: info.version ?? '',
  };
}
