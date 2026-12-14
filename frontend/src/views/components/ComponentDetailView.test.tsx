import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { deleteComponent, getComponent, getUsages } from '../../services/components';
import { suggestTerms } from '../../services/dictionary';
import { ApiError } from '../../services/httpClient';
import { makeComponent } from '../../test/fixtures';
import { renderRoute } from '../../test/renderView';
import { ComponentDetailView } from './ComponentDetailView';

vi.mock('../../services/components');
vi.mock('../../services/dictionary');

const USAGES = {
  component: 'connector-cd-plugin',
  products: [{ name: 'pcr', label: 'Pagamentos com Cartão', active: true }],
  integrations: [{ id: 'pcr:a:b', product: 'pcr', origin_id: 'connector-cd-plugin', destination_id: 'db-firp-core' }],
};

function renderDetail(): void {
  renderRoute('/components/connector-cd-plugin', '/components/:name', <ComponentDetailView />);
}

describe('ComponentDetailView — usos e exclusão', () => {
  beforeEach(() => {
    vi.mocked(suggestTerms).mockResolvedValue([]);
    vi.mocked(getComponent).mockResolvedValue(makeComponent());
    vi.mocked(getUsages).mockResolvedValue({ component: 'connector-cd-plugin' });
  });

  it('mostra os produtos e as integrações que usam o componente', async () => {
    vi.mocked(getUsages).mockResolvedValue(USAGES);
    renderDetail();

    expect(await screen.findByRole('link', { name: 'Pagamentos com Cartão' })).toHaveAttribute('href', '/products/pcr');
    expect(screen.getByText('db-firp-core')).toBeVisible();
  });

  it('avisa quando nenhum produto nem integração usa o componente', async () => {
    renderDetail();

    expect(await screen.findByText(/Nenhum produto nem integração usa/)).toBeVisible();
  });

  it('mostra produtos e integrações quando a exclusão é recusada', async () => {
    const user = userEvent.setup();
    const refusal = new ApiError(409, 'O componente está em uso', 'component-in-use', { usages: USAGES });
    vi.mocked(deleteComponent).mockRejectedValue(refusal);
    renderDetail();

    await user.click(await screen.findByRole('button', { name: 'Excluir componente' }));
    await user.click(screen.getByRole('button', { name: 'Confirmar exclusão' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('O componente está em uso');
    expect(screen.getByRole('link', { name: 'Pagamentos com Cartão' })).toBeVisible();
    expect(screen.getByText('db-firp-core')).toBeVisible();
  });

  it('volta para a lista depois de excluir o componente', async () => {
    const user = userEvent.setup();
    vi.mocked(deleteComponent).mockResolvedValue(undefined);
    renderDetail();

    await user.click(await screen.findByRole('button', { name: 'Excluir componente' }));
    await user.click(screen.getByRole('button', { name: 'Confirmar exclusão' }));

    await waitFor(() => expect(screen.getByTestId('location')).toHaveTextContent('/components'));
    expect(deleteComponent).toHaveBeenCalledWith('connector-cd-plugin');
  });

  it('exibe o erro quando o componente não carrega', async () => {
    vi.mocked(getComponent).mockRejectedValue(new ApiError(404, 'O componente não existe'));
    renderDetail();

    expect(await screen.findByRole('alert')).toHaveTextContent('O componente não existe');
  });
});
