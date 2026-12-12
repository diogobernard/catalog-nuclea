# Regras de testes do frontend

Estas regras se aplicam aos testes do frontend e aos testes E2E da interface. Os detalhes de cada suíte estão em [unit-tests-frontend.md](unit-tests-frontend.md) e [e2e-tests-frontend.md](e2e-tests-frontend.md).

Os testes do backend seguem [unit-tests.md](unit-tests.md) e [e2e-tests.md](e2e-tests.md), que têm meta de cobertura e ferramentas próprias.

## Cobertura obrigatória

<critical>**Todo código deve ser coberto por testes automatizados. Esta é uma regra crítica e não deve ser ignorada.**</critical>

A cobertura mínima exigida é de 80%. O percentual, entretanto, não é o único critério de qualidade: os testes devem validar comportamentos, requisitos e cenários relevantes por meio de boas assertions ou expects.

A prioridade deve ser dada ao código de maior risco para o negócio. Por exemplo, o fluxo de checkout é mais crítico do que o cadastro de uma categoria de produto e deve receber maior profundidade de testes, incluindo cenários de sucesso, falha, limites e recuperação.

Não aumente a cobertura apenas para atingir o percentual mínimo. Código sem comportamento relevante não deve receber testes artificiais, e código crítico não deve ficar sem testes porque o percentual geral já foi alcançado.

## Princípio FIRST

Os testes devem seguir o princípio FIRST. O aspecto Timely pode ser ignorado neste projeto.

### Fast

Os testes devem executar rapidamente. Priorize testes unitários e evite dependências externas lentas, como rede, banco de dados real, filas e serviços de terceiros.

Use stubs para substituir dependências cuja execução não seja relevante para o comportamento testado.

```ts
const paymentGateway = {
  authorize: async () => ({ authorized: true }),
};

const result = await checkoutService.checkout(order, paymentGateway);

expect(result.status).toBe('approved');
```

### Independent

Cada teste deve ser independente dos demais. Um teste não pode depender da ordem de execução, do estado criado por outro teste ou de dados compartilhados que possam ser alterados.

Prepare os dados necessários dentro do próprio teste ou em uma configuração isolada. Se um teste falhar, os demais devem continuar capazes de informar seus próprios resultados.

```ts
it('calcula o frete para um pedido válido', () => {
  const order = makeOrder({ total: 100 });

  expect(calculateShipping(order)).toBe(10);
});
```

### Repeatable

Ao serem executados repetidamente, os testes devem produzir os mesmos resultados. Não dependa do horário atual, de números aleatórios, de chamadas externas ou de dados mutáveis.

Use mocks para controlar o relógio, geradores aleatórios e respostas de APIs externas.

```ts
vi.setSystemTime(new Date('2026-01-15T12:00:00.000Z'));

expect(createExpirationDate()).toEqual(new Date('2026-01-16T12:00:00.000Z'));
```

Restaure mocks e spies após cada teste para impedir vazamento de estado entre casos.

### Self-validated

O próprio teste deve detectar uma falha de comportamento. Testes que apenas executam código, verificam cobertura ou não possuem assertions significativas não são suficientes.

Valide o retorno, o estado final, os efeitos colaterais e as interações relevantes com dependências. Uma assertion deve representar um requisito do comportamento testado.

```ts
it('recusa um checkout sem itens', async () => {
  const result = await checkoutService.checkout({ items: [] });

  expect(result).toEqual({
    status: 'rejected',
    reason: 'ORDER_EMPTY',
  });
});
```

## Estrutura dos testes

Use uma destas estruturas, mantendo cada teste claro e focado:

- Given/When/Then: contexto, ação e resultado esperado.
- AAA (Arrange/Act/Assert): preparação, execução e verificação.

Cada teste deve verificar um único conceito ou comportamento. Não misture requisitos diferentes no mesmo caso. Prefira vários testes pequenos e expressivos a um teste com muitas razões possíveis para falhar.

```ts
it('retorna erro quando o e-mail é inválido', () => {
  const input = { email: 'invalido' };

  const result = validateUser(input);

  expect(result).toEqual({ valid: false, error: 'INVALID_EMAIL' });
});
```

Os nomes dos testes devem descrever o requisito observado, incluindo a condição e o resultado esperado. Evite nomes genéricos como `deve funcionar` ou `teste do serviço`.

## Ordem de criação dos testes

Para obter o melhor resultado com eficiência, crie os testes nesta ordem:

1. Identifique os requisitos e classifique os fluxos por risco e impacto no negócio.
2. Comece pela lógica crítica do frontend, como o mapeamento e a exportação do desenho C4, cobrindo primeiro os testes unitários.
3. Adicione testes unitários para validações, estados de erro, limites e transformações de dados.
4. Crie testes de integração para a colaboração entre views, hooks, componentes e services.
5. Finalize com poucos testes E2E para os fluxos críticos completos, como cadastro, desenho C4 e busca.
6. Execute a suíte, analise falhas e lacunas de cobertura e só então complemente cenários menos críticos.

Essa ordem reduz o feedback inicial, favorece testes rápidos e evita usar E2E para descobrir problemas que poderiam ser identificados em testes unitários.

## Pirâmide de testes

Distribua os testes conforme a pirâmide de testes:

1. Uma base ampla de testes unitários, rápidos e isolados, para regras de negócio, componentes e funções.
2. Uma quantidade menor de testes de integração, verificando a colaboração entre views, hooks, componentes e services.
3. Uma quantidade reduzida de testes E2E, cobrindo os fluxos críticos completos pela perspectiva do usuário.

Não use testes E2E para substituir testes unitários ou de integração. O checkout, por exemplo, deve ter regras de cálculo e validação testadas unitariamente, integração com pagamento testada em integração e o fluxo essencial coberto por E2E.

## Ferramentas e organização

Use Vitest com Testing Library para os testes unitários e de componentes do frontend, conforme [unit-tests-frontend.md](unit-tests-frontend.md). Configure a cobertura pelo Vitest e garanta que a execução falhe quando a cobertura mínima de 80% não for atingida.

Use Playwright para os testes E2E da interface, conforme [e2e-tests-frontend.md](e2e-tests-frontend.md). Eles ficam na pasta `e2e/` da raiz, fora de `frontend/` e `backend/`.

```text
.
├── frontend/
│   └── src/
│       └── **/*.test.{ts,tsx}
└── e2e/
    └── *.spec.ts
```

Os testes do frontend devem validar comportamento visível e interações relevantes, sem acoplamento desnecessário à implementação interna ou à estrutura de estilos.

Mocks, stubs e fakes devem ser usados com intenção: substitua dependências externas ou lentas, mas não esconda a integração que o teste pretende verificar. Em testes de integração, prefira dependências controladas e ambientes isolados.

Antes de concluir uma alteração, execute os testes e a verificação de cobertura do frontend e, quando a alteração afetar um fluxo crítico, os testes E2E da interface. Uma alteração só deve ser considerada concluída quando os testes passarem, a cobertura mínima for respeitada e os cenários críticos estiverem protegidos.
