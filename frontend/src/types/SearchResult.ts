import type { ComponentType } from './ComponentType';
import type { TechnologyVersion } from './TechnologyVersion';

export type SearchResultItem = {
  product?: string;
  component: string;
  type: ComponentType;
  technologies?: TechnologyVersion[];
};

export type SearchResult = {
  has_next?: boolean;
  items?: SearchResultItem[];
};
