# Tarefa 6.0: API HTTP de sistemas, integrações, grafo e busca: controllers, composição e documentação

## Visão geral

Expõe pela API HTTP os casos de uso de sistemas, integrações, grafo e busca: controllers, DTOs de requisição e resposta, adaptadores de JSON Merge Patch (`SystemMergePatch` e `IntegrationMergePatch`), composição dos casos de uso com os gateways e documentação com Spring REST Docs. A composição usa gateways das tarefas 3.0 e 4.0: sistemas, integrações e grafo leem produtos e componentes, e a busca resolve a tecnologia no dicionário.

- **Onda:** 4. **Depende de:** 3.0 e 4.0. **Paralela com:** 5.0.
- **Worktree:** `task/6-api-sistemas-integracoes-grafo-busca` em `../catalog-nuclea-worktrees/task-6`.
- **Entrega:** endpoints de `/systems`, `/integrations`, `/products/{name}/graph` e `/search` funcionando com o contexto completo, documentados em `systems.adoc`, `integrations.adoc`, `graph.adoc` e `search.adoc`; `./mvnw verify` verde.

<skills>
### Conformidade com skills

- `executar-task`: executa esta tarefa na worktree indicada.
- `react`, `impeccable` e `aws-ec2-lab` não se aplicam.
</skills>

<rules>
### Conformidade com o AGENTS.md e as rules

Leitura obrigatória do `AGENTS.md` e de todas as rules em `.agents/rules/`. As mais relevantes para esta tarefa:

- `spring-rest-docs.md`: **nenhuma anotação Swagger/OpenAPI**; testes `<Controller>DocumentationTest` com `@WebMvcTest`, `@AutoConfigureRestDocs` e a tag `integration`; modo estrito; documentar a versão escolhida por produto, os nós (`type`, `info.kind`) e as arestas (`description`, `mode`, `protocol`) do grafo, os filtros da busca, como eles se combinam e o campo de origem da versão; `.optional()` em `version`, `stack` do item de sistema e `permission` da integração.
- `clean-architecture.md`: controllers só com o protocolo; o grafo não tem lógica de desenho; composição em `app/config`, uma `*Configuration` por funcionalidade.
- `code-standards.md` e `java.md`: `toDomain`/`fromDomain` nos DTOs, `@JsonProperty` para snake_case (`origin_id`, `destination_id`, `pending_choices`, `available_versions`, `include_inactive`), Bean Validation, sem Mapper.
- `logs.md`: requisições bem-sucedidas e recusas previstas sem `INFO` nem `ERROR`; filtros da busca neutralizados antes de qualquer log.
- `unit-tests.md`: DTOs e adaptadores de `PATCH` testados sem Spring; testes com contexto marcados com `integration`.

Desvios: nenhum.
</rules>

<requirements>
- `POST /systems`, `GET /systems/{product}` (com `pending_choices`) e `PATCH /systems/{product}` com a lista completa de componentes (RF8 a RF11, RF32, RF33, D-23).
- `GET /integrations` (`product` obrigatório), `POST /integrations`, `GET /integrations/{id}`, `PATCH /integrations/{id}` e `DELETE /integrations/{id}`; `id` como texto hexadecimal (RF12 a RF15).
- `GET /products/{name}/graph`: produto completo, nós e arestas; produto sem sistema só com `product`; `404` para produto inexistente; produto desativado com `product.active: false` (RF21, RF22, RF24, RF27, RF31).
- `GET /search` com `product`, `component`, `technology`, `version` e `include_inactive` combinados por "e"; `400` para `version` sem `technology`; resultado vazio como `{}` (RF28 a RF30).
- `PATCH` com `application/merge-patch+json` ou `application/json`: identificador divergente ou `null` em campo obrigatório responde `400`; resposta `200` com o recurso completo (D-22).
- Respostas sem campos nulos ou vazios (D-21).
</requirements>

## Subtarefas

