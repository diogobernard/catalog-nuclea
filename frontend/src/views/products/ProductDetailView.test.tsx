import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { ApiError } from '../../services/httpClient';
import { suggestTerms } from '../../services/dictionary';
import { getProduct, updateProduct } from '../../services/products';
import { makeProduct } from '../../test/fixtures';
import { renderRoute } from '../../test/renderView';
import { ProductDetailView } from './ProductDetailView';

vi.mock('../../services/products');
vi.mock('../../services/dictionary');

function renderDetail(): void {
  renderRoute('/products/pcr', '/products/:name', <ProductDetailView />);
}

describe('ProductDetailView', () => {
  beforeEach(() => {
    vi.mocked(suggestTerms).mockResolvedValue([]);
  });

  it('envia só o rótulo alterado no PATCH', async () => {
    const user = userEvent.setup();
    vi.mocked(getProduct).mockResolvedValue(makeProduct());
    vi.mocked(updateProduct).mockResolvedValue(makeProduct({ label: 'Cartões' }));
    renderDetail();

    const label = await screen.findByLabelText(/Rótulo/);
    await user.clear(label);
    await user.type(label, 'Cartões');
    await user.click(screen.getByRole('button', { name: 'Salvar alterações' }));

    expect(await screen.findByText('Alterações salvas.')).toBeVisible();
    expect(updateProduct).toHaveBeenCalledWith('pcr', { label: 'Cartões' });
  });

  it('mantém o salvamento desabilitado sem alterações', async () => {
    vi.mocked(getProduct).mockResolvedValue(makeProduct());
    renderDetail();

    expect(await screen.findByRole('button', { name: 'Salvar alterações' })).toBeDisabled();
  });

  it('pede confirmação ao desativar e mostra o produto como desativado', async () => {
    const user = userEvent.setup();
    vi.mocked(getProduct).mockResolvedValue(makeProduct());
    vi.mocked(updateProduct).mockResolvedValue(makeProduct({ active: false }));
    renderDetail();

    await user.click(await screen.findByRole('button', { name: 'Desativar produto' }));
    expect(updateProduct).not.toHaveBeenCalled();
    await user.click(screen.getByRole('button', { name: 'Confirmar desativação' }));

    expect(await screen.findByText('Produto desativado.')).toBeVisible();
    expect(updateProduct).toHaveBeenCalledWith('pcr', { active: false });
    expect(screen.getByRole('button', { name: 'Reativar produto' })).toBeVisible();
  });

  it('cancela a desativação sem chamar a API', async () => {
    const user = userEvent.setup();
    vi.mocked(getProduct).mockResolvedValue(makeProduct());
    renderDetail();

    await user.click(await screen.findByRole('button', { name: 'Desativar produto' }));
    await user.click(screen.getByRole('button', { name: 'Cancelar' }));

    expect(screen.getByRole('button', { name: 'Desativar produto' })).toBeVisible();
    expect(updateProduct).not.toHaveBeenCalled();
  });

  it('reativa um produto desativado', async () => {
    const user = userEvent.setup();
    vi.mocked(getProduct).mockResolvedValue(makeProduct({ active: false }));
    vi.mocked(updateProduct).mockResolvedValue(makeProduct());
    renderDetail();

    await user.click(await screen.findByRole('button', { name: 'Reativar produto' }));

    await waitFor(() => expect(screen.queryByText('Produto desativado.')).not.toBeInTheDocument());
    expect(updateProduct).toHaveBeenCalledWith('pcr', { active: true });
  });

  it('exibe o erro da API ao falhar a alteração', async () => {
    const user = userEvent.setup();
    vi.mocked(getProduct).mockResolvedValue(makeProduct());
    vi.mocked(updateProduct).mockRejectedValue(new ApiError(503, 'Banco indisponível no momento'));
    renderDetail();

    await user.click(await screen.findByRole('button', { name: 'Desativar produto' }));
    await user.click(screen.getByRole('button', { name: 'Confirmar desativação' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('Banco indisponível no momento');
  });

  it('oferece nova tentativa quando o produto não carrega', async () => {
    const user = userEvent.setup();
    vi.mocked(getProduct).mockRejectedValueOnce(new ApiError(404, 'O produto pcr não existe'));
    vi.mocked(getProduct).mockResolvedValue(makeProduct());
    renderDetail();

    expect(await screen.findByRole('alert')).toHaveTextContent('O produto pcr não existe');
    await user.click(screen.getByRole('button', { name: 'Tentar novamente' }));

    expect(await screen.findByLabelText(/Rótulo/)).toHaveValue('Pagamentos com Cartão');
    expect(screen.getByRole('link', { name: 'Desenho C4' })).toHaveAttribute('href', '/products/pcr/diagram');
  });
});
