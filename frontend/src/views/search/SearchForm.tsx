import { useState } from 'react';
import { ActionButton } from '../../components/ActionButton';
import { ChoiceField } from '../../components/ChoiceField';
import { TextInputField } from '../../components/TextInputField';
import type { Product } from '../../types/Product';
import type { SearchFilters } from '../../types/SearchFilters';

type SearchFormProps = {
  initial: SearchFilters;
  products: Product[];
  onSearch: (filters: SearchFilters) => void;
};

export function SearchForm({ initial, products, onSearch }: SearchFormProps) {
  const [filters, setFilters] = useState(initial);
  const change = (next: Partial<SearchFilters>): void => setFilters({ ...filters, ...next });
  const choices = products.map((product) => ({ value: product.name, label: `${product.name} · ${product.label}` }));
  return (
    <form
      aria-label="Filtros da busca"
      onSubmit={(event) => { event.preventDefault(); onSearch(filters); }}
      className="flex flex-col gap-3 rounded-md border border-line bg-surface p-4"
    >
      <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
        <ChoiceField label="Produto" value={filters.product ?? ''} choices={choices} placeholder="Todos os produtos" onChange={(product) => change({ product })} />
        <TextInputField label="Componente" value={filters.component ?? ''} hint="Nome exato." onChange={(component) => change({ component })} />
        <TextInputField label="Tecnologia" value={filters.technology ?? ''} hint="Linguagem, framework ou tecnologia." onChange={(technology) => change({ technology })} />
        <TextInputField label="Versão" value={filters.version ?? ''} hint="Exige uma tecnologia." onChange={(version) => change({ version })} />
      </div>
      <label className="flex w-fit items-center gap-2">
        <input type="checkbox" checked={filters.include_inactive === true} onChange={(event) => change({ include_inactive: event.target.checked })} className="h-4 w-4 accent-brand" />
        Incluir produtos desativados
      </label>
      <div className="flex gap-2">
        <ActionButton type="submit" variant="primary" label="Buscar" />
        <ActionButton label="Limpar filtros" onClick={() => onSearch({})} />
      </div>
    </form>
  );
}
