import type { ComponentKind } from '../types/ComponentKind';
import type { ComponentType } from '../types/ComponentType';

export type C4Shape = 'Container' | 'ContainerDb' | 'ContainerQueue' | 'Person' | 'System_Ext';

type ShapeSource = { type: ComponentType; kind?: ComponentKind };

export const SHAPE_DESCRIPTIONS: Record<C4Shape, string> = {
  Container: 'Aplicação',
  ContainerDb: 'Banco de dados',
  ContainerQueue: 'Mensageria',
  Person: 'Elemento externo · Pessoa',
  System_Ext: 'Elemento externo · Sistema',
};

export function toC4Shape({ type, kind }: ShapeSource): C4Shape {
  switch (type) {
    case 'database':
      return 'ContainerDb';
    case 'messaging':
      return 'ContainerQueue';
    case 'external':
      return kind === 'person' ? 'Person' : 'System_Ext';
    default:
      return 'Container';
  }
}

export function isInsideBoundary(shape: C4Shape): boolean {
  return shape === 'Container' || shape === 'ContainerDb' || shape === 'ContainerQueue';
}
