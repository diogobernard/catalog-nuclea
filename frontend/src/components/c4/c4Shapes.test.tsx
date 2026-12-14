import { ReactFlowProvider } from '@xyflow/react';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { describe, expect, it } from 'vitest';
import { toFlowElements } from '../../c4/toFlowElements';
import { LAYOUT, makeProductGraph } from '../../test/fixtures';
import { ContainerDbNode } from './ContainerDbNode';
import { ContainerNode } from './ContainerNode';
import { ContainerQueueNode } from './ContainerQueueNode';
import { PersonNode } from './PersonNode';
import { RelEdge } from './RelEdge';
import { SoftwareSystemBoundary } from './SoftwareSystemBoundary';
import { SystemExtNode } from './SystemExtNode';

const ELEMENTS = toFlowElements(makeProductGraph(), LAYOUT);
const COMPONENTS = { Container: ContainerNode, ContainerDb: ContainerDbNode, ContainerQueue: ContainerQueueNode, Person: PersonNode, System_Ext: SystemExtNode };

function renderNode(name: string) {
  const node = ELEMENTS.nodes.find((candidate) => candidate.id === name)!;
  const Shape = COMPONENTS[node.type as keyof typeof COMPONENTS];
  const props = { data: node.data } as unknown as Parameters<typeof Shape>[0];
  render(<MemoryRouter><ReactFlowProvider><Shape {...props} /></ReactFlowProvider></MemoryRouter>);
}

describe('formas C4', () => {
  it.each([
    ['connector-cd-plugin', 'connector-cd-plugin (Container)'],
    ['db-firp-core', 'db-firp-core (ContainerDb)'],
    ['queue-firp-events', 'queue-firp-events (ContainerQueue)'],
    ['cliente', 'cliente (Person)'],
    ['atl.client.batch.01', 'atl.client.batch.01 (System_Ext)'],
  ])('%s abre o cadastro e tem o nome acessível "%s"', (name, label) => {
    renderNode(name);

    expect(screen.getByRole('link', { name: label })).toHaveAttribute('href', `/components/${encodeURIComponent(name)}`);
  });

  it('mostra a tecnologia e a descrição do container', () => {
    renderNode('connector-cd-plugin');

    expect(screen.getByText('Aplicação · java 8, atlante 2')).toBeVisible();
    expect(screen.getByText('Conector de crédito e débito')).toBeVisible();
  });

  it('mostra o nome e o produto na fronteira, escondida dos leitores de tela', () => {
    const props = { data: { label: 'Pagamentos com Cartão', name: 'pcr' } } as unknown as Parameters<typeof SoftwareSystemBoundary>[0];

    const { container } = render(<SoftwareSystemBoundary {...props} />);

    expect(container.firstChild).toHaveAttribute('aria-hidden', 'true');
    expect(container).toHaveTextContent('Pagamentos com Cartão (pcr)');
  });

  it('desenha a seta sem falhar fora do canvas', () => {
    const props = { id: 'e1', sourceX: 0, sourceY: 0, targetX: 100, targetY: 50, data: { label: 'Grava', technology: 'sync · jdbc' } } as unknown as Parameters<typeof RelEdge>[0];

    const { container } = render(<ReactFlowProvider><svg><RelEdge {...props} /></svg></ReactFlowProvider>);

    expect(container.querySelector('path')).not.toBeNull();
  });
});
