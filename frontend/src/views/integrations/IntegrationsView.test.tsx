import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { listComponents } from '../../services/components';
import { suggestTerms } from '../../services/dictionary';
import { ApiError } from '../../services/httpClient';
import { createIntegration, deleteIntegration, listIntegrations, updateIntegration } from '../../services/integrations';
import { getProduct } from '../../services/products';
import { getSystem } from '../../services/systems';
import { makeProduct } from '../../test/fixtures';
import { makeApplication, makeDatabase, makeIntegration, makeSystem } from '../../test/systemFixtures';
import { IntegrationsView } from './IntegrationsView';

vi.mock('../../services/integrations');
vi.mock('../../services/systems');
vi.mock('../../services/components');
vi.mock('../../services/products');
vi.mock('../../services/dictionary');

function renderView() {
  render(
    <MemoryRouter initialEntries={['/products/pcr/integrations']}>
      <Routes><Route path="/products/:name/integrations" element={<IntegrationsView />} /></Routes>
    </MemoryRouter>,
  );
}

beforeEach(() => {
  vi.mocked(getProduct).mockResolvedValue(makeProduct());
  vi.mocked(getSystem).mockResolvedValue(makeSystem());
  vi.mocked(listComponents).mockResolvedValue([makeApplication(), makeDatabase(), makeApplication({ name: 'fora-do-sistema' })]);
  vi.mocked(listIntegrations).mockResolvedValue([makeIntegration()]);
  vi.mocked(suggestTerms).mockResolvedValue([]);
});

const optionsOf = (select: HTMLElement) => within(select).getAllByRole('option').map((option) => option.textContent);

