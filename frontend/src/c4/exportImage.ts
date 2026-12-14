import { toPng, toSvg } from 'html-to-image';
import type { Bounds } from './layoutTypes';

const IMAGE_PADDING = 24;
const IMAGE_BACKGROUND = '#ffffff';
const PNG_PIXEL_RATIO = 2;

export function imageOptions(bounds: Bounds) {
  const width = Math.ceil(bounds.width + 2 * IMAGE_PADDING);
  const height = Math.ceil(bounds.height + 2 * IMAGE_PADDING);
  const translation = `translate(${IMAGE_PADDING - bounds.x}px, ${IMAGE_PADDING - bounds.y}px) scale(1)`;
  return {
    backgroundColor: IMAGE_BACKGROUND,
    width,
    height,
    style: { width: `${width}px`, height: `${height}px`, transform: translation },
  };
}

export function exportPng(viewport: HTMLElement, bounds: Bounds): Promise<string> {
  return toPng(viewport, { ...imageOptions(bounds), pixelRatio: PNG_PIXEL_RATIO });
}

export function exportSvg(viewport: HTMLElement, bounds: Bounds): Promise<string> {
  return toSvg(viewport, imageOptions(bounds));
}
