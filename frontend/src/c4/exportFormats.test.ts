import { describe, expect, it, vi } from 'vitest';
import { LAYOUT, makeProductGraph } from '../test/fixtures';
import * as download from './download';
import { EXPORT_FORMATS, MISSING_VIEWPORT_MESSAGE } from './exportFormats';

vi.mock('./exportImage', () => ({ exportPng: vi.fn().mockResolvedValue('data:image/png;base64,iVBORw=='), exportSvg: vi.fn().mockResolvedValue('data:image/svg+xml,%3Csvg%2F%3E') }));

const context = { graph: makeProductGraph(), layout: LAYOUT, viewport: document.createElement('div') };

describe('EXPORT_FORMATS', () => {
  it('oferece os oito formatos com os nomes de arquivo da TechSpec', () => {
    expect(EXPORT_FORMATS.map((format) => format.fileName('pcr'))).toEqual([
      'pcr-c4.png', 'pcr-c4.svg', 'pcr-c4.mmd', 'pcr-flowchart.mmd', 'pcr-c4.drawio', 'pcr-graph.json', 'pcr-c4.dsl', 'pcr-c4.puml',
    ]);
  });

  it.each(EXPORT_FORMATS)('baixa o arquivo de $label', async (format) => {
    const downloadBlob = vi.spyOn(download, 'downloadBlob').mockImplementation(() => undefined);

    await format.run(context);

    expect(downloadBlob).toHaveBeenCalledWith(format.fileName('pcr'), expect.any(Blob));
  });

  it('recusa exportar imagem sem o desenho na tela', async () => {
    const png = EXPORT_FORMATS[0];

    await expect(png.run({ ...context, viewport: null })).rejects.toThrow(MISSING_VIEWPORT_MESSAGE);
  });
});
