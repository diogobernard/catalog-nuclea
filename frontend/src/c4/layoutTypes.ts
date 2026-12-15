export type Position = { x: number; y: number };

export type Bounds = { x: number; y: number; width: number; height: number };

export type PositionedGraph = { positions: Record<string, Position>; bounds: Bounds; productBounds?: Bounds };
