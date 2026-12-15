import { DictionaryAutocomplete } from '../../components/DictionaryAutocomplete';
import { TextField } from '../../components/TextField';
import type { ProductValues } from './productValues';

type ProductFieldsProps = {
  values: ProductValues;
  nameLocked: boolean;
  onChange: (changes: Partial<ProductValues>) => void;
};

export function ProductFields({ values, nameLocked, onChange }: ProductFieldsProps) {
  const nameHint = nameLocked ? 'A sigla identifica o produto e não pode ser alterada.' : 'Use letras minúsculas, números e hífen, como pcr-01. Espaços viram hífens.';
  return (
    <>
      <div className="grid gap-3 sm:grid-cols-2">
        <TextField label="Sigla" identifier required readOnly={nameLocked} hint={nameHint} value={values.name} onChange={(name) => onChange({ name })} />
        <TextField label="Rótulo" required value={values.label} onChange={(label) => onChange({ label })} />
      </div>
      <div className="grid gap-3 sm:grid-cols-2">
        <DictionaryAutocomplete label="Segmentação" required categories={['segmentation']} value={values.segmentation} onChange={(segmentation) => onChange({ segmentation })} />
        <DictionaryAutocomplete label="Subsegmentação" required categories={['sub-segmentation']} value={values.sub_segmentation} onChange={(sub_segmentation) => onChange({ sub_segmentation })} />
      </div>
    </>
  );
}