- [x] 6.1 Criar os DTOs de `entrypoint/model/systems`, `entrypoint/model/integrations`, `entrypoint/model/graph` e `entrypoint/model/search`, com `toDomain`/`fromDomain`, `@JsonProperty` e Bean Validation, reutilizando os tipos de extensão criados na tarefa 2.0.
- [x] 6.2 Criar `SystemMergePatch` e `IntegrationMergePatch`, que implementam as portas `SystemPatch` e `IntegrationPatch` sobre o `JsonMergePatch` da tarefa 1.0: lista de componentes substituída inteira, `null` em `description` ou `permission` removendo o campo, `product` e `id` imutáveis.
- [x] 6.3 Criar `SystemController`, `IntegrationController`, `GraphController` (rota `/products/{name}/graph`) e `SearchController` em `entrypoint/{systems,integrations,graph,search}`.
- [x] 6.4 Criar `SystemConfiguration`, `IntegrationConfiguration`, `GraphConfiguration` e `SearchConfiguration` em `app/config`, compondo os casos de uso das tarefas 2.0 e 4.0 com os gateways das tarefas 3.0 e 4.0.
- [x] 6.5 Escrever os testes de documentação e preencher `systems.adoc`, `integrations.adoc`, `graph.adoc` e `search.adoc` com o texto escrito à mão (escolha de versões por produto, pendências, regras de integridade e suas recusas, grafo e filtros da busca) e os `include` dos snippets.
- [x] 6.6 Executar `grep -rn "io.swagger" app/src/main domain/src/main` (vazio), `./mvnw -pl app -am verify -Dit.groups=integration -Djacoco.haltOnFailure=false` e `./mvnw verify`, conferindo os snippets e as seções no HTML gerado.

## Detalhes de implementação

- Contratos, parâmetros, status e exemplos: TechSpec, seção *Endpoints da API* (`/systems`, `/integrations`, `/products/{name}/graph` e `/search`).
- Comparação da lista do sistema e semântica do `PATCH`: seção *Alteração parcial (`PATCH`)* e decisões D-22 e D-23.
- Formatos: seção *Modelos de dados* (`ProductSystem`, `Integration`, `ProductGraph` e `SearchResult`); códigos de erro em `ProblemDetail` — envelope de erro, já traduzidos pela tarefa 2.0.
- Os testes de documentação usam o suporte de REST Docs da tarefa 1.0 e verificam os campos omitidos com `jsonPath(...).doesNotExist()`.

## Critérios de aceitação relacionados

- CA-05
- CA-06
- CA-07
- CA-09
- CA-10
- CA-15
- CA-18
- CA-19
- CA-20
- CA-21
- CA-22

## Testes da tarefa

### Testes de unidade

- [x] TU-24 (parte desta tarefa) — `SystemRequest`/`Response`, `IntegrationRequest`/`Response`, `SearchResponse` e `GraphResponse`: `toDomain`/`fromDomain` preservam formas e nulabilidade.
- [x] TU-40 (parte desta tarefa) — `SystemMergePatchTest` e `IntegrationMergePatchTest`: aplicam o corpo ao recurso atual; identificador divergente e `null` em campo obrigatório são recusados.

### Testes de integração

- [x] TI-14 — `SystemControllerDocumentationTest`: criar, consultar com pendências, `PATCH` com a lista completa (componente a mais, a menos e com a versão alterada), segundo sistema, versão indisponível, escolha pendente, componente repetido, componente com integrações.
- [x] TI-15 — `IntegrationControllerDocumentationTest`: criar, listar, consultar, `PATCH` só da descrição, excluir, fora do produto, repetida, permissão, produto desativado.
- [x] TI-17 — `GraphControllerDocumentationTest`: grafo completo, produto sem sistema e `404`.
- [x] TI-18 — `SearchControllerDocumentationTest`: filtros combinados, origem da versão, vazio e `400`.

## Arquivos relevantes

- `backend/app/src/main/java/com/nuclea/catalog/entrypoint/{systems,integrations,graph,search}/`
- `backend/app/src/main/java/com/nuclea/catalog/entrypoint/model/{systems,integrations,graph,search}/`
- `backend/app/src/main/java/com/nuclea/catalog/config/{SystemConfiguration,IntegrationConfiguration,GraphConfiguration,SearchConfiguration}.java`
- `backend/app/src/docs/asciidoc/{systems,integrations,graph,search}.adoc`
- `backend/app/src/test/java/com/nuclea/catalog/entrypoint/{systems,integrations,graph,search}/`
