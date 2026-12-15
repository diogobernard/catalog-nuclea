import type { IntegrationMode } from './IntegrationMode';
import type { Permission } from './Permission';

export type Integration = {
  id: string;
  product: string;
  origin_id: string;
  destination_id: string;
  mode: IntegrationMode;
  protocol?: string;
  permission?: Permission;
  description?: string;
};
