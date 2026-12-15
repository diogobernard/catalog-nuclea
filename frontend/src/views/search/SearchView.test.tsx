import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes, useLocation } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { ApiError } from '../../services/httpClient';
import { listProducts } from '../../services/products';
import { searchCatalog } from '../../services/search';
import { makeProduct } from '../../test/fixtures';
import { SearchView } from './SearchView';

vi.mock('../../services/search');
vi.mock('../../services/products');

function CurrentQuery() {
  return <p data-testid="query">{useLocation().search}</p>;
}

function renderAt(url: string) {
  render(
    <MemoryRouter initialEntries={[url]}>
      <Routes><Route path="/search" element={<><SearchView /><CurrentQuery /></>} /></Routes>
    </MemoryRouter>,
  );
}

const atlante = { items: [{ product: 'pcr', component: 'connector-cd-plugin', type: 'application' as const, technologies: [{ name: 'atlante', version: '1', source: 'product' as const }] }] };
const jboss = { items: [{ product: 'sgr', component: 'atl.client.batch.01', type: 'application' as const, technologies: [{ name: 'jboss', version: '8', source: 'component' as const }] }] };

beforeEach(() => {
  vi.mocked(listProducts).mockResolvedValue([makeProduct()]);
  vi.mocked(searchCatalog).mockResolvedValue({});
});

describe('SearchView', () => {
  it('busca com os filtros da query string', async () => {
    vi.mocked(searchCatalog).mockResolvedValue(atlante);
    renderAt('/search?technology=atlante&version=1&include_inactive=true');

    expect(await screen.findByText('connector-cd-plugin')).toBeVisible();
    expect(searchCatalog).toHaveBeenCalledWith({ technology: 'atlante', version: '1', include_inactive: true }, 1);
    expect(screen.getByRole('textbox', { name: /Tecnologia/ })).toHaveValue('atlante');
    expect(screen.getByRole('checkbox', { name: 'Incluir produtos desativados' })).toBeChecked();
  });

  it('grava os filtros na query string ao buscar', async () => {
    const user = userEvent.setup();
    renderAt('/search');

    await user.selectOptions(await screen.findByRole('combobox', { name: 'Produto' }), 'pcr');
    await user.type(screen.getByRole('textbox', { name: /Tecnologia/ }), 'atlante');
    await user.type(screen.getByRole('textbox', { name: /Versão/ }), '1');
    await user.click(screen.getByRole('button', { name: 'Buscar' }));

    expect(screen.getByTestId('query')).toHaveTextContent('?product=pcr&technology=atlante&version=1');
    expect(searchCatalog).toHaveBeenLastCalledWith({ product: 'pcr', technology: 'atlante', version: '1', include_inactive: false }, 1);
  });

  it('indica a versão escolhida no produto', async () => {
    vi.mocked(searchCatalog).mockResolvedValue(atlante);
    renderAt('/search?technology=atlante');

    const row = (await screen.findByText('connector-cd-plugin')).closest('tr') as HTMLElement;
    expect(within(row).getByRole('link', { name: 'pcr' })).toHaveAttribute('href', '/products/pcr');
    expect(within(row).getByText('escolhida no produto')).toBeVisible();
    expect(within(row).getByText('atlante')).toBeVisible();
  });

  it('indica a versão fixa no componente', async () => {
    vi.mocked(searchCatalog).mockResolvedValue(jboss);
    renderAt('/search?technology=jboss');

    expect(await screen.findByText('fixa no componente')).toBeVisible();
  });

  it('avisa quando um item variável ainda não tem versão escolhida', async () => {
    vi.mocked(searchCatalog).mockResolvedValue({ items: [{ component: 'connector-cd-plugin', type: 'application', technologies: [{ name: 'atlante', source: 'product' }] }] });
    renderAt('/search?technology=atlante');

    expect(await screen.findByText('sem versão escolhida')).toBeVisible();
  });

  it('mostra o estado vazio quando nada corresponde', async () => {
    renderAt('/search?technology=cobol');

    expect(await screen.findByText(/Nenhum resultado para estes filtros/)).toBeVisible();
    expect(screen.getByRole('status')).toHaveTextContent('0 resultados');
  });

  it('mantém filtros ao avançar e voltar', async () => {
    const user = userEvent.setup();
    vi.mocked(searchCatalog).mockResolvedValueOnce({ ...atlante, has_next: true }).mockResolvedValueOnce(jboss);
    renderAt('/search?include_inactive=true');
    await user.click(await screen.findByRole('button', { name: 'Próxima' }));
    expect(await screen.findByText('Página 2')).toBeVisible();
    expect(searchCatalog).toHaveBeenLastCalledWith({ include_inactive: true }, 2);
    await user.click(screen.getByRole('button', { name: 'Anterior' }));
    expect(screen.getByTestId('query')).toHaveTextContent('?include_inactive=true');
  });

  it('limpa os filtros', async () => {
    const user = userEvent.setup();
    renderAt('/search?technology=cobol');

    await user.click(await screen.findByRole('button', { name: 'Limpar filtros' }));

    expect(screen.getByTestId('query')).toHaveTextContent('');
  });

  it('mostra a recusa da API', async () => {
    vi.mocked(searchCatalog).mockRejectedValue(new ApiError(400, 'Informe a tecnologia para filtrar por versão.', 'invalid-request'));
    renderAt('/search?version=1');

    expect(await screen.findByRole('alert')).toHaveTextContent('Informe a tecnologia para filtrar por versão.');
  });
});
