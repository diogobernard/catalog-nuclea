import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import { ApiError } from '../../services/httpClient';
import { suggestTerms } from '../../services/dictionary';
import { createProduct } from '../../services/products';
import { makeProduct, makeSuggestion } from '../../test/fixtures';
import { renderRoute } from '../../test/renderView';
import { ProductFormView } from './ProductFormView';

vi.mock('../../services/products');
vi.mock('../../services/dictionary');

async function fillForm(user: ReturnType<typeof userEvent.setup>): Promise<void> {
  vi.mocked(suggestTerms).mockResolvedValue([makeSuggestion({ key: 'pagamentos', label: 'Pagamentos', category: 'segmentation' })]);
  await user.type(screen.getByLabelText(/Sigla/), 'pcr');
  await user.type(screen.getByLabelText(/Rótulo/), 'Pagamentos com Cartão');
  await user.type(screen.getByRole('combobox', { name: /^Segmentação/ }), 'pagamentos');
  await user.type(screen.getByRole('combobox', { name: /^Subsegmentação/ }), 'cartoes');
}

describe('ProductFormView', () => {
  it('substitui espaços na sigla ao mudar o foco', async () => {
    const user = userEvent.setup();
    renderRoute('/products/new', '/products/new', <ProductFormView />);
    const field = screen.getByLabelText(/Sigla/);
    await user.type(field, 'pcr  01');
    await user.tab();
    expect(field).toHaveValue('pcr-01');
  });

  it('envia o produto preenchido e navega para o produto criado', async () => {
    const user = userEvent.setup();
    vi.mocked(createProduct).mockResolvedValue(makeProduct());
    renderRoute('/products/new', '/products/new', <ProductFormView />);

    await fillForm(user);
    await user.click(screen.getByRole('button', { name: 'Criar produto' }));

    await waitFor(() => expect(screen.getByTestId('location')).toHaveTextContent('/products/pcr'));
    expect(createProduct).toHaveBeenCalledWith({
      name: 'pcr',
      label: 'Pagamentos com Cartão',
      segmentation: 'pagamentos',
      sub_segmentation: 'cartoes',
    });
  });

  it('exibe o detalhe de um 409 e permanece no formulário', async () => {
    const user = userEvent.setup();
    vi.mocked(createProduct).mockRejectedValue(new ApiError(409, 'O produto pcr já existe', 'product-name-in-use'));
    renderRoute('/products/new', '/products/new', <ProductFormView />);

    await fillForm(user);
    await user.click(screen.getByRole('button', { name: 'Criar produto' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('O produto pcr já existe');
    expect(screen.getByRole('heading', { name: 'Novo produto' })).toBeVisible();
  });
});
