import { describe, expect, it } from 'vitest';
import { isInsideBoundary, toC4Shape } from './shapes';

describe('toC4Shape', () => {
  it.each([
    { type: 'application', kind: undefined, shape: 'Container' },
    { type: 'database', kind: 'relational', shape: 'ContainerDb' },
    { type: 'database', kind: 'non-relational', shape: 'ContainerDb' },
    { type: 'messaging', kind: 'queue', shape: 'ContainerQueue' },
    { type: 'messaging', kind: 'topic', shape: 'ContainerQueue' },
    { type: 'external', kind: 'person', shape: 'Person' },
    { type: 'external', kind: 'system', shape: 'System_Ext' },
  ] as const)('mapeia $type/$kind para $shape', ({ type, kind, shape }) => {
    expect(toC4Shape({ type, kind })).toBe(shape);
  });
});

describe('isInsideBoundary', () => {
  it('deixa pessoa e sistema externo fora da fronteira do produto', () => {
    expect(isInsideBoundary('Person')).toBe(false);
    expect(isInsideBoundary('System_Ext')).toBe(false);
    expect(isInsideBoundary('ContainerDb')).toBe(true);
  });
});
