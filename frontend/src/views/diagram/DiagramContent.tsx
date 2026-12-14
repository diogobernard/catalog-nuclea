import { useRef } from 'react';
import type { ExportContext } from '../../c4/exportFormats';
import type { PositionedGraph } from '../../c4/layoutTypes';
import { toFlowElements } from '../../c4/toFlowElements';
import { InactiveProductNotice } from '../../components/InactiveProductNotice';
import type { ProductGraph } from '../../types/ProductGraph';
import { DiagramCanvas } from './DiagramCanvas';
import { DiagramHeader } from './DiagramHeader';
import { EmptyDiagram } from './EmptyDiagram';
import { ExportFailure } from './ExportFailure';
import { TextAlternative } from './TextAlternative';
import { useDiagramExport } from './useDiagramExport';

const VIEWPORT_SELECTOR = '.react-flow__viewport';

type DiagramContentProps = { graph: ProductGraph; layout: PositionedGraph };

export function DiagramContent({ graph, layout }: DiagramContentProps) {
  const canvasRef = useRef<HTMLDivElement>(null);
  const viewport = () => canvasRef.current?.querySelector<HTMLElement>(VIEWPORT_SELECTOR) ?? null;
  const { exporting, failure, exportAs } = useDiagramExport((): ExportContext => ({ graph, layout, viewport: viewport() }));
  const hasNodes = (graph.nodes ?? []).length > 0;
  return (
    <>
      <DiagramHeader product={graph.product} canExport={!exporting} onExport={exportAs} />
      {!graph.product.active && <InactiveProductNotice productName={graph.product.name} />}
      <ExportFailure message={failure} />
      {hasNodes ? <DiagramCanvas elements={toFlowElements(graph, layout)} canvasRef={canvasRef} /> : <EmptyDiagram product={graph.product} />}
      <TextAlternative graph={graph} />
    </>
  );
}
