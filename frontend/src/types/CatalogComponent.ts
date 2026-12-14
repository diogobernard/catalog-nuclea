import type { ComponentInfo } from './ComponentInfo';
import type { ComponentType } from './ComponentType';

export type CatalogComponent = {
  name: string;
  type: ComponentType;
  description?: string;
  info: ComponentInfo;
};
