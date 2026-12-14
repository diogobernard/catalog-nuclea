import { describe, expect, it } from 'vitest';
import { toMergePatch, withoutEmptyFields } from './requestBody';

const connector = {
  name: 'connector-cd-plugin',
  type: 'application',
  description: 'Conector',
  info: {
    language: { name: 'java', version: '8' },
    stack: [
      { name: 'jboss', version: '8' },
      { name: 'atlante', available_versions: ['1', '2'] },
    ],
  },
};

describe('toMergePatch', () => {
  it('envia só o campo alterado', () => {
    expect(toMergePatch(connector, { ...connector, description: 'Novo' })).toEqual({ description: 'Novo' });
  });

  it('envia só o subcampo alterado de um objeto aninhado', () => {
    const edited = { ...connector, info: { ...connector.info, language: { name: 'java', version: '21' } } };

    expect(toMergePatch(connector, edited)).toEqual({ info: { language: { version: '21' } } });
  });

  it('envia a lista alterada completa, com os elementos que não mudaram', () => {
    const stack = [{ name: 'jboss', version: '8' }, { name: 'atlante', available_versions: ['1', '2', '3'] }];

    const patch = toMergePatch(connector, { ...connector, info: { ...connector.info, stack } });

    expect(patch).toEqual({ info: { stack } });
  });

  it('deixa a lista sem mudança fora do corpo', () => {
    expect(toMergePatch(connector, structuredClone(connector))).toEqual({});
  });

  it('envia null para o campo removido', () => {
    const withoutDescription = Object.fromEntries(Object.entries(connector).filter(([field]) => field !== 'description'));

    expect(toMergePatch(connector, withoutDescription)).toEqual({ description: null });
  });

  it('envia null para a lista que ficou vazia', () => {
    const edited = { ...connector, info: { ...connector.info, stack: [] } };

    expect(toMergePatch(connector, edited)).toEqual({ info: { stack: null } });
  });

  it('remove os campos do tipo anterior na troca de tipo', () => {
    const database = { name: 'db', type: 'database', info: { technology: 'postgres', kind: 'relational', version: '16' } };
    const external = { name: 'db', type: 'external', info: { kind: 'person' } };

    expect(toMergePatch(database, external)).toEqual({
      type: 'external',
      info: { technology: null, kind: 'person', version: null },
    });
  });

  it('mantém false e 0 como valores', () => {
    expect(toMergePatch({ active: true, order: 1 }, { active: false, order: 0 })).toEqual({ active: false, order: 0 });
  });

  it('devolve {} quando nada mudou', () => {
    expect(toMergePatch({ label: 'A' }, { label: 'A' })).toEqual({});
  });
});

describe('withoutEmptyFields', () => {
  it('retira null, undefined, texto vazio e lista vazia', () => {
    const body = { a: null, b: undefined, c: '', d: [], e: 'ok', f: { g: '' } };

    expect(withoutEmptyFields(body)).toEqual({ e: 'ok' });
  });

  it('mantém false e 0', () => {
    expect(withoutEmptyFields({ active: false, total: 0 })).toEqual({ active: false, total: 0 });
  });

  it('limpa os elementos de uma lista', () => {
    expect(withoutEmptyFields({ stack: [{ name: 'jboss', version: '' }] })).toEqual({ stack: [{ name: 'jboss' }] });
  });
});
