import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { VersionSourceBadge } from './VersionSourceBadge';

describe('VersionSourceBadge', () => {
  it('rotula a versão fixa como fixa no componente', () => {
    render(<VersionSourceBadge source="component" />);

    expect(screen.getByText('fixa no componente')).toBeVisible();
  });

  it('rotula a versão variável como escolhida no produto', () => {
    render(<VersionSourceBadge source="product" />);

    expect(screen.getByText('escolhida no produto')).toBeVisible();
  });
});
