import { EMPTY_BOUNDS } from '../c4/bounds';
import { layoutGraph } from '../c4/layout';
import type { PositionedGraph } from '../c4/layoutTypes';
import type { ProductGraph } from '../types/ProductGraph';
import { type Resource, useResource } from './useResource';

export type DiagramLayoutState = Omit<Resource<PositionedGraph>, 'data'> & { layout?: PositionedGraph };

const EMPTY_LAYOUT: PositionedGraph = { positions: {}, bounds: EMPTY_BOUNDS };

function layoutKey(graph?: ProductGraph): string {
  if (!graph) {
    return 'layout:none';
  }
  const names = (graph.nodes ?? []).map(({ name }) => name).join(',');
  const edges = (graph.edges ?? []).map(({ id }) => id).join(',');
  return `layout:${graph.product.name}:${names}:${edges}`;
}

export function useDiagramLayout(graph?: ProductGraph): DiagramLayoutState {
  const { data, loading, error, reload } = useResource(
    () => (graph ? layoutGraph(graph.nodes ?? [], graph.edges ?? []) : Promise.resolve(EMPTY_LAYOUT)),
    layoutKey(graph),
  );
  return { layout: graph ? data : undefined, loading: !graph || loading, error, reload };
}
