export type TermSeed = { category: string; label: string };

export const SEGMENTATION = 'pagamentos';
export const SUB_SEGMENTATION = 'cartoes';

export const BASE_TERMS: TermSeed[] = [
  { category: 'segmentation', label: 'Pagamentos' },
  { category: 'sub-segmentation', label: 'Cartoes' },
  { category: 'language', label: 'java' },
  { category: 'framework', label: 'atlante' },
  { category: 'framework', label: 'jboss' },
  { category: 'technology', label: 'postgres' },
  { category: 'technology', label: 'rabbitmq' },
  { category: 'protocol', label: 'http' },
  { category: 'protocol', label: 'jdbc' },
];
