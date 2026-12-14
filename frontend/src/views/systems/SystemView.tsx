import { useParams } from 'react-router-dom';
import { LoadingMessage } from '../../components/LoadingMessage';
import { ProductPageHeader } from '../../components/ProductPageHeader';
import { RetryAlert } from '../../components/RetryAlert';
import { useProduct } from '../../hooks/useProduct';
import { useSystem } from '../../hooks/useSystem';
import { SystemEditor } from './SystemEditor';

export function SystemView() {
  const { name = '' } = useParams();
  const { product, loading, error, reload } = useProduct(name);
  const state = useSystem(name);
  const failure = error ?? state.error;
  const ready = product && !loading && !state.loading;
  return (
    <section aria-labelledby="system-title" className="flex flex-col gap-4">
      <ProductPageHeader id="system-title" title="Sistema do produto" productName={name} productLabel={product?.label} />
      {failure && <RetryAlert error={failure} onRetry={() => { reload(); state.reload(); }} />}
      {!failure && !ready && <LoadingMessage text="Carregando o sistema…" />}
      {!failure && ready && <SystemEditor key={state.revision} product={product} state={state} />}
    </section>
  );
}
