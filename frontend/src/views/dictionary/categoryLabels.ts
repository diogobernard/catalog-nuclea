import type { SelectOption } from '../../components/SelectField';
import { DICTIONARY_CATEGORIES, type DictionaryCategory } from '../../types/DictionaryCategory';

const LABELS: Record<DictionaryCategory, string> = {
  language: 'Linguagem',
  framework: 'Framework',
  technology: 'Tecnologia',
  segmentation: 'Segmentação',
  'sub-segmentation': 'Subsegmentação',
  protocol: 'Protocolo',
};

export const CATEGORY_OPTIONS: SelectOption[] = DICTIONARY_CATEGORIES.map((category) => ({ value: category, label: LABELS[category] }));