describe('IntegrationsView', () => {
  it('nomeia cada região da página de forma distinta', async () => {
    renderView();

    await screen.findByText('Grava as transações');
    const names = screen.getAllByRole('region').map((region) => region.getAttribute('aria-label') ?? region.getAttribute('aria-labelledby'));
    expect(new Set(names).size).toBe(names.length);
    expect(screen.getByRole('region', { name: 'Lista de integrações' })).toBeVisible();
  });

  it('lista as integrações do produto', async () => {
    renderView();

    const row = (await screen.findByText('Grava as transações')).closest('tr') as HTMLElement;
    expect(within(row).getByText('jdbc')).toBeVisible();
    expect(within(row).getByText('Síncrono')).toBeVisible();
    expect(within(row).getByText('write')).toBeVisible();
  });

  it('oferece como origem e destino só os componentes do sistema', async () => {
    renderView();

    const origin = await screen.findByRole('combobox', { name: /Origem/ });
    expect(optionsOf(origin)).toEqual(['Escolha a origem', 'connector-cd-plugin · Aplicação', 'db-firp-core · Banco de dados']);
    expect(optionsOf(screen.getByRole('combobox', { name: /Destino/ }))).not.toContain('fora-do-sistema');
  });

  it('cria uma integração com banco exigindo a permissão', async () => {
    vi.mocked(listIntegrations).mockResolvedValue([]);
    vi.mocked(createIntegration).mockResolvedValue(makeIntegration());
    const user = userEvent.setup();
    renderView();

    await user.selectOptions(await screen.findByRole('combobox', { name: /Origem/ }), 'connector-cd-plugin');
    expect(screen.queryByRole('combobox', { name: /Permissão/ })).not.toBeInTheDocument();
    await user.selectOptions(screen.getByRole('combobox', { name: /Destino/ }), 'db-firp-core');
    await user.selectOptions(screen.getByRole('combobox', { name: /Permissão/ }), 'write');
    expect(screen.getByRole('combobox', { name: 'Protocolo' })).toBeVisible();
    await user.click(screen.getByRole('button', { name: 'Criar integração' }));

    expect(createIntegration).toHaveBeenCalledWith(
      expect.objectContaining({ product: 'pcr', origin_id: 'connector-cd-plugin', destination_id: 'db-firp-core', mode: 'sync', protocol: undefined, permission: 'write' }),
    );
    expect(await screen.findByText('Grava as transações')).toBeVisible();
  });

  it('envia só os campos alterados na edição', async () => {
    vi.mocked(updateIntegration).mockResolvedValue(makeIntegration({ description: 'Consulta' }));
    const user = userEvent.setup();
    renderView();

    await user.click(await screen.findByRole('button', { name: 'Editar connector-cd-plugin → db-firp-core' }));
    const description = screen.getByRole('textbox', { name: 'Descrição' });
    await user.clear(description);
    await user.type(description, 'Consulta');
    await user.click(screen.getByRole('button', { name: 'Salvar alterações' }));

    expect(updateIntegration).toHaveBeenCalledWith('6763a1f0c2b4e91a5d0f1a20', { description: 'Consulta' });
    expect(await screen.findByText('Consulta')).toBeVisible();
  });

  it('exibe a recusa da API ao salvar', async () => {
    vi.mocked(listIntegrations).mockResolvedValue([]);
    vi.mocked(createIntegration).mockRejectedValue(new ApiError(409, 'Já existe uma integração de connector-cd-plugin para db-firp-core no produto pcr.', 'duplicate-integration'));
    const user = userEvent.setup();
    renderView();

    await user.selectOptions(await screen.findByRole('combobox', { name: /Origem/ }), 'connector-cd-plugin');
    await user.selectOptions(screen.getByRole('combobox', { name: /Destino/ }), 'db-firp-core');
    await user.click(screen.getByRole('button', { name: 'Criar integração' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('Já existe uma integração');
  });

  it('exclui a integração depois da confirmação', async () => {
    vi.mocked(deleteIntegration).mockResolvedValue(undefined);
    const user = userEvent.setup();
    renderView();

    await user.click(await screen.findByRole('button', { name: 'Excluir connector-cd-plugin → db-firp-core' }));
    await user.click(screen.getByRole('button', { name: /Confirmar exclusão/ }));

    expect(deleteIntegration).toHaveBeenCalledWith('6763a1f0c2b4e91a5d0f1a20');
    expect(await screen.findByText(/ainda não tem integrações/)).toBeVisible();
  });

  it('desiste da exclusão ao cancelar', async () => {
    const user = userEvent.setup();
    renderView();

    await user.click(await screen.findByRole('button', { name: 'Excluir connector-cd-plugin → db-firp-core' }));
    await user.click(screen.getByRole('button', { name: 'Cancelar' }));

    expect(deleteIntegration).not.toHaveBeenCalled();
    expect(screen.getByRole('button', { name: /Excluir/ })).toBeVisible();
  });

  it('exibe a recusa da exclusão', async () => {
    vi.mocked(deleteIntegration).mockRejectedValue(new ApiError(409, 'O produto pcr está desativado.', 'product-inactive'));
    const user = userEvent.setup();
    renderView();

    await user.click(await screen.findByRole('button', { name: /Excluir/ }));
    await user.click(screen.getByRole('button', { name: /Confirmar exclusão/ }));

    expect(await screen.findByRole('alert')).toHaveTextContent('O produto pcr está desativado.');
  });

  it('fica somente leitura com o produto desativado', async () => {
    vi.mocked(getProduct).mockResolvedValue(makeProduct({ active: false }));
    renderView();

    expect(await screen.findByText('Produto desativado.')).toBeVisible();
    expect(screen.queryByRole('form', { name: 'Nova integração' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /Editar|Excluir/ })).not.toBeInTheDocument();
  });

  it('orienta a montar o sistema quando ele não tem componentes', async () => {
    vi.mocked(getSystem).mockRejectedValue(new ApiError(404, 'Produto sem sistema.', 'system-not-found'));
    renderView();

    expect(await screen.findByRole('link', { name: 'sistema do produto' })).toHaveAttribute('href', '/products/pcr/system');
  });

  it('orienta a completar o sistema quando existe apenas um componente', async () => {
    vi.mocked(getSystem).mockResolvedValue({ product: 'pcr', components: [{ component: 'connector-cd-plugin' }] });
    vi.mocked(listIntegrations).mockResolvedValue([]);

    renderView();

    expect(await screen.findByText(/pelo menos dois componentes/)).toBeVisible();
    expect(screen.queryByRole('form', { name: 'Nova integração' })).not.toBeInTheDocument();
  });

  it('mostra o erro de carga com a opção de tentar novamente', async () => {
    vi.mocked(listIntegrations).mockRejectedValue(new ApiError(503, 'O banco do catálogo não respondeu.', 'database-unavailable'));
    renderView();

    expect(await screen.findByRole('alert')).toHaveTextContent('O banco do catálogo não respondeu.');
    expect(screen.getByRole('button', { name: 'Tentar novamente' })).toBeVisible();
  });
});
