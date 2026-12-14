import type { Integration } from './Integration';

export type GraphEdge = Omit<Integration, 'product'>;
