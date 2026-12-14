import { type FormEvent, useState } from 'react';
import { Button } from '../../components/Button';
import { ProblemAlert } from '../../components/ProblemAlert';
import type { ApiError } from '../../services/httpClient';
import { toMergePatch } from '../../services/requestBody';
import { ProductFields } from './ProductFields';
import { EMPTY_VALUES, type ProductValues } from './productValues';

type ProductFormProps = {
  original?: ProductValues;
  submitLabel: string;
  submitting: boolean;
  error?: ApiError;
  onSubmit: (values: ProductValues) => void;
};

export function ProductForm({ original, submitLabel, submitting, error, onSubmit }: ProductFormProps) {
  const [values, setValues] = useState<ProductValues>(original ?? EMPTY_VALUES);
  const dirty = !original || Object.keys(toMergePatch(original, values)).length > 0;
  const submit = (event: FormEvent): void => {
    event.preventDefault();
    onSubmit(values);
  };
  return (
    <form onSubmit={submit} className="flex flex-col gap-4 rounded-md border border-line bg-surface p-4">
      <ProductFields values={values} nameLocked={original !== undefined} onChange={(changes) => setValues({ ...values, ...changes })} />
      <ProblemAlert error={error} />
      <div><Button type="submit" label={submitLabel} disabled={submitting || !dirty} /></div>
    </form>
  );
}
