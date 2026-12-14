import type { SelectOption } from '../../components/SelectField';
import { COMPONENT_TYPES, type ComponentType } from '../../types/ComponentType';

export const TYPE_LABELS: Record<ComponentType, string> = {
  application: 'Aplicação',
  database: 'Banco de dados',
  messaging: 'Mensageria',
  external: 'Elemento externo',
};

export const TYPE_OPTIONS: SelectOption[] = COMPONENT_TYPES.map((type) => ({ value: type, label: TYPE_LABELS[type] }));

const SELECT_PROMPT: SelectOption = { value: '', label: 'Selecione' };

const KIND_OPTIONS: Record<ComponentType, SelectOption[]> = {
  application: [],
  database: [SELECT_PROMPT, { value: 'relational', label: 'Relacional' }, { value: 'non-relational', label: 'Não relacional' }],
  messaging: [SELECT_PROMPT, { value: 'queue', label: 'Fila' }, { value: 'topic', label: 'Tópico' }],
  external: [SELECT_PROMPT, { value: 'person', label: 'Pessoa' }, { value: 'system', label: 'Sistema' }],
};

export function kindOptions(type: ComponentType): SelectOption[] {
  return KIND_OPTIONS[type];
}
