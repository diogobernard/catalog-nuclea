import { describe, expect, it, vi } from 'vitest';
import { dataUrlToBlob, downloadBlob } from './download';

describe('dataUrlToBlob', () => {
  it('decodifica uma data URL em base64', async () => {
    const blob = dataUrlToBlob('data:image/png;base64,iVBORw==');

    expect(blob.type).toBe('image/png');
    expect(new Uint8Array(await blob.arrayBuffer())).toEqual(new Uint8Array([137, 80, 78, 71]));
  });

  it('decodifica uma data URL com texto codificado', async () => {
    const blob = dataUrlToBlob('data:image/svg+xml;charset=utf-8,%3Csvg%2F%3E');

    expect(blob.type).toBe('image/svg+xml');
    expect(await blob.text()).toBe('<svg/>');
  });
});

describe('downloadBlob', () => {
  it('dispara o download com o nome do arquivo e libera a URL', () => {
    URL.createObjectURL = vi.fn().mockReturnValue('blob:teste');
    URL.revokeObjectURL = vi.fn();
    const click = vi.spyOn(HTMLAnchorElement.prototype, 'click').mockImplementation(() => undefined);

    downloadBlob('pcr-c4.mmd', new Blob(['x']));

    expect(click).toHaveBeenCalledOnce();
    expect(click.mock.contexts[0]).toMatchObject({ download: 'pcr-c4.mmd' });
    expect(URL.revokeObjectURL).toHaveBeenCalledWith('blob:teste');
  });
});
