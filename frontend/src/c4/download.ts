const BASE64_MARK = ';base64';

export function dataUrlToBlob(dataUrl: string): Blob {
  const separator = dataUrl.indexOf(',');
  const header = dataUrl.slice(0, separator);
  const payload = dataUrl.slice(separator + 1);
  const mime = header.slice('data:'.length).split(';')[0];
  if (!header.endsWith(BASE64_MARK)) {
    return new Blob([decodeURIComponent(payload)], { type: mime });
  }
  const bytes = Uint8Array.from(atob(payload), (character) => character.charCodeAt(0));
  return new Blob([bytes], { type: mime });
}

export function downloadBlob(fileName: string, blob: Blob): void {
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = fileName;
  link.click();
  URL.revokeObjectURL(url);
}
