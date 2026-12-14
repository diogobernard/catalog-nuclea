import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import { createTerm, listTerms } from '../../services/dictionary';
import { ApiError } from '../../services/httpClient';
import { renderRoute } from '../../test/renderView';
import { DictionaryView } from './DictionaryView';

vi.mock('../../services/dictionary');

const POSTGRES = { id: 'technology:postgres', category: 'technology' as const, key: 'postgres', label: 'PostgreSQL', synonyms: ['postgresdb'], active: true };

describe('DictionaryView', () => {
  it('lista os termos da categoria e troca de categoria', async () => {
    const user = userEvent.setup();
    vi.mocked(listTerms).mockResolvedValue([POSTGRES]);
    renderRoute('/dictionary', '/dictionary', <DictionaryView />);

    expect(await screen.findByText('postgres')).toBeVisible();
    await user.selectOptions(screen.getByLabelText('Categoria'), 'protocol');

    expect(listTerms).toHaveBeenLastCalledWith('protocol');
  });

  it('cria o termo e informa como ele foi gravado', async () => {
    const user = userEvent.setup();
    vi.mocked(listTerms).mockResolvedValue([]);
    vi.mocked(createTerm).mockResolvedValue(POSTGRES);
    renderRoute('/dictionary', '/dictionary', <DictionaryView />);

    await user.type(await screen.findByLabelText(/Nome do termo/), 'POSTGRES');
    await user.click(screen.getByRole('button', { name: 'Criar termo' }));

    expect(await screen.findByText('Termo gravado como PostgreSQL (postgres).')).toBeVisible();
    expect(createTerm).toHaveBeenCalledWith({ category: 'technology', label: 'POSTGRES' });
  });

  it('mantém o botão desabilitado sem nome e exibe a recusa da API', async () => {
    const user = userEvent.setup();
    vi.mocked(listTerms).mockResolvedValue([]);
    vi.mocked(createTerm).mockRejectedValue(new ApiError(422, 'O termo é inválido'));
    renderRoute('/dictionary', '/dictionary', <DictionaryView />);

    expect(await screen.findByRole('button', { name: 'Criar termo' })).toBeDisabled();
    await user.type(screen.getByLabelText(/Nome do termo/), 'x');
    await user.click(screen.getByRole('button', { name: 'Criar termo' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('O termo é inválido');
  });

  it('exibe o erro ao listar os termos', async () => {
    vi.mocked(listTerms).mockRejectedValue(new ApiError(503, 'Banco indisponível'));
    renderRoute('/dictionary', '/dictionary', <DictionaryView />);

    expect(await screen.findByRole('alert')).toHaveTextContent('Banco indisponível');
  });
});
