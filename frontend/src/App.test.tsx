import { render, screen } from '@testing-library/react';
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

describe('App', () => {
  beforeEach(() => {
    vi.mocked(listProducts).mockResolvedValue([]);
    vi.mocked(searchCatalog).mockResolvedValue({});
  });

  it('mostra a navegação principal com os quatro destinos', () => {
    renderAt('/products');

    const links = screen.getAllByRole('link').filter((link) => link.closest('nav'));
    expect(links.map((link) => link.textContent)).toEqual(['Produtos', 'Componentes', 'Dicionário', 'Busca']);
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
