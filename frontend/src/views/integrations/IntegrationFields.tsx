import { TYPE_LABELS } from '../../components/componentLabels';
import { ChoiceField } from '../../components/ChoiceField';
import { DictionaryAutocomplete } from '../../components/DictionaryAutocomplete';
import { TextInputField } from '../../components/TextInputField';
import type { CatalogComponent } from '../../types/CatalogComponent';
import { type IntegrationForm, involvesDatabase } from './integrationValues';

const MODES = [{ value: 'sync', label: 'Síncrono' }, { value: 'async', label: 'Assíncrono' }];
const PERMISSIONS = [{ value: 'read', label: 'Leitura' }, { value: 'write', label: 'Escrita (inclui leitura)' }];

type IntegrationFieldsProps = {
  form: IntegrationForm;
  components: CatalogComponent[];
  onChange: (change: Partial<IntegrationForm>) => void;
};

export function IntegrationFields({ form, components, onChange }: IntegrationFieldsProps) {
  const optionalProtocol = components.some(({ name, type }) =>
    (type === 'messaging' || type === 'database') && [form.origin_id, form.destination_id].includes(name));
  const names = components.map((component) => ({ value: component.name, label: `${component.name} · ${TYPE_LABELS[component.type]}` }));
  return (
    <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
      <ChoiceField label="Origem" required value={form.origin_id} choices={names} placeholder="Escolha a origem" onChange={(origin_id) => onChange({ origin_id })} />
      <ChoiceField label="Destino" required value={form.destination_id} choices={names} placeholder="Escolha o destino" onChange={(destination_id) => onChange({ destination_id })} />
      <ChoiceField label="Modo" required value={form.mode} choices={MODES} onChange={(mode) => onChange({ mode })} />
      <DictionaryAutocomplete label="Protocolo" required={!optionalProtocol} categories={['protocol']} value={form.protocol} onChange={(protocol) => onChange({ protocol })} />
      {involvesDatabase(form, components) && (
        <ChoiceField label="Permissão" required value={form.permission} choices={PERMISSIONS} placeholder="Escolha a permissão" hint="Obrigatória quando a integração envolve um banco." onChange={(permission) => onChange({ permission })} />
      )}
      <TextInputField label="Descrição" value={form.description} hint="Rótulo da seta no desenho C4." onChange={(description) => onChange({ description })} />
    </div>
  );
}
