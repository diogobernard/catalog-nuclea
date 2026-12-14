import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import { ApiError } from '../../services/httpClient';
import { listProducts } from '../../services/products';
import { makeProduct } from '../../test/fixtures';
import { renderRoute } from '../../test/renderView';
import { ProductListView } from './ProductListView';

vi.mock('../../services/products');

describe('ProductListView', () => {
  it('lista os produtos com link para o detalhe e botão de novo produto', async () => {
    vi.mocked(listProducts).mockResolvedValue([makeProduct()]);
    renderRoute('/products', '/products', <ProductListView />);

    expect(await screen.findByRole('link', { name: 'pcr' })).toHaveAttribute('href', '/products/pcr');
    expect(screen.getByRole('link', { name: 'Novo produto' })).toHaveAttribute('href', '/products/new');
  });

  it('recarrega a lista incluindo os desativados', async () => {
    const user = userEvent.setup();
    vi.mocked(listProducts).mockResolvedValue([makeProduct()]);
    renderRoute('/products', '/products', <ProductListView />);

    await user.click(await screen.findByRole('checkbox', { name: 'Incluir desativados' }));

    expect(listProducts).toHaveBeenLastCalledWith(true);
  });

  it('orienta o cadastro quando não há produtos', async () => {
    vi.mocked(listProducts).mockResolvedValue([]);
    renderRoute('/products', '/products', <ProductListView />);

    expect(await screen.findByText(/Nenhum produto encontrado/)).toBeVisible();
  });

  it('exibe o erro da API', async () => {
    vi.mocked(listProducts).mockRejectedValue(new ApiError(503, 'Banco indisponível'));
    renderRoute('/products', '/products', <ProductListView />);

    expect(await screen.findByRole('alert')).toHaveTextContent('Banco indisponível');
  });
});
