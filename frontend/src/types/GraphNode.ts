import type { ComponentKind } from './ComponentKind';
import type { ComponentType } from './ComponentType';
import type { TechnologyVersion } from './TechnologyVersion';

export type GraphNode = {
  name: string;
  type: ComponentType;
  kind?: ComponentKind;
  description?: string;
  version?: string;
  technologies?: TechnologyVersion[];
};
