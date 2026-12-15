import { readFile } from 'node:fs/promises';
import type { Page } from '@playwright/test';
import { expect, test } from './fixtures/catalog';

type Exported = { fileName: string; content: Buffer };

async function exportAs(page: Page, format: string): Promise<Exported> {
  await page.getByRole('button', { name: 'Exportar' }).click();
  const downloading = page.waitForEvent('download');
  await page.getByRole('button', { name: format, exact: true }).click();
  const download = await downloading;
  return { fileName: download.suggestedFilename(), content: await readFile(await download.path()) };
}

const PNG_SIGNATURE = Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]);

const TEXT_FORMATS = [
  { format: 'Mermaid C4', suffix: 'c4.mmd', start: 'C4Container' },
  { format: 'Mermaid flowchart', suffix: 'flowchart.mmd', start: 'flowchart' },
  { format: 'XML do draw.io', suffix: 'c4.drawio', start: '<mxfile' },
  { format: 'Structurizr DSL', suffix: 'c4.dsl', start: 'workspace' },
  { format: 'C4-PlantUML', suffix: 'c4.puml', start: '@startuml' },
];

test('cada formato gera um download com o nome, a extensão e o conteúdo corretos', async ({ page, catalog }) => {
  const product = await catalog.createProduct('export');
  const application = await catalog.createApplication('export-app');
  const database = await catalog.createDatabase('export-db');
  await catalog.createSystem(product, [{ component: application }, { component: database }]);
  await catalog.createIntegration({ product, origin_id: application, destination_id: database, protocol: 'jdbc', permission: 'read' });
  await page.goto(`/products/${product}/diagram`);
  await expect(page.getByRole('link', { name: `${application} (Container)` })).toBeVisible();

  await test.step('PNG', async () => {
    const png = await exportAs(page, 'PNG');
    expect(png.fileName).toBe(`${product}-c4.png`);
    expect(png.content.subarray(0, PNG_SIGNATURE.length)).toEqual(PNG_SIGNATURE);
  });
  await test.step('SVG', async () => {
    const svg = await exportAs(page, 'SVG');
    expect(svg.fileName).toBe(`${product}-c4.svg`);
    expect(svg.content.toString('utf8')).toMatch(/^\s*<svg/);
  });
  await test.step('JSON do grafo', async () => {
    const json = await exportAs(page, 'JSON do grafo');
    expect(json.fileName).toBe(`${product}-graph.json`);
    expect(JSON.parse(json.content.toString('utf8')).product.name).toBe(product);
  });
  for (const { format, suffix, start } of TEXT_FORMATS) {
    await test.step(format, async () => {
      const exported = await exportAs(page, format);
      expect(exported.fileName).toBe(`${product}-${suffix}`);
      expect(exported.content.toString('utf8')).toContain(start);
    });
  }
});
