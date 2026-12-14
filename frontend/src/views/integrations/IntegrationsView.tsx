import { useParams } from 'react-router-dom';
import { LoadingMessage } from '../../components/LoadingMessage';
import { ProductPageHeader } from '../../components/ProductPageHeader';
import { RetryAlert } from '../../components/RetryAlert';
import { useIntegrations } from '../../hooks/useIntegrations';
import { useProduct } from '../../hooks/useProduct';
import { IntegrationsContent } from './IntegrationsContent';

export function IntegrationsView() {
  const { name = '' } = useParams();
  const { product, loading, error, reload } = useProduct(name);
  const state = useIntegrations(name);
  const failure = error ?? state.error;
  const ready = product && !loading && !state.loading;
  return (
    <section aria-labelledby="integrations-title" className="flex flex-col gap-4">
      <ProductPageHeader id="integrations-title" title="Integrações do produto" productName={name} productLabel={product?.label} />
      {failure && <RetryAlert error={failure} onRetry={() => { reload(); state.reload(); }} />}
      {!failure && !ready && <LoadingMessage text="Carregando as integrações…" />}
      {!failure && ready && <IntegrationsContent product={product} state={state} />}
    </section>
  );
}
