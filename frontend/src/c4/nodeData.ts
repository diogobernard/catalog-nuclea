import type { C4Shape } from './shapes';

export type C4NodeData = {
  name: string;
  shape: C4Shape;
  shapeLabel: string;
  ariaLabel: string;
  technology: string;
  description: string;
  version: string;
};

export type BoundaryData = { label: string; name: string };

export type RelData = { label: string; technology: string };
