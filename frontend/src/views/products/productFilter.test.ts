import { describe, expect, it } from 'vitest';
import { makeProduct } from '../../test/fixtures';
import { filterProducts } from './productFilter';

const product = makeProduct();
const other = makeProduct({ name: 'pix', label: 'Pix', segmentation: 'transferencias', sub_segmentation: 'instantaneo' });

describe('filterProducts', () => {
  it.each(['PcR', ' cartão ', 'cartao', 'pagamentos', 'cartoes'])('encontra o produto por %s', (query) => {
    expect(filterProducts([product, other], query)).toEqual([product]);
  });

  it('mantém todos os produtos quando o filtro está em branco', () => {
    expect(filterProducts([other, product], '  ')).toEqual([other, product]);
  });
});
