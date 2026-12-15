import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import * as download from '../../c4/download';
import { ApiError } from '../../services/httpClient';
import * as graphService from '../../services/graph';
import { makeProduct, makeProductGraph } from '../../test/fixtures';
import { DiagramView } from './DiagramView';

vi.mock('../../services/graph');
vi.mock('../../c4/exportImage', () => ({ exportPng: vi.fn().mockResolvedValue('data:image/png;base64,iVBORw=='), exportSvg: vi.fn().mockRejectedValue(new Error('falha ao gerar')) }));
vi.mock('./DiagramCanvas', () => ({
  DiagramCanvas: ({ canvasRef }: { canvasRef: React.Ref<HTMLDivElement> }) => (
    <div ref={canvasRef}><div className="react-flow__viewport" /></div>
  ),
}));

function renderView() {
  render(
    <MemoryRouter initialEntries={['/products/pcr/diagram']}>
      <Routes><Route path="/products/:name/diagram" element={<DiagramView />} /></Routes>
    </MemoryRouter>,
  );
}

describe('DiagramView', () => {
  beforeEach(() => {
    vi.mocked(graphService.getProductGraph).mockResolvedValue(makeProductGraph());
  });

  it('lista componentes e integrações na alternativa textual', async () => {
    renderView();

    const components = await screen.findByRole('region', { name: 'Componentes do desenho' });
    const integrations = screen.getByRole('region', { name: 'Integrações do desenho' });
    expect(within(components).getByRole('link', { name: 'db-firp-core' })).toHaveAttribute('href', '/components/db-firp-core');
    expect(within(components).getByText('Banco de dados')).toBeVisible();
    expect(within(integrations).getByText('Solicita')).toBeVisible();
    expect(within(integrations).getAllByText('amqp')).toHaveLength(2);
  });

  it('avisa que o produto está desativado', async () => {
    vi.mocked(graphService.getProductGraph).mockResolvedValue(makeProductGraph({ product: makeProduct({ active: false }) }));

    renderView();

    expect(await screen.findByText('Produto desativado.')).toBeVisible();
  });

  it('mostra a fronteira e a mensagem de um produto sem componentes', async () => {
    vi.mocked(graphService.getProductGraph).mockResolvedValue({ product: makeProduct() });

    renderView();

    expect(await screen.findByText('Este produto ainda não tem componentes')).toBeVisible();
    expect(screen.getByRole('link', { name: 'Montar sistema' })).toHaveAttribute('href', '/products/pcr/system');
    expect(screen.getByText('Nenhuma integração cadastrada neste produto.')).toBeVisible();
  });

  it('exibe a recusa da API quando o produto não existe', async () => {
    vi.mocked(graphService.getProductGraph).mockRejectedValue(new ApiError(404, 'O produto pcr não existe.'));

    renderView();

    expect(await screen.findByRole('alert')).toHaveTextContent('O produto pcr não existe.');
  });

  it('exporta cada formato de texto com o nome de arquivo do produto', async () => {
    const downloadBlob = vi.spyOn(download, 'downloadBlob').mockImplementation(() => undefined);
    const user = userEvent.setup();
    renderView();
    await screen.findByRole('button', { name: 'Exportar' });

    for (const label of ['Mermaid C4', 'Mermaid flowchart', 'XML do draw.io', 'JSON do grafo', 'Structurizr DSL', 'C4-PlantUML', 'PNG']) {
      await user.click(screen.getByRole('button', { name: 'Exportar' }));
      await user.click(screen.getByRole('button', { name: label }));
    }

    await vi.waitFor(() => expect(downloadBlob).toHaveBeenCalledTimes(7));
    expect(downloadBlob.mock.calls.map(([name]) => name)).toEqual([
      'pcr-c4.mmd', 'pcr-flowchart.mmd', 'pcr-c4.drawio', 'pcr-graph.json', 'pcr-c4.dsl', 'pcr-c4.puml', 'pcr-c4.png',
    ]);
  });

  it('informa a falha quando a exportação de imagem não funciona', async () => {
    const user = userEvent.setup();
    renderView();
    await user.click(await screen.findByRole('button', { name: 'Exportar' }));

    await user.click(screen.getByRole('button', { name: 'SVG' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('Não foi possível exportar em SVG: falha ao gerar');
  });

  it('fecha o menu de exportação com Escape', async () => {
    const user = userEvent.setup();
    renderView();
    await user.click(await screen.findByRole('button', { name: 'Exportar' }));

    await user.keyboard('{Escape}');

    expect(screen.queryByRole('list', { name: 'Formatos de exportação' })).toBeNull();
  });
});
