import { useNavigate } from 'react-router-dom';
import { PageHeader } from '../../components/PageHeader';
import { useSubmit } from '../../hooks/useSubmit';
import { createProduct } from '../../services/products';
import { ProductForm } from './ProductForm';
import type { ProductValues } from './productValues';

export function ProductFormView() {
  const navigate = useNavigate();
  const { submit, submitting, error } = useSubmit(createProduct);
  const create = async (values: ProductValues): Promise<void> => {
    const created = await submit(values);
    if (created) {
      navigate(`/products/${encodeURIComponent(created.name)}`);
    }
  };
  return (
    <section className="flex flex-col gap-4">
      <PageHeader title="Novo produto" />
      <ProductForm submitLabel="Criar produto" submitting={submitting} error={error} onSubmit={create} />
    </section>
  );
}
