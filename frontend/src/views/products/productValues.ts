import type { Product } from '../../types/Product';
import type { ProductInput } from '../../types/ProductInput';

export type ProductValues = Omit<ProductInput, 'active'>;

export const EMPTY_VALUES: ProductValues = { name: '', label: '', segmentation: '', sub_segmentation: '' };

export function toValues(product: Product): ProductValues {
  const { name, label, segmentation, sub_segmentation } = product;
  return { name, label, segmentation, sub_segmentation };
}
