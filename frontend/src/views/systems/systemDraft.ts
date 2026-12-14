import { toMergePatch } from '../../services/requestBody';
import type { CatalogComponent } from '../../types/CatalogComponent';
import type { ProductSystem } from '../../types/ProductSystem';
import type { StackItem } from '../../types/StackItem';
import type { SystemComponent } from '../../types/SystemComponent';

export function variableItems(component?: CatalogComponent): StackItem[] {
  return (component?.info.stack ?? []).filter((item) => item.available_versions !== undefined);
}

export function chosenVersion(item: SystemComponent, technology: string): string {
  return item.stack?.find((choice) => choice.name === technology)?.version ?? '';
}

export function addComponent(draft: SystemComponent[], name: string): SystemComponent[] {
  return [...draft, { component: name }];
}

export function removeComponent(draft: SystemComponent[], name: string): SystemComponent[] {
  return draft.filter((item) => item.component !== name);
}

function updateItem(draft: SystemComponent[], name: string, change: (item: SystemComponent) => SystemComponent) {
  return draft.map((item) => (item.component === name ? change(item) : item));
}

export function setProductVersion(draft: SystemComponent[], name: string, version: string): SystemComponent[] {
  return updateItem(draft, name, (item) => ({ ...item, version }));
}

export function chooseVersion(draft: SystemComponent[], name: string, technology: string, version: string): SystemComponent[] {
  return updateItem(draft, name, (item) => {
    const others = (item.stack ?? []).filter((choice) => choice.name !== technology);
    return { ...item, stack: version === '' ? others : [...others, { name: technology, version }] };
  });
}

export function hasChanges(original: ProductSystem | undefined, draft: SystemComponent[]): boolean {
  if (!original) {
    return true;
  }
  return Object.keys(toMergePatch({ components: original.components ?? [] }, { components: draft })).length > 0;
}
