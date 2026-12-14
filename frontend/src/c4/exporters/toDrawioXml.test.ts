import { describe, expect, it } from 'vitest';
import { LAYOUT, makeProductGraph } from '../../test/fixtures';
import type { ProductGraph } from '../../types/ProductGraph';
import { toDrawioXml } from './toDrawioXml';

function small(): ProductGraph {
  const { product, nodes = [], edges = [] } = makeProductGraph();
  return { product, nodes: [nodes[1], nodes[2]], edges: [edges[1]] };
}

const EXPECTED = `<mxfile><diagram name="pcr"><mxGraphModel><root>
        <mxCell id="0"/>
        <mxCell id="1" parent="0"/>
        <mxCell id="boundary" value="Pagamentos com Cartão" style="whiteSpace=wrap;html=1;fontSize=12;strokeColor=#1c2a30;rounded=1;dashed=1;fillColor=none;verticalAlign=top;align=left;spacingLeft=8;fontStyle=1;" vertex="1" parent="1"><mxGeometry x="-40" y="-72" width="1204" height="432" as="geometry"/></mxCell>
        <mxCell id="connector-cd-plugin" value="connector-cd-plugin" style="whiteSpace=wrap;html=1;fontSize=12;strokeColor=#1c2a30;rounded=1;fillColor=#ffffff;" vertex="1" parent="1"><mxGeometry x="300" y="0" width="224" height="120" as="geometry"/></mxCell>
        <mxCell id="db-firp-core" value="db-firp-core" style="whiteSpace=wrap;html=1;fontSize=12;strokeColor=#1c2a30;shape=cylinder3;fillColor=#ffffff;" vertex="1" parent="1"><mxGeometry x="600" y="0" width="224" height="120" as="geometry"/></mxCell>
        <mxCell id="e2" value="sync · jdbc" style="edgeStyle=orthogonalEdgeStyle;html=1;endArrow=block;fontSize=11;" edge="1" parent="1" source="connector-cd-plugin" target="db-firp-core"><mxGeometry relative="1" as="geometry"/></mxCell>
      </root></mxGraphModel></diagram></mxfile>
`;

describe('toDrawioXml', () => {
  it('converte o grafo com container, banco, fila, pessoa e sistema externo', () => {
    expect(toDrawioXml(small(), LAYOUT)).toBe(EXPECTED);
  });
});
