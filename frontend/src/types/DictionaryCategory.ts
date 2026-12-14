export const DICTIONARY_CATEGORIES = [
  'language',
  'framework',
  'technology',
  'segmentation',
  'sub-segmentation',
  'protocol',
] as const;

export type DictionaryCategory = (typeof DICTIONARY_CATEGORIES)[number];
