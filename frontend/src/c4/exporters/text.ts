const DOUBLE_QUOTE = /"/g;
const LINE_BREAKS = /\s*[\r\n]+\s*/g;

export function quoted(text: string | undefined): string {
  const clean = (text ?? '').replace(DOUBLE_QUOTE, "'").replace(LINE_BREAKS, ' ').trim();
  return `"${clean}"`;
}

export function indent(lines: string[], level: number): string[] {
  const padding = '  '.repeat(level);
  return lines.map((line) => `${padding}${line}`);
}
