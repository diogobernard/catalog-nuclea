import { BOUNDARY_PADDING, BOUNDARY_TITLE_HEIGHT, NODE_HEIGHT, NODE_WIDTH } from './dimensions';
import type { Bounds, Position } from './layoutTypes';

export const EMPTY_BOUNDS: Bounds = { x: 0, y: 0, width: NODE_WIDTH + 2 * BOUNDARY_PADDING, height: NODE_HEIGHT + 2 * BOUNDARY_PADDING };

export function boundaryAround(positions: Position[]): Bounds {
  if (positions.length === 0) {
    return EMPTY_BOUNDS;
  }
  const left = Math.min(...positions.map(({ x }) => x));
  const top = Math.min(...positions.map(({ y }) => y));
  const right = Math.max(...positions.map(({ x }) => x)) + NODE_WIDTH;
  const bottom = Math.max(...positions.map(({ y }) => y)) + NODE_HEIGHT;
  return {
    x: left - BOUNDARY_PADDING,
    y: top - BOUNDARY_PADDING - BOUNDARY_TITLE_HEIGHT,
    width: right - left + 2 * BOUNDARY_PADDING,
    height: bottom - top + 2 * BOUNDARY_PADDING + BOUNDARY_TITLE_HEIGHT,
  };
}
