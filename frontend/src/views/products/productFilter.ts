import type { Product } from '../../types/Product';

function normalize(value: string): string {
  return value.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase();
}

export function filterProducts(products: Product[], query: string): Product[] {
  const term = normalize(query.trim());
  if (!term) return products;
  return products.filter(({ name, label, segmentation, sub_segmentation }) =>
    [name, label, segmentation, sub_segmentation].some((value) => normalize(value).includes(term)),
  );
}
