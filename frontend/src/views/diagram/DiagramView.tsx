import { useParams } from 'react-router-dom';
import { ProblemAlert } from '../../components/ProblemAlert';
import { useDiagramLayout } from '../../hooks/useDiagramLayout';
import { useProductGraph } from '../../hooks/useProductGraph';
import { DiagramContent } from './DiagramContent';

export function DiagramView() {
  const { name = '' } = useParams();
  const { graph, loading, error } = useProductGraph(name);
  const { layout, loading: laying, error: layoutError } = useDiagramLayout(graph);
  const failure = error ?? layoutError;
  return (
    <section aria-label="Desenho C4" className="flex flex-col gap-4" aria-busy={loading || laying}>
      <ProblemAlert error={failure} />
      {!failure && (loading || laying) && <p role="status" className="text-ink-muted">Montando o desenho…</p>}
      {graph && layout && <DiagramContent key={graph.product.name} graph={graph} layout={layout} />}
    </section>
  );
}
