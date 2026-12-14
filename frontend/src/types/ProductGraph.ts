import type { GraphEdge } from './GraphEdge';
import type { GraphNode } from './GraphNode';
import type { Product } from './Product';

export type ProductGraph = {
  product: Product;
  nodes?: GraphNode[];
  edges?: GraphEdge[];
};
