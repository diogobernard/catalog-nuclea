import type { ReactNode } from 'react';
import { PageHeader } from './PageHeader';
import { ProductSections } from './ProductSections';

type ProductPageHeaderProps = {
  id: string;
  title: string;
  productName: string;
  productLabel?: string;
  children?: ReactNode;
};

export function ProductPageHeader({ id, title, productName, productLabel, children }: ProductPageHeaderProps) {
  const description = productLabel ? `${productLabel} · ${productName}` : productName;
  return (
    <>
      <PageHeader id={id} title={title} description={description}>{children}</PageHeader>
      <ProductSections name={productName} />
    </>
  );
}
