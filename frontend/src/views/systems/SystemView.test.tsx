import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { listComponents } from '../../services/components';
import { ApiError } from '../../services/httpClient';
import { getProduct } from '../../services/products';
import { createSystem, getSystem, updateSystem } from '../../services/systems';
import { makeProduct } from '../../test/fixtures';
import { makeApplication, makeDatabase, makeSystem } from '../../test/systemFixtures';
import { SystemView } from './SystemView';

vi.mock('../../services/systems');
vi.mock('../../services/components');
vi.mock('../../services/products');

const ATLANTE = 'atlante em connector-cd-plugin';

function renderView() {
  render(
    <MemoryRouter initialEntries={['/products/pcr/system']}>
      <Routes><Route path="/products/:name/system" element={<SystemView />} /></Routes>
    </MemoryRouter>,
  );
}

beforeEach(() => {
  vi.mocked(getProduct).mockResolvedValue(makeProduct());
  vi.mocked(listComponents).mockResolvedValue([makeApplication(), makeDatabase()]);
  vi.mocked(getSystem).mockResolvedValue(makeSystem());
});

describe('SystemView', () => {
  it('mostra todos os componentes do sistema com a versão no produto', async () => {
    renderView();

    expect(await screen.findByText('connector-cd-plugin')).toBeVisible();
    expect(screen.getByText('db-firp-core')).toBeVisible();
    expect(screen.getByRole('textbox', { name: 'Versão de connector-cd-plugin no produto' })).toHaveValue('3');
  });

  it('restringe a escolha às versões disponíveis', async () => {
    renderView();

    const select = await screen.findByRole('combobox', { name: ATLANTE });

    expect(within(select).getAllByRole('option').map((option) => option.textContent)).toEqual(['Escolha a versão', '1', '2', '3']);
    expect(select).toHaveValue('2');
  });

  it('envia o PATCH com a lista completa, inclusive os componentes não alterados', async () => {
    vi.mocked(updateSystem).mockResolvedValue(makeSystem());
    const user = userEvent.setup();
    renderView();

    await user.selectOptions(await screen.findByRole('combobox', { name: ATLANTE }), '1');
    await user.click(screen.getByRole('button', { name: 'Salvar sistema' }));

    expect(updateSystem).toHaveBeenCalledWith('pcr', {
      components: [
        { component: 'connector-cd-plugin', version: '3', stack: [{ name: 'atlante', version: '1' }] },
        { component: 'db-firp-core' },
      ],
    });
    expect(await screen.findByText('Sistema salvo.')).toBeVisible();
  });

  it('só habilita o salvamento quando a lista muda', async () => {
    renderView();

    expect(await screen.findByRole('button', { name: 'Salvar sistema' })).toBeDisabled();
  });

  it('marca o campo pendente quando a API recusa com missing-version-choice', async () => {
    const pending = [{ component: 'connector-cd-plugin', technology: 'atlante', available_versions: ['1', '2', '3'] }];
    vi.mocked(updateSystem).mockRejectedValue(new ApiError(422, 'Escolha a versão do atlante.', 'missing-version-choice', { pending }));
    const user = userEvent.setup();
    renderView();

    const select = await screen.findByRole('combobox', { name: ATLANTE });
    await user.selectOptions(select, '');
    await user.click(screen.getByRole('button', { name: 'Salvar sistema' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('Escolha a versão do atlante.');
    expect(select).toHaveAttribute('aria-invalid', 'true');
    expect(select).toHaveAccessibleDescription(/Disponíveis: 1, 2, 3/);
  });

  it('mostra as versões disponíveis quando a API recusa com version-not-available', async () => {
    const extensions = { component: 'connector-cd-plugin', technology: 'atlante', version: '2', available_versions: ['1', '3'] };
    vi.mocked(updateSystem).mockRejectedValue(new ApiError(422, 'A versão 2 do atlante não está entre as disponíveis.', 'version-not-available', extensions));
    const user = userEvent.setup();
    renderView();

    await user.type(await screen.findByRole('textbox', { name: 'Versão de connector-cd-plugin no produto' }), '1');
    await user.click(screen.getByRole('button', { name: 'Salvar sistema' }));

    expect(await screen.findByRole('combobox', { name: ATLANTE })).toHaveAccessibleDescription('A versão 2 não está entre as disponíveis: 1, 3.');
  });

  it('destaca a pendência deixada pela edição de um componente', async () => {
    const pending = [{ component: 'connector-cd-plugin', technology: 'atlante', available_versions: ['1', '2', '3'] }];
    vi.mocked(getSystem).mockResolvedValue(makeSystem({ components: [{ component: 'connector-cd-plugin' }], pending_choices: pending }));
    renderView();

    expect(await screen.findByRole('combobox', { name: ATLANTE })).toHaveAttribute('aria-invalid', 'true');
    expect(screen.getByText('1 escolha de versão pendente.')).toBeVisible();
  });

  it('fica somente leitura com o produto desativado', async () => {
    vi.mocked(getProduct).mockResolvedValue(makeProduct({ active: false }));
    renderView();

    expect(await screen.findByText('Produto desativado.')).toBeVisible();
    expect(screen.getByRole('combobox', { name: ATLANTE })).toBeDisabled();
    expect(screen.queryByRole('button', { name: 'Salvar sistema' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /Remover/ })).not.toBeInTheDocument();
  });

  it('cria o sistema com POST quando o produto ainda não tem um', async () => {
    vi.mocked(getSystem).mockRejectedValue(new ApiError(404, 'Produto sem sistema.', 'system-not-found'));
    vi.mocked(createSystem).mockResolvedValue({ product: 'pcr', components: [{ component: 'db-firp-core' }] });
    const user = userEvent.setup();
    renderView();

    await user.selectOptions(await screen.findByRole('combobox', { name: 'Adicionar componente' }), 'db-firp-core');
    await user.click(screen.getByRole('button', { name: 'Adicionar' }));
    await user.click(screen.getByRole('button', { name: 'Criar sistema' }));

    expect(createSystem).toHaveBeenCalledWith({ product: 'pcr', components: [{ component: 'db-firp-core' }] });
  });

  it('retira um componente da lista e envia a lista sem ele', async () => {
    vi.mocked(updateSystem).mockResolvedValue(makeSystem());
    const user = userEvent.setup();
    renderView();

    await user.click(await screen.findByRole('button', { name: 'Remover db-firp-core' }));
    await user.click(screen.getByRole('button', { name: 'Salvar sistema' }));

    expect(updateSystem).toHaveBeenCalledWith('pcr', { components: [makeSystem().components?.[0]] });
  });

  it('mostra o erro de carga com a opção de tentar novamente', async () => {
    vi.mocked(getProduct).mockRejectedValue(new ApiError(404, 'O produto pcr não existe.', 'product-not-found'));
    renderView();

    expect(await screen.findByRole('alert')).toHaveTextContent('O produto pcr não existe.');
    expect(screen.getByRole('button', { name: 'Tentar novamente' })).toBeVisible();
  });
});
