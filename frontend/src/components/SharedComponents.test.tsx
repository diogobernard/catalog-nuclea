import { render, screen, within } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { ApiError } from '../services/httpClient';
import { DataTable } from './DataTable';
import { FormField } from './FormField';
import { InactiveProductNotice } from './InactiveProductNotice';
import { ProblemAlert } from './ProblemAlert';

describe('ProblemAlert', () => {
  it('anuncia a mensagem da API com um título pelo status', () => {
    render(<ProblemAlert error={new ApiError(409, 'O componente db-firp-core é usado pelo produto pcr.', 'component-in-use')} />);

    const alert = screen.getByRole('alert');
    expect(alert).toHaveTextContent('Conflito com o estado atual');
    expect(alert).toHaveTextContent('O componente db-firp-core é usado pelo produto pcr.');
  });

  it('lista os erros por campo', () => {
    const errors = [{ field: 'name', message: 'formato inválido' }, 'ignorado'];

    render(<ProblemAlert error={new ApiError(400, 'Dados inválidos', 'invalid-request', { errors })} />);

    expect(within(screen.getByRole('alert')).getAllByRole('listitem')).toHaveLength(1);
    expect(screen.getByText('name: formato inválido')).toBeVisible();
  });

  it('usa o título padrão para um status desconhecido e não renderiza sem erro', () => {
    const { rerender } = render(<ProblemAlert error={new ApiError(500, 'Falhou')} />);
    expect(screen.getByRole('alert')).toHaveTextContent('Não foi possível concluir a operação');

    rerender(<ProblemAlert />);
    expect(screen.queryByRole('alert')).not.toBeInTheDocument();
  });
});

describe('FormField', () => {
  it('liga rótulo, ajuda e erro ao campo', () => {
    render(
      <FormField label="Sigla" hint="Letras minúsculas" error="Sigla em uso" required>
        {(field) => <input {...field} />}
      </FormField>,
    );

    const input = screen.getByRole('textbox', { name: /Sigla/ });
    expect(input).toHaveAccessibleDescription('Letras minúsculas Sigla em uso');
    expect(input).toBeInvalid();
    expect(screen.getByText('(obrigatório)')).toBeVisible();
  });

  it('não marca o campo como inválido sem erro', () => {
    render(<FormField label="Rótulo">{(field) => <input {...field} />}</FormField>);

    expect(screen.getByRole('textbox', { name: 'Rótulo' })).toBeValid();
  });
});

describe('DataTable', () => {
  const columns = [{ header: 'Produto', cell: (row: { name: string }) => row.name }];

  it('mostra as linhas com cabeçalhos de coluna', () => {
    render(<DataTable caption="Produtos" columns={columns} rows={[{ name: 'pcr' }]} rowKey={(row) => row.name} emptyMessage="Nenhum" />);

    expect(screen.getByRole('table', { name: 'Produtos' })).toBeVisible();
    expect(screen.getByRole('columnheader', { name: 'Produto' })).toBeVisible();
    expect(screen.getByRole('cell', { name: 'pcr' })).toBeVisible();
  });

  it('mostra a mensagem quando não há linhas', () => {
    render(<DataTable caption="Produtos" columns={columns} rows={[]} rowKey={(row) => row.name} emptyMessage="Nenhum produto cadastrado" />);

    expect(screen.getByText('Nenhum produto cadastrado')).toBeVisible();
  });
});

describe('InactiveProductNotice', () => {
  it('avisa que o produto está desativado e somente leitura', () => {
    render(<InactiveProductNotice productName="pcr" />);

    expect(screen.getByRole('status')).toHaveTextContent('Produto desativado.');
    expect(screen.getByRole('status')).toHaveTextContent('somente leitura');
  });
});
