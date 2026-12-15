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

    expect(await screen.findByRole('link', { name: /Pagamentos com Cartão pcr/ })).toHaveAttribute('href', '/products/pcr');
    expect(screen.getByRole('link', { name: 'Novo produto' })).toHaveAttribute('href', '/products/new');
  });

  it('oferece os três atalhos no produto certo, inclusive no desativado', async () => {
    vi.mocked(listProducts).mockResolvedValue([makeProduct(), makeProduct({ name: 'pix', active: false })]);

    renderRoute('/products', '/products', <ProductListView />);

    expect(await screen.findByRole('link', { name: 'Sistema de pix' })).toHaveAttribute('href', '/products/pix/system');
    expect(screen.getByRole('link', { name: 'Integrações de pcr' })).toHaveAttribute('href', '/products/pcr/integrations');
    expect(screen.getByRole('link', { name: 'Desenho C4 de pix' })).toHaveAttribute('href', '/products/pix/diagram');
    expect(screen.getByText('Desativado')).toBeVisible();
  });

  it('filtra a lista e restaura o resultado sem nova consulta', async () => {
    const user = userEvent.setup();
    vi.mocked(listProducts).mockResolvedValue([makeProduct()]);
    renderRoute('/products', '/products', <ProductListView />);

    vi.mocked(listProducts).mockClear();
    await user.type(screen.getByRole('searchbox', { name: 'Filtrar produtos' }), 'xyz');
    expect(await screen.findByText('Nenhum produto corresponde ao filtro.')).toBeVisible();
    await user.click(screen.getByRole('button', { name: 'Limpar filtro' }));

    expect(listProducts).not.toHaveBeenCalled();
    expect(screen.getByRole('status')).toHaveTextContent('1 produto');
    expect(screen.getByRole('link', { name: 'Sistema de pcr' })).toBeVisible();
  });

  it('permite abrir sistemas pelo guia usando o teclado', async () => {
    const user = userEvent.setup();
    vi.mocked(listProducts).mockResolvedValue([]);
    renderRoute('/products', '/products', <ProductListView />);

    const link = await screen.findByRole('link', { name: /Sistema. Associe os componentes/ });
    link.focus();
    await user.keyboard('{Enter}');

    expect(screen.getByTestId('location')).toHaveTextContent('/systems');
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
