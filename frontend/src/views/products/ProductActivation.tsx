import { Button } from '../../components/Button';
import { ConfirmAction } from '../../components/ConfirmAction';
import { ProblemAlert } from '../../components/ProblemAlert';
import { useSubmit } from '../../hooks/useSubmit';
import { updateProduct } from '../../services/products';
import type { Product } from '../../types/Product';

type ProductActivationProps = { product: Product; onChanged: (product: Product) => void };

export function ProductActivation({ product, onChanged }: ProductActivationProps) {
  const { submit, submitting, error } = useSubmit((active: boolean) => updateProduct(product.name, { active }));
  const change = async (active: boolean): Promise<void> => {
    const updated = await submit(active);
    if (updated) {
      onChanged(updated);
    }
  };
  return (
    <div className="flex flex-col items-start gap-2">
      <ProblemAlert error={error} />
      {product.active ? (
        <ConfirmAction
          label="Desativar produto"
          question={`Desativar o produto ${product.name}? Ele sai das listas e da busca, e o sistema e as integrações ficam somente leitura.`}
          confirmLabel="Confirmar desativação"
          busy={submitting}
          onConfirm={() => void change(false)}
        />
      ) : (
        <Button label="Reativar produto" variant="secondary" disabled={submitting} onClick={() => void change(true)} />
      )}
    </div>
  );
}
