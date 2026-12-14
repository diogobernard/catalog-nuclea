import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import { VersionChoiceSelect } from './VersionChoiceSelect';

function renderSelect(overrides: Partial<Parameters<typeof VersionChoiceSelect>[0]> = {}) {
  const onChange = vi.fn();
  render(<VersionChoiceSelect label="atlante em connector-cd-plugin" versions={['1', '2', '3']} value="" onChange={onChange} {...overrides} />);
  return onChange;
}

describe('VersionChoiceSelect', () => {
  it('oferece só as versões disponíveis e o texto de escolha', () => {
    renderSelect();

    const options = within(screen.getByRole('combobox')).getAllByRole('option');
    expect(options.map((option) => option.textContent)).toEqual(['Escolha a versão', '1', '2', '3']);
  });

  it('avisa a versão escolhida', async () => {
    const onChange = renderSelect();

    await userEvent.setup().selectOptions(screen.getByRole('combobox', { name: 'atlante em connector-cd-plugin' }), '2');

    expect(onChange).toHaveBeenCalledWith('2');
  });

  it('marca o campo pendente como inválido com a mensagem ligada', () => {
    renderSelect({ error: 'Escolha a versão do atlante.' });

    const select = screen.getByRole('combobox');
    expect(select).toHaveAttribute('aria-invalid', 'true');
    expect(select).toHaveAccessibleDescription('Escolha a versão do atlante.');
  });

  it('não marca o campo quando não há problema', () => {
    renderSelect({ value: '1' });

    expect(screen.getByRole('combobox')).not.toHaveAttribute('aria-invalid');
  });

  it('bloqueia a escolha quando está somente leitura', () => {
    renderSelect({ disabled: true });

    expect(screen.getByRole('combobox')).toBeDisabled();
  });
});
