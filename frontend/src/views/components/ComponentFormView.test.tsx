import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { createComponent, getComponent, getUsages, updateComponent } from '../../services/components';
import { suggestTerms } from '../../services/dictionary';
import { ApiError } from '../../services/httpClient';
import { makeComponent } from '../../test/fixtures';
import { renderRoute } from '../../test/renderView';
import { ComponentDetailView } from './ComponentDetailView';
import { ComponentFormView } from './ComponentFormView';

vi.mock('../../services/components');
vi.mock('../../services/dictionary');

type User = ReturnType<typeof userEvent.setup>;

async function fillApplication(user: User): Promise<void> {
  await user.type(screen.getByLabelText(/^Nome/), 'connector cd plugin');
  await user.type(screen.getByRole('combobox', { name: 'Linguagem' }), 'java');
  await user.type(screen.getByLabelText('Versão da linguagem'), '8');
  await user.click(screen.getByRole('button', { name: 'Adicionar tecnologia' }));
  await user.click(screen.getByRole('button', { name: 'Adicionar tecnologia' }));
}

async function fillStack(user: User): Promise<void> {
  await user.type(screen.getByRole('combobox', { name: 'Tecnologia 1' }), 'jboss');
  await user.type(screen.getByLabelText('Versão 1'), '8');
  await user.type(screen.getByRole('combobox', { name: 'Tecnologia 2' }), 'atlante');
  await user.selectOptions(screen.getByLabelText('Forma da versão 2'), 'variable');
  await user.type(screen.getByLabelText('Versões disponíveis 2'), '1, 2, 3');
}

describe('ComponentFormView', () => {
  beforeEach(() => {
    vi.mocked(suggestTerms).mockResolvedValue([]);
  });

  it('associa o exemplo e os caracteres permitidos ao campo Nome', () => {
    renderRoute('/components/new', '/components/new', <ComponentFormView />);

    expect(screen.getByLabelText(/^Nome/)).toHaveAccessibleDescription(
      /app process file vira app-process-file.*letras minúsculas sem acento.*hífen e sublinhado.*primeiro caractere/,
    );
  });

  it('envia a aplicação com item de versão fixa e item de versões disponíveis', async () => {
    const user = userEvent.setup();
    vi.mocked(createComponent).mockResolvedValue(makeComponent());
    renderRoute('/components/new', '/components/new', <ComponentFormView />);

    await fillApplication(user);
    await fillStack(user);
    await user.click(screen.getByRole('button', { name: 'Criar componente' }));

    await waitFor(() => expect(screen.getByTestId('location')).toHaveTextContent('/components/connector-cd-plugin'));
    expect(createComponent).toHaveBeenCalledWith({
      name: 'connector-cd-plugin',
      type: 'application',
      description: '',
      info: {
        language: { name: 'java', version: '8' },
        stack: [{ name: 'jboss', version: '8' }, { name: 'atlante', available_versions: ['1', '2', '3'] }],
      },
    });
  });

  it('envia tecnologia, subtipo e versão de um banco de dados', async () => {
    const user = userEvent.setup();
    vi.mocked(createComponent).mockResolvedValue(makeComponent({ name: 'db-firp-core' }));
    renderRoute('/components/new', '/components/new', <ComponentFormView />);

    await user.type(screen.getByLabelText(/^Nome/), 'db-firp-core');
    await user.selectOptions(screen.getByLabelText('Tipo'), 'database');
    await user.type(screen.getByRole('combobox', { name: 'Tecnologia' }), 'postgres');
    await user.selectOptions(screen.getByLabelText('Subtipo'), 'relational');
    await user.type(screen.getByLabelText('Versão'), '16');
    await user.click(screen.getByRole('button', { name: 'Criar componente' }));

    await waitFor(() => expect(createComponent).toHaveBeenCalled());
    expect(createComponent).toHaveBeenCalledWith(
      expect.objectContaining({ type: 'database', info: { technology: 'postgres', kind: 'relational', version: '16' } }),
    );
  });

  it('remove a tecnologia da stack e oferece só o subtipo de elemento externo', async () => {
    const user = userEvent.setup();
    renderRoute('/components/new', '/components/new', <ComponentFormView />);

    await user.click(screen.getByRole('button', { name: 'Adicionar tecnologia' }));
    await user.click(screen.getByRole('button', { name: 'Remover tecnologia 1' }));

    expect(screen.getByText('Nenhuma tecnologia na stack.')).toBeVisible();
    await user.selectOptions(screen.getByLabelText('Tipo'), 'external');

    expect(within(screen.getByLabelText('Subtipo')).getAllByRole('option').map((option) => option.textContent)).toEqual(['Selecione', 'Pessoa', 'Sistema']);
  });

  it('exibe a mensagem de nome em uso', async () => {
    const user = userEvent.setup();
    vi.mocked(createComponent).mockRejectedValue(new ApiError(409, 'O nome connector-cd-plugin já está em uso', 'component-name-in-use'));
    renderRoute('/components/new', '/components/new', <ComponentFormView />);

    await user.type(screen.getByLabelText(/^Nome/), 'connector cd plugin');
    await user.click(screen.getByRole('button', { name: 'Criar componente' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('O nome connector-cd-plugin já está em uso');
  });
});

describe('ComponentDetailView — edição', () => {
  beforeEach(() => {
    vi.mocked(suggestTerms).mockResolvedValue([]);
    vi.mocked(getComponent).mockResolvedValue(makeComponent());
    vi.mocked(getUsages).mockResolvedValue({ component: 'connector-cd-plugin' });
  });

  it('envia só a descrição alterada', async () => {
    const user = userEvent.setup();
    vi.mocked(updateComponent).mockResolvedValue(makeComponent({ description: 'Novo' }));
    renderRoute('/components/connector-cd-plugin', '/components/:name', <ComponentDetailView />);

    const description = await screen.findByLabelText('Descrição');
    await user.clear(description);
    await user.type(description, 'Novo');
    await user.click(screen.getByRole('button', { name: 'Salvar alterações' }));

    expect(await screen.findByText('Alterações salvas.')).toBeVisible();
    expect(updateComponent).toHaveBeenCalledWith('connector-cd-plugin', { description: 'Novo' });
  });

  it('envia a stack completa quando um item é acrescentado', async () => {
    const user = userEvent.setup();
    vi.mocked(updateComponent).mockResolvedValue(makeComponent());
    renderRoute('/components/connector-cd-plugin', '/components/:name', <ComponentDetailView />);

    await user.click(await screen.findByRole('button', { name: 'Adicionar tecnologia' }));
    await user.type(screen.getByRole('combobox', { name: 'Tecnologia 2' }), 'atlante');
    await user.selectOptions(screen.getByLabelText('Forma da versão 2'), 'variable');
    await user.type(screen.getByLabelText('Versões disponíveis 2'), '1,2');
    await user.click(screen.getByRole('button', { name: 'Salvar alterações' }));

    await waitFor(() => expect(updateComponent).toHaveBeenCalled());
    expect(updateComponent).toHaveBeenCalledWith('connector-cd-plugin', {
      info: { stack: [{ name: 'jboss', version: '8' }, { name: 'atlante', available_versions: ['1', '2'] }] },
    });
  });

  it('mantém o nome somente leitura e o salvamento desabilitado sem alterações', async () => {
    renderRoute('/components/connector-cd-plugin', '/components/:name', <ComponentDetailView />);

    expect(await screen.findByLabelText(/^Nome/)).toHaveAttribute('readonly');
    expect(screen.getByRole('button', { name: 'Salvar alterações' })).toBeDisabled();
  });
});
