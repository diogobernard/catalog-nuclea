import type { EdgeTypes, NodeTypes } from '@xyflow/react';
import { ContainerDbNode } from '../../components/c4/ContainerDbNode';
import { ContainerNode } from '../../components/c4/ContainerNode';
import { ContainerQueueNode } from '../../components/c4/ContainerQueueNode';
import { PersonNode } from '../../components/c4/PersonNode';
import { RelEdge } from '../../components/c4/RelEdge';
import { SoftwareSystemBoundary } from '../../components/c4/SoftwareSystemBoundary';
import { SystemExtNode } from '../../components/c4/SystemExtNode';

export const NODE_TYPES: NodeTypes = {
  Container: ContainerNode,
  ContainerDb: ContainerDbNode,
  ContainerQueue: ContainerQueueNode,
  Person: PersonNode,
  System_Ext: SystemExtNode,
  boundary: SoftwareSystemBoundary,
};

export const EDGE_TYPES: EdgeTypes = { rel: RelEdge };

export const ARIA_LABELS = {
  'controls.ariaLabel': 'Controles do desenho',
  'controls.zoomIn.ariaLabel': 'Aumentar zoom',
  'controls.zoomOut.ariaLabel': 'Diminuir zoom',
  'controls.fitView.ariaLabel': 'Ajustar o desenho à tela',
};
