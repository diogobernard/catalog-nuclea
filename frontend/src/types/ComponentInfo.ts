import type { ComponentKind } from './ComponentKind';
import type { Language } from './Language';
import type { StackItem } from './StackItem';

export type ComponentInfo = {
  language?: Language;
  stack?: StackItem[];
  technology?: string;
  kind?: ComponentKind;
  version?: string;
};
