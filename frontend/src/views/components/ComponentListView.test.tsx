import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import { listComponents } from '../../services/components';
import { makeComponent } from '../../test/fixtures';
import { renderRoute } from '../../test/renderView';
import { ComponentListView } from './ComponentListView';

vi.mock('../../services/components');

describe('ComponentListView', () => {
  it('lista os componentes com link para o detalhe', async () => {
    vi.mocked(listComponents).mockResolvedValue([makeComponent()]);
    renderRoute('/components', '/components', <ComponentListView />);

    expect(await screen.findByRole('link', { name: 'connector-cd-plugin' })).toHaveAttribute('href', '/components/connector-cd-plugin');
    expect(screen.getByRole('cell', { name: 'java 8' })).toBeVisible();
    expect(screen.getByRole('link', { name: 'Novo componente' })).toHaveAttribute('href', '/components/new');
  });

  it('filtra pelo tipo escolhido e volta a todos os tipos', async () => {
    const user = userEvent.setup();
    vi.mocked(listComponents).mockResolvedValue([]);
    renderRoute('/components', '/components', <ComponentListView />);

    await user.selectOptions(await screen.findByLabelText('Filtrar por tipo'), 'database');
    expect(listComponents).toHaveBeenLastCalledWith('database');
    await user.selectOptions(screen.getByLabelText('Filtrar por tipo'), '');

    expect(listComponents).toHaveBeenLastCalledWith(undefined);
    expect(await screen.findByText(/Nenhum componente encontrado/)).toBeVisible();
  });
});
