import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { useState } from 'react';
import { describe, expect, it, vi } from 'vitest';
import { createTerm, suggestTerms } from '../services/dictionary';
import { ApiError } from '../services/httpClient';
import { makeSuggestion } from '../test/fixtures';
import { DictionaryAutocomplete } from './DictionaryAutocomplete';

vi.mock('../services/dictionary');

function Harness() {
  const [value, setValue] = useState('');
  return <DictionaryAutocomplete label="Tecnologia" categories={['technology']} value={value} onChange={setValue} />;
}

const combobox = () => screen.getByRole('combobox', { name: 'Tecnologia' });

async function typeInto(text: string) {
  const user = userEvent.setup();
  render(<Harness />);
  await user.type(combobox(), text);
  return user;
}

describe('DictionaryAutocomplete', () => {
  it('seleciona uma sugestão pelo teclado', async () => {
    vi.mocked(suggestTerms).mockResolvedValue([makeSuggestion()]);
    const user = await typeInto('post');
    await screen.findByRole('option', { name: /PostgreSQL/ });
    await user.keyboard('{ArrowDown}{Enter}');

    expect(combobox()).toHaveValue('postgres');
    expect(screen.queryByRole('listbox')).not.toBeInTheDocument();
  });

  it('mostra o termo final quando a variação é reconhecida', async () => {
    vi.mocked(suggestTerms).mockResolvedValue([makeSuggestion({ exact: true })]);
    await typeInto('postgresDB');

    expect(await screen.findByText('Será gravado como postgres')).toBeVisible();
    expect(screen.queryByRole('option', { name: /Salvar/ })).not.toBeInTheDocument();
  });

  it('oferece salvar como termo novo e grava pelo teclado', async () => {
    vi.mocked(suggestTerms).mockResolvedValue([]);
    vi.mocked(createTerm).mockResolvedValue({ id: 'technology:kafka', category: 'technology', key: 'kafka', label: 'kafka', active: true });
    const user = await typeInto('kafka');
    await screen.findByRole('option', { name: 'Salvar "kafka" como termo novo' });
    await user.keyboard('{ArrowUp}{Enter}');

    expect(createTerm).toHaveBeenCalledWith({ category: 'technology', label: 'kafka' });
    expect(combobox()).toHaveValue('kafka');
  });

  it('mostra a recusa da API ao salvar o termo', async () => {
    vi.mocked(suggestTerms).mockResolvedValue([]);
    vi.mocked(createTerm).mockRejectedValue(new ApiError(409, 'A chave kafka já está em uso'));
    const user = await typeInto('kafka');
    await user.click(await screen.findByRole('option', { name: /Salvar/ }));

    expect(await screen.findByRole('alert')).toHaveTextContent('A chave kafka já está em uso');
  });

  it('fecha a lista com Escape', async () => {
    vi.mocked(suggestTerms).mockResolvedValue([makeSuggestion()]);
    const user = await typeInto('post');
    await screen.findByRole('listbox');
    await user.keyboard('{Escape}');

    expect(screen.queryByRole('listbox')).not.toBeInTheDocument();
    expect(combobox()).toHaveAttribute('aria-expanded', 'false');
  });

  it('indica a opção ativa ao navegar com as setas', async () => {
    vi.mocked(suggestTerms).mockResolvedValue([makeSuggestion()]);
    const user = await typeInto('post');
    await screen.findByRole('listbox');
    await user.keyboard('{ArrowDown}');

    const option = screen.getByRole('option', { name: /PostgreSQL/ });
    expect(combobox()).toHaveAttribute('aria-activedescendant', option.id);
    expect(option).toHaveAttribute('aria-selected', 'true');
  });

  it('mostra o erro da busca de sugestões', async () => {
    vi.mocked(suggestTerms).mockRejectedValue(new ApiError(400, 'Categoria inválida'));
    await typeInto('x');

    expect(await screen.findByText('Categoria inválida')).toBeVisible();
  });
});
