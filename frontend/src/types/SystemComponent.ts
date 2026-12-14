import type { ChosenVersion } from './ChosenVersion';

export type SystemComponent = {
  component: string;
  version?: string;
  stack?: ChosenVersion[];
};
