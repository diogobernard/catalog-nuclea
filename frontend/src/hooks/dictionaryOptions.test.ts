import { describe, expect, it } from 'vitest';
import { makeSuggestion } from '../test/fixtures';
import { buildOptions, describeStatus } from './dictionaryOptions';

describe('buildOptions', () => {
  it('acrescenta a opção de termo novo quando nenhuma sugestão é exata', () => {
    const options = buildOptions([makeSuggestion()], ' kafka ', false);

    expect(options.map((option) => option.label)).toEqual(['PostgreSQL', 'Salvar "kafka" como termo novo']);
    expect(options[1]).toMatchObject({ creates: true, value: 'kafka' });
  });

  it('não oferece termo novo quando há correspondência exata, campo vazio ou busca em andamento', () => {
    expect(buildOptions([makeSuggestion({ exact: true })], 'postgresDB', false)).toHaveLength(1);
    expect(buildOptions([], '', false)).toEqual([]);
    expect(buildOptions([], 'kafka', true)).toEqual([]);
  });
});

describe('describeStatus', () => {
  it.each([
    [[], 'x', true, 'Buscando sugestões…'],
    [[makeSuggestion({ exact: true })], 'POSTGRES', false, 'Será gravado como postgres'],
    [[makeSuggestion()], 'post', false, '1 sugestão disponível'],
    [[makeSuggestion(), makeSuggestion({ key: 'postgis' })], 'post', false, '2 sugestões disponíveis'],
    [[], 'kafka', false, ''],
  ])('descreve %#', (suggestions, typed, loading, expected) => {
    expect(describeStatus(suggestions, typed, loading)).toBe(expected);
  });
});
