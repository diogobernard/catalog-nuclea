import type { PendingChoice } from './PendingChoice';
import type { SystemComponent } from './SystemComponent';

export type ProductSystem = {
  product: string;
  components?: SystemComponent[];
  pending_choices?: PendingChoice[];
};
