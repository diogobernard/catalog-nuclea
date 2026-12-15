# Tarefa 7.0: Testes E2E da API e build completo do backend

## Visão geral

Comprova pela API pública, com o MongoDB do Testcontainers, as jornadas e as regras de domínio de todo o backend (`E2E-01` a `E2E-09`). Fecha o backend com o `./mvnw verify` completo: as quatro suítes, 100% de cobertura de linhas e ramificações em `domain` e `app` e a documentação gerada com todas as seções.

- **Onda:** 5. **Depende de:** 5.0 e 6.0. **Paralela com:** as tarefas de frontend ainda abertas.
- **Worktree:** `task/7-e2e-api` em `../catalog-nuclea-worktrees/task-7`.
- **Entrega:** suíte `e2e` verde e o build completo do backend verificado, pronto para a tarefa 12.0.

<skills>
### Conformidade com skills

- `executar-task`: executa esta tarefa na worktree indicada.
- `executar-review` e `executar-qa`: o backend fica pronto para revisão e QA ao fim desta tarefa.
- `react`, `impeccable` e `aws-ec2-lab` não se aplicam.
</skills>

<rules>
### Conformidade com o AGENTS.md e as rules

Leitura obrigatória do `AGENTS.md` e de todas as rules em `.agents/rules/`. As mais relevantes para esta tarefa:

- `e2e-tests.md`: `@SpringBootTest(webEnvironment = RANDOM_PORT)`, cliente HTTP real, MongoDB por Testcontainers com a imagem do `compose.yaml`, índices criados pela aplicação, tag `e2e`, testes em `app/src/test/java/com/nuclea/catalog/e2e/`, dados preparados pela API com nomes exclusivos, sem `Thread.sleep`, e concorrência verificada só pelo resultado garantido.
- `unit-tests.md` e `maven.md`: Failsafe com `it.groups`, JaCoCo combinando as suítes no `app` e nenhum `-DskipTests` para declarar o build verde.
- `spring-rest-docs.md`: HTML em `app/target/generated-docs` com todas as seções e nenhum `io.swagger` em `src/main`.
- `logs.md`: recusas previstas sem `ERROR` nem stack trace; nenhuma URI ou credencial em logs e relatórios.

Desvios: nenhum.
</rules>

<requirements>
- Cobrir pela API as jornadas da rule `e2e-tests.md`: produtos, componentes, exclusão de componente em uso, sistemas, integrações, dicionário, grafo e busca, mais a desativação de produto (CA-21).
- Toda recusa devolve o status e o `code` da TechSpec e um `ProblemDetail` cujo `detail` diz o que impediu a ação e como resolver.
- Cada `PATCH` exercitado muda só o atributo enviado; o recurso consultado depois é igual ao anterior, exceto naquele atributo (D-22).
- Respostas e documentos sem campos nulos ou vazios; `active: false` presente (D-21).
- Dados criados na ordem de cadastro: termos, produto, componentes, sistema e integrações (D-24).
</requirements>

## Subtarefas

- [x] 7.1 Criar o suporte dos E2E da API em `app/src/test/java/com/nuclea/catalog/e2e/`: cliente HTTP real sobre a porta aleatória e fixtures que criam termos, produtos, componentes, sistemas e integrações pela API, com nomes exclusivos por teste.
- [x] 7.2 Implementar as jornadas de produtos, componentes e exclusão em uso (E2E-01 a E2E-03).
- [x] 7.3 Implementar as jornadas de sistemas e integrações (E2E-04 e E2E-05), incluindo as gravações simultâneas e a pendência gerada pela edição do componente.
- [x] 7.4 Implementar as jornadas de dicionário, grafo, busca e produto desativado (E2E-06 a E2E-09).
- [x] 7.5 Verificar pelo cliente do MongoDB só o que a resposta pública não mostra: campos em snake_case, ausência de campos vazios e sinônimos gravados.
- [x] 7.6 Executar `./mvnw -pl app -am verify -Dit.groups=e2e -Djacoco.haltOnFailure=false` e, por fim, `./mvnw verify`, registrando o número de testes de cada suíte, os percentuais de cobertura de `domain` e `app` e as seções do HTML gerado.

## Detalhes de implementação

- Jornadas e resultados esperados: TechSpec, seção *Abordagem de testes*, *Testes E2E* (`E2E-01` a `E2E-09`) e a nota sobre os E2E da API.
- Ordem de cadastro e recusas por dependência ausente: seção *Ordem de cadastro*.
- Status e códigos: seção *Modelos de dados*, `ProblemDetail` — envelope de erro; contratos em *Endpoints da API*.
- Se a cobertura de 100% falhar por código só exercitado nos E2E, corrigir com testes da camada adequada, não com exclusões.

## Critérios de aceitação relacionados

- CA-01
- CA-02
- CA-03
- CA-04
- CA-05
- CA-06
- CA-07
- CA-08
- CA-09
- CA-10
- CA-11
- CA-12
- CA-13
- CA-14
- CA-15
- CA-18
- CA-19
- CA-20
- CA-21
- CA-22
- CA-23

## Testes da tarefa

### Testes E2E

- [x] E2E-01 — API, jornada de produto: criar (`201` + `Location`), consultar, listar, `PATCH` só do `label`, `PATCH {}`, `null` em campo obrigatório, desativar e ocultar da lista, reativar.
- [x] E2E-02 — API, componentes: aplicação com as duas formas, banco e fila com `technology`, `kind` e `version`, `_id` exposto como `name`, nome em uso `409`; `PATCH` só da `description`, só de `info.language.version` e da stack completa com uma versão a mais no atlante; `description: null`.
- [x] E2E-03 — API, exclusão de componente em uso recusada com produtos e integrações.
- [x] E2E-04 — API, sistemas: segundo sistema `409`; atlante 4 `422` com disponíveis; sem escolha `422` com pendência; mesmo componente em dois produtos com versões distintas; `PATCH` com a lista completa incluindo um componente, retirando outro e alterando a versão de um terceiro; componente repetido na lista `422`; retirada de componente com integrações `409`; nova tecnologia variável no componente gera `pending_choices`, exigida no `PATCH` seguinte do sistema; remover versão escolhida `409 chosen-version-in-use`.
- [x] E2E-05 — API, integrações: destino fora `422`; repetida `409`; banco só com `read`/`write`; gravações simultâneas, uma aceita; `PATCH` só da `description`; troca do destino para fora do sistema `422`.
- [x] E2E-06 — API, dicionário: `post` sugere `postgres`; `postgresDB`, `postgres DB` e `POSTGRES` gravam `postgres` e viram sinônimos; `DB2` grava `db2`; `postgis` não corresponde; termo novo passa a ser sugerido.
- [x] E2E-07 — API, grafo com nós (`type`, `kind`) e arestas (`description`, `mode`, `protocol`); produto inexistente `404`.
- [x] E2E-08 — API, busca: atlante 1 só produtos com 1; jboss com `source=component`; filtros combinados.
- [x] E2E-09 — API, produto desativado: sistema e integrações `409 product-inactive`; fora da busca por padrão e presente com `include_inactive`; grafo com `product.active: false`.

## Arquivos relevantes

- `backend/app/src/test/java/com/nuclea/catalog/e2e/`
- `backend/app/target/site/jacoco/` e `backend/domain/target/site/jacoco/` (relatórios, não versionados)
- `backend/app/target/generated-docs/` (HTML, não versionado)
