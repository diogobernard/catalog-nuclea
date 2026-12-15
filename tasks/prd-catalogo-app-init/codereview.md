# Relatório de revisão de código — Catálogo de aplicações (prd-catalogo-app-init)

## Resumo
- Data: 2026-12-14
- Branch: main
- Status: APROVADO COM RESSALVAS

Os testes e as validações do `AGENTS.md` passam em todos os aplicativos. Encontrei e corrigi três violações de padrão (uma no backend e duas no frontend). Restam ressalvas não bloqueantes, listadas em "Problemas encontrados".

## Conformidade com regras
| Regra | Status | Observações |
|------|--------|-------------|
| `react.md` (componentes, hooks, `services/`, acessibilidade, Tailwind) | OK | `fetch` só em `services/`; `useEffect` só em `useResource` e `useDictionarySuggestions` (sincronização com a API); sem spread de props em código de produção; nenhuma URL fixa. Os dois `style={{}}` em `RelEdge.tsx` são valores dinâmicos do React Flow. |
| `javascript-typescript.md` | OK | Nenhum `any`, `==` ou `!=` em código de produção; lint e typecheck limpos. |
| `code-standards-frontend.md` | OK com ressalva | Funções ≤ 30 linhas (corrigido, ver problema 2). Arquivos de produção ≤ 100 linhas. Seis arquivos de teste passam de 100 linhas (ressalva 4). Comentários só em `global-setup.ts` e em `vite-env.d.ts` (diretiva do Vite). |
| `node.md` (npm, lock files, `.env`) | OK | `package-lock.json` por aplicativo; `.env.example` versionado. |
| `code-standards.md` (backend) | OK | Nenhum arquivo de produção acima de 150 linhas. Teste acima de 200 linhas corrigido (problema 1). Sem Mapper, sem import curinga e sem nome totalmente qualificado. Um único comentário em `TermNormalizer.java`, que explica a lista de sufixos, como a regra permite. |
| `java.md` | OK | Java 25 com enforcer `[25,26)`. Sem `System.out` nem `printStackTrace`. |
| `clean-architecture.md` | OK | Dependência só `app → domain`; casos de uso e portas no `domain`; gateways Mongo e controllers no `app`. |
| `spring-rest-docs.md` | OK | Nenhum `io.swagger` em `src/main`. A API tem testes `*DocumentationTest` para cada recurso, executados no Failsafe. |
| `logs.md` | OK | Falhas de banco registradas com a mensagem sanitizada (`[REMOVIDO]`). Os `ERROR` vistos na saída do build vêm dos testes de falha, que são cenários esperados. |
| `maven.md` | OK | Wrapper, enforcer, Surefire e Failsafe separados por tag, JaCoCo com `check`. |
| `unit-tests.md` / `e2e-tests.md` (backend) | OK | Cobertura de 100% de linhas e ramificações verificada pelo `jacoco:check` em `domain` e `app`. |
| `tests-frontend.md` / `unit-tests-frontend.md` / `e2e-tests-frontend.md` | OK | Cobertura acima de 80% em todas as métricas; E2E em `e2e/` com Playwright e fixtures pela API. |

## Aderência à TechSpec
Conferi por amostragem: rotas, ausência de `PUT`, índices, separação de módulos e rastreabilidade das suítes. Não reli os 1.832 linhas da TechSpec ponto a ponto. A validação funcional dos critérios é do QA (`qa.md`, 23 de 23 critérios).

