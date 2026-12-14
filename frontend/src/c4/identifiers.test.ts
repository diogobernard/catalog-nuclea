import { describe, expect, it } from 'vitest';
import { toAliases } from './identifiers';

describe('toAliases', () => {
  it('troca caracteres inválidos por sublinhado', () => {
    expect(toAliases(['atl.client.batch.01', 'connector-cd-plugin'])).toEqual(['atl_client_batch_01', 'connector_cd_plugin']);
  });

  it('prefixa o alias que começa por dígito', () => {
    expect(toAliases(['3ds'])).toEqual(['n_3ds']);
  });

  it('acrescenta sufixo numérico nas colisões', () => {
    expect(toAliases(['a.b', 'a-b', 'a_b'])).toEqual(['a_b', 'a_b_2', 'a_b_3']);
  });

  it('usa um alias padrão para nome vazio', () => {
    expect(toAliases([''])).toEqual(['item']);
  });
});
