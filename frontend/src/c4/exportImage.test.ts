import { toPng, toSvg } from 'html-to-image';
import { describe, expect, it, vi } from 'vitest';
import { exportPng, exportSvg, imageOptions } from './exportImage';

vi.mock('html-to-image', () => ({ toPng: vi.fn().mockResolvedValue('data:png'), toSvg: vi.fn().mockResolvedValue('data:svg') }));

const BOUNDS = { x: -40, y: -72, width: 1000, height: 400 };

describe('imageOptions', () => {
  it('dimensiona a imagem pelos limites com margem e fundo branco', () => {
    expect(imageOptions(BOUNDS)).toEqual({
      backgroundColor: '#ffffff',
      width: 1048,
      height: 448,
      style: { width: '1048px', height: '448px', transform: 'translate(64px, 96px) scale(1)' },
    });
  });
});

describe('exportPng e exportSvg', () => {
  it('chama o html-to-image com as dimensões e o fundo, em alta resolução no PNG', async () => {
    const viewport = document.createElement('div');

    await expect(exportPng(viewport, BOUNDS)).resolves.toBe('data:png');

    expect(toPng).toHaveBeenCalledWith(viewport, { ...imageOptions(BOUNDS), pixelRatio: 2 });
  });

  it('gera o SVG com as mesmas dimensões', async () => {
    const viewport = document.createElement('div');

    await expect(exportSvg(viewport, BOUNDS)).resolves.toBe('data:svg');

    expect(toSvg).toHaveBeenCalledWith(viewport, imageOptions(BOUNDS));
  });
});