| Decisão Técnica | Implementado | Observações |
|-----------------|--------------|-------------|
| Módulos Maven `domain` e `app`, com `app → domain` | SIM | Verificado pelos POMs e pelos imports. |
| Alterações por `PATCH` com JSON Merge Patch, sem `PUT` | SIM | Há `@PatchMapping` com `application/merge-patch+json` em produtos, componentes, sistemas e integrações. Nenhum `@PutMapping`. |
| Recursos `/products`, `/components`, `/systems`, `/integrations`, `/dictionary`, `/products/{name}/graph` e `/search` | SIM | Todos os controllers existem, com teste de documentação. |
| Índices criados pela aplicação na inicialização | SIM | `MongoIndexConfiguration`, com `MongoIndexConfigurationIT`. |
| Regras de domínio no `domain` e unicidade reforçada por índice único | SIM | Cobertas por testes de unidade, de integração e E2E. |
| Erros em `ProblemDetail` com a extensão `code` | SIM | Handlers por status (400, 404, 409, 422, 503), com testes. |
| Desenho C4 e exportações geradas no navegador | SIM | `frontend/src/c4/` e `components/c4/`. Os E2E de C4 e exportação passam. |
| Frontend só acessa o backend por `services/` | SIM | Nenhum `fetch` fora de `services/`. |

## Tarefas verificadas
| Tarefa | Status | Observações |
|------|--------|-------------|
| 1.0 Fundação do backend | COMPLETA | Build Maven, enforcer, JaCoCo e índices. |
| 2.0 Núcleo do domínio | COMPLETA | Modelos, exceções, portas e tradução de erros, com testes. |
| 3.0 Dicionário, produtos e componentes | COMPLETA | Casos de uso e gateways, com testes de unidade e de integração. |
| 4.0 Sistemas, integrações, grafo e busca | COMPLETA | Casos de uso e gateways, com testes de unidade e de integração. |
| 5.0 API de dicionário, produtos e componentes | COMPLETA | Controllers e testes de documentação. |
| 6.0 API de sistemas, integrações, grafo e busca | COMPLETA | Controllers e testes de documentação. |
| 7.0 E2E da API e build completo | COMPLETA | 13 classes `e2e`; `./mvnw verify` verde. |
| 8.0 Fundação do frontend | COMPLETA | Tipos, services, hooks e autocompletar. |
| 9.0 Telas de produtos, componentes e dicionário | COMPLETA | Views com testes. |
| 10.0 Telas de sistema, integrações e busca | COMPLETA | Views com testes. |
| 11.0 Desenho C4 e exportações | COMPLETA | Funções puras de `c4/` e a view testadas; `DiagramCanvas.tsx` e `flowTypes.ts` têm 0% no unitário e são cobertos pelos E2E, como a regra prevê. |
| 12.0 E2E da interface | COMPLETA | 14 testes Playwright passam. |

## Testes
Comandos executados, com o JDK 25.0.2. O JDK padrão da máquina é o 26, que o enforcer recusa de propósito.

| Comando | Resultado |
|---------|-----------|
| `cd backend && ./mvnw verify` (antes e depois das correções) | BUILD SUCCESS. Surefire: 260 testes no `domain` e 256 no `app`. Failsafe: 219 (integração, documentação e E2E). `jacoco:check` nos dois módulos: "All coverage checks have been met". |
| `cd frontend && npm run lint` | Sem erros. |
| `cd frontend && npm run typecheck` | Sem erros. |
| `cd frontend && npm run test` | 45 arquivos e 227 testes passando. |
| `cd frontend && npm run build` | Concluído. Aviso do rolldown sobre a diretiva `"use no memo"`, sem efeito. |
| `cd e2e && npm test` | 14 de 14 passando (4 workers, 11,5 s). |

- Total de testes: 982 (260 + 256 + 219 no backend, 227 no frontend, 14 no E2E da interface)
- Passando: 982
- Falhando: 0
- Cobertura:
  - Backend: 100% de linhas e ramificações por módulo, verificado pelo `jacoco:check` (meta atendida).
  - Frontend: 98,49% das instruções, 94,27% das ramificações, 98,34% das funções e 98,72% das linhas (meta de 80% atendida).

Ambiente isolado desta revisão: MongoDB 8.0.40 no contêiner `review-catalog-mongo` (porta 3300), backend dos E2E na 3020 e frontend na 5120, via um `e2e/.env` temporário. Nada usou o banco de desenvolvimento (27017). Ao final, removi o contêiner e o `.env` e confirmei que as portas ficaram livres.

