import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { makeProduct } from './test/fixtures';
import { MemoryRouter } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { App } from './App';
import { listProducts } from './services/products';
import { searchCatalog } from './services/search';

vi.mock('./services/products');
vi.mock('./services/search');

function renderAt(path: string) {
  render(
    <MemoryRouter initialEntries={[path]}>
      <App />
    </MemoryRouter>,
  );
}

vi.mock('./views/diagram/DiagramView', () => ({ DiagramView: () => <h1>Desenho simulado</h1> }));

describe('App', () => {
  beforeEach(() => {
    vi.mocked(listProducts).mockResolvedValue([]);
    vi.mocked(searchCatalog).mockResolvedValue({});
  });

  it('carrega o desenho do produto sob demanda na rota do link direto', async () => {
    renderAt('/products/pcr/diagram');

    expect(await screen.findByRole('heading', { name: 'Desenho simulado' })).toBeVisible();
  });

  it('expõe os cadastros, a arquitetura e a busca no menu principal', () => {
    renderAt('/products');

    const menu = within(screen.getByRole('navigation', { name: 'Principal' }));
    const links = menu.getAllByRole('link').map((link) => link.textContent);
    expect(links).toEqual(['Produtos', 'Componentes', 'Dicionário', 'Sistemas', 'Integrações', 'Desenho C4', 'Busca']);
  });

  it.each([
    ['Sistemas', 'system'],
    ['Integrações', 'integrations'],
    ['Desenho C4', 'diagram'],
  ])('abre %s pelo menu e permite escolher o produto', async (title, path) => {
    const user = userEvent.setup();
    vi.mocked(listProducts).mockResolvedValue([makeProduct()]);
    renderAt('/products');

    await user.click(screen.getByRole('button', { name: 'Menu' }));
    const menu = within(screen.getByRole('navigation', { name: 'Principal' }));
    await user.click(menu.getByRole('link', { name: title }));

    expect(screen.getByRole('heading', { name: title })).toBeVisible();
    expect(screen.getByRole('button', { name: 'Menu' })).toHaveAttribute('aria-expanded', 'false');
    expect(await screen.findByRole('link', { name: /Pagamentos com Cartão/ })).toHaveAttribute('href', `/products/pcr/${path}`);
  });

  it('marca o destino atual na navegação', () => {
    renderAt('/search');

    expect(screen.getByRole('link', { name: 'Busca' })).toHaveAttribute('aria-current', 'page');
    expect(screen.getByRole('link', { name: 'Produtos' })).not.toHaveAttribute('aria-current');
  });

  it('redireciona a raiz para /products', () => {
    renderAt('/');

    expect(screen.getByRole('link', { name: 'Produtos' })).toHaveAttribute('aria-current', 'page');
  });

  it('mostra a página não encontrada para uma rota desconhecida', () => {
    renderAt('/inexistente');

    expect(screen.getByRole('heading', { name: 'Página não encontrada' })).toBeVisible();
  });

  it('oferece o atalho para o conteúdo principal', () => {
    renderAt('/products');

    expect(screen.getByRole('link', { name: 'Ir para o conteúdo' })).toHaveAttribute('href', '#conteudo');
    expect(screen.getByRole('main')).toHaveAttribute('id', 'conteudo');
  });

  it('registra a rota da busca', async () => {
    renderAt('/search');

    expect(await screen.findByRole('heading', { name: 'Busca' })).toBeVisible();
  });
});
