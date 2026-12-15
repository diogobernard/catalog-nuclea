import { describe, expect, it } from 'vitest';
import { toRelLabel, toRelText } from './relLabel';

describe('toRelLabel', () => {
  it('traz descrição, modo e protocolo', () => {
    expect(toRelLabel({ description: 'Grava', mode: 'sync', protocol: 'jdbc' })).toEqual({ label: 'Grava', technology: 'sync · jdbc' });
  });

  it('deixa o rótulo vazio sem descrição', () => {
    expect(toRelLabel({ mode: 'async', protocol: 'amqp' }).label).toBe('');
  });
});

describe('toRelText', () => {
  it('junta a descrição e o modo com o protocolo', () => {
    expect(toRelText({ description: 'Grava', mode: 'sync', protocol: 'jdbc' })).toBe('Grava (sync · jdbc)');
  });

  it('omite o separador quando não há protocolo', () => {
    expect(toRelText({ mode: 'async' })).toBe('async');
  });

  it('usa só modo e protocolo sem descrição', () => {
    expect(toRelText({ mode: 'async', protocol: 'amqp' })).toBe('async · amqp');
  });
});
