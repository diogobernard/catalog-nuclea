import { useState } from 'react';
import { useSubmit } from '../../hooks/useSubmit';
import { updateProduct } from '../../services/products';
import { toMergePatch } from '../../services/requestBody';
import type { Product } from '../../types/Product';
import { ProductForm } from './ProductForm';
import { type ProductValues, toValues } from './productValues';

type ProductEditorProps = { product: Product; onSaved: (product: Product) => void };

export function ProductEditor({ product, onSaved }: ProductEditorProps) {
  const [saved, setSaved] = useState(false);
  const { submit, submitting, error } = useSubmit((values: ProductValues) =>
    updateProduct(product.name, toMergePatch(toValues(product), values)),
  );
  const save = async (values: ProductValues): Promise<void> => {
    const updated = await submit(values);
    setSaved(updated !== undefined);
    if (updated) {
      onSaved(updated);
    }
  };
  return (
    <div className="flex flex-col gap-2">
      <ProductForm original={toValues(product)} submitLabel="Salvar alterações" submitting={submitting} error={error} onSubmit={save} />
      {saved && <p role="status" className="text-brand">Alterações salvas.</p>}
    </div>
  );
}
