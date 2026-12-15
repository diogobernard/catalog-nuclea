import { Link } from 'react-router-dom';
import type { IntegrationChange } from '../../hooks/useIntegrations';
import type { Submission } from '../../hooks/useSubmit';
import type { CatalogComponent } from '../../types/CatalogComponent';
import type { Integration } from '../../types/Integration';
import { IntegrationForm } from './IntegrationForm';

type IntegrationFormSlotProps = {
  product: string;
  components: CatalogComponent[];
  editing?: Integration;
  saving: Submission<IntegrationChange, Integration>;
  onDone: () => void;
};

export function IntegrationFormSlot({ components, ...form }: IntegrationFormSlotProps) {
  if (components.length < 2) {
    return (
      <p className="panel">
        Adicione pelo menos dois componentes ao{' '}
        <Link to={`/products/${form.product}/system`} className="font-medium text-brand underline underline-offset-2">sistema do produto</Link>{' '}
        para criar integrações.
      </p>
    );
  }
  return <IntegrationForm components={components} {...form} />;
}
