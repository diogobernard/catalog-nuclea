import type { ProductGraph } from '../types/ProductGraph';
import { dataUrlToBlob, downloadBlob } from './download';
import { toC4PlantUml } from './exporters/toC4PlantUml';
import { toDrawioXml } from './exporters/toDrawioXml';
import { toGraphJson } from './exporters/toGraphJson';
import { toMermaidC4 } from './exporters/toMermaidC4';
import { toMermaidFlowchart } from './exporters/toMermaidFlowchart';
import { toStructurizrDsl } from './exporters/toStructurizrDsl';
import { exportPng, exportSvg } from './exportImage';
import type { PositionedGraph } from './layoutTypes';

export type ExportContext = { graph: ProductGraph; layout: PositionedGraph; viewport: HTMLElement | null };

export type ExportFormat = {
  id: string;
  label: string;
  group: 'Imagem' | 'Texto';
  fileName: (product: string) => string;
  run: (context: ExportContext) => Promise<void>;
};

export const MISSING_VIEWPORT_MESSAGE = 'O desenho ainda não está pronto para exportar imagem.';

function textFormat(id: string, label: string, suffix: string, mime: string, convert: (context: ExportContext) => string): ExportFormat {
  const fileName = (product: string) => `${product}-${suffix}`;
  const run = async (context: ExportContext) => {
    downloadBlob(fileName(context.graph.product.name), new Blob([convert(context)], { type: mime }));
  };
  return { id, label, group: 'Texto', fileName, run };
}

function imageFormat(id: string, label: string, render: typeof exportPng): ExportFormat {
  const fileName = (product: string) => `${product}-c4.${id}`;
  const run = async ({ graph, layout, viewport }: ExportContext) => {
    if (!viewport) {
      throw new Error(MISSING_VIEWPORT_MESSAGE);
    }
    downloadBlob(fileName(graph.product.name), dataUrlToBlob(await render(viewport, layout.bounds)));
  };
  return { id, label, group: 'Imagem', fileName, run };
}

export const EXPORT_FORMATS: ExportFormat[] = [
  imageFormat('png', 'PNG', exportPng),
  imageFormat('svg', 'SVG', exportSvg),
  textFormat('mermaid-c4', 'Mermaid C4', 'c4.mmd', 'text/plain', ({ graph }) => toMermaidC4(graph)),
  textFormat('mermaid-flowchart', 'Mermaid flowchart', 'flowchart.mmd', 'text/plain', ({ graph }) => toMermaidFlowchart(graph)),
  textFormat('drawio', 'XML do draw.io', 'c4.drawio', 'application/xml', ({ graph, layout }) => toDrawioXml(graph, layout)),
  textFormat('json', 'JSON do grafo', 'graph.json', 'application/json', ({ graph }) => toGraphJson(graph)),
  textFormat('structurizr', 'Structurizr DSL', 'c4.dsl', 'text/plain', ({ graph }) => toStructurizrDsl(graph)),
  textFormat('plantuml', 'C4-PlantUML', 'c4.puml', 'text/plain', ({ graph }) => toC4PlantUml(graph)),
];