## Problemas encontrados
| Severidade | Arquivo | Linha | Descrição | Sugestão |
|------------|---------|-------|-----------|----------|
| Média (corrigido) | `backend/domain/src/test/java/com/nuclea/catalog/support/InMemoryCatalog.java` | 1 | Tinha 214 linhas; o limite para testes é 200 (`code-standards.md`). | Extraí o fake do dicionário para `InMemoryDictionaryGateway.java`. O arquivo ficou com 170 linhas. |
| Baixa (corrigido) | `frontend/src/hooks/useListNavigation.ts` | 20 | O hook tinha 35 linhas, com linhas em branco dentro da função (limite de 30). | Extraí `shouldIgnoreKey` e `reset`, e removi as linhas em branco. |
| Baixa (corrigido) | `frontend/src/hooks/useAutocomplete.ts` | 26 | O hook tinha 33 linhas, com linhas em branco dentro da função. | Removi as linhas em branco e inverti a guarda de `choose`. |
| Baixa (ressalva) | Seis arquivos `*.test.tsx` em `frontend/src/views/` | — | Passam de 100 linhas: `IntegrationsView` 170, `SystemView` 151, `ComponentFormView` 146, `ProductDetailView` 108, `DiagramView` 104 e `SearchView` 103. A regra cita arquivos `.ts`; para testes `.tsx` ela é ambígua. | Dividir por cenário (por exemplo, `*.errors.test.tsx`). Não bloqueia. |
| Baixa (ressalva) | `app` (`SystemRequest`, `SystemComponentRequest`) | — | O Hibernate Validator avisa (`HV000271`) que `@Valid` em contêiner (`List`) está obsoleto. | Mover para o argumento de tipo: `List<@Valid X>`. |
| Baixa (ressalva) | `frontend/src/views/integrations/IntegrationsView.tsx`, `views/systems/SystemView.tsx` | 18 | Ramificação sem teste (cobertura de funções de 50%). Está acima da meta de 80% do projeto. | Cobrir o caminho no teste da view, na próxima alteração do arquivo. |

## Pontos positivos
- Fronteiras limpas: o `domain` não importa Spring, driver nem Jackson, e as conversões ficam em `toDomain`/`fromDomain`.
- Cobertura de 100% por módulo no backend, imposta pelo build (`jacoco:check`), e não só reportada.
- Os logs de falha de banco sanitizam a mensagem original, e os testes provam isso.
- Documentação da API gerada por testes, sem anotações do Swagger.
- A pirâmide de testes é respeitada: muitos unitários, integração contra MongoDB real e poucos E2E de alto valor.
- Os E2E da interface usam dados exclusivos por teste, criados pela API, e passam em paralelo.

## Recomendações
- Registrar na documentação do projeto (por exemplo, no `AGENTS.md`) que o Maven exige JDK 25 e que o JDK 26 padrão da máquina é recusado. Hoje isso só aparece como erro do enforcer.
- Corrigir o aviso `HV000271` antes de uma atualização do Hibernate Validator que o transforme em erro.
- Dividir os testes de view mais longos, se a equipe entender que o limite de 100 linhas vale para `.tsx`.
- Esclarecer em `code-standards-frontend.md` se o limite de 100 linhas se aplica a arquivos de teste.

## Conclusão
A funcionalidade está implementada conforme as rules e as tarefas, e todos os testes aplicáveis passam. O backend cumpre 100% de cobertura de linhas e ramificações. O frontend passa de 94% em todas as métricas, e os 14 E2E da interface passam. Corrigi as três violações de padrão que encontrei e repeti as validações depois disso. As ressalvas restantes são de baixa severidade e não bloqueiam. Veredito: **APROVADO COM RESSALVAS**.

As correções ainda não foram commitadas: estão no working tree (`InMemoryCatalog.java`, o novo `InMemoryDictionaryGateway.java`, `useAutocomplete.ts` e `useListNavigation.ts`).
