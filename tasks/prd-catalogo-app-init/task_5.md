# Tarefa 5.0: API HTTP de dicionário, produtos e componentes: controllers, composição e documentação

## Visão geral

Expõe pela API HTTP os casos de uso de dicionário, produtos e componentes: controllers, DTOs de requisição e resposta, adaptadores de JSON Merge Patch (`ProductMergePatch` e `ComponentMergePatch`), composição dos casos de uso com os gateways e documentação com Spring REST Docs. A composição usa gateways das tarefas 3.0 e 4.0: a edição de componente lê os sistemas, e a exclusão lê os usos.

- **Onda:** 4. **Depende de:** 3.0 e 4.0. **Paralela com:** 6.0.
- **Worktree:** `task/5-api-dicionario-produtos-componentes` em `../catalog-nuclea-worktrees/task-5`.
- **Entrega:** endpoints de `/dictionary`, `/products` (exceto o grafo) e `/components` funcionando com o contexto completo, documentados em `dictionary.adoc`, `products.adoc` e `components.adoc`; `./mvnw verify` verde.

<skills>
### Conformidade com skills

- `executar-task`: executa esta tarefa na worktree indicada.
- `react`, `impeccable` e `aws-ec2-lab` não se aplicam.
</skills>

<rules>
### Conformidade com o AGENTS.md e as rules

Leitura obrigatória do `AGENTS.md` e de todas as rules em `.agents/rules/`. As mais relevantes para esta tarefa:

- `spring-rest-docs.md`: **nenhuma anotação Swagger/OpenAPI**; testes `<Controller>DocumentationTest` com `@WebMvcTest`, `@AutoConfigureRestDocs` e a tag `integration`; modo estrito de campos; `.optional()` só nos campos omissíveis; `Location` documentado no `201`; identificadores em kebab-case (`products/criar`); dados sintéticos (`pcr`, `connector-cd-plugin`, `db-firp-core`, `atlante`, `jboss`); exemplos e tabelas só dos snippets.
- `clean-architecture.md`: controllers só com o protocolo, delegando aos contratos de caso de uso; composição em `app/config`, uma classe `*Configuration` por funcionalidade, expondo os contratos.
- `code-standards.md` e `java.md`: `toDomain`/`fromDomain` nos DTOs, `@JsonProperty` para snake_case, Bean Validation nos campos obrigatórios, wrappers para opcionais, sem Mapper.
- `logs.md`: requisições bem-sucedidas e recusas previstas não geram `INFO` nem `ERROR`; entradas externas neutralizadas antes de qualquer log.
- `unit-tests.md`: DTOs e adaptadores de `PATCH` testados sem Spring; testes com contexto marcados com `integration`.

Desvios: nenhum.
</rules>

<requirements>
- `GET /dictionary/suggestions` (`category` repetível, `prefix`, `limit`), `GET /dictionary/terms`, `POST /dictionary/terms` (`201` termo novo, `200` variação de termo existente, `409` chave em uso) e `GET /dictionary/terms/{id}`; `match_keys` nunca exposto (RF16 a RF19).
- `GET /products` (`include_inactive`), `POST /products` (`201` com `Location`), `GET /products/{name}` e `PATCH /products/{name}`, inclusive `active`; sem `DELETE` (RF1, RF2, RF31).
- `GET /components` (`type`), `POST /components`, `GET /components/{name}`, `PATCH /components/{name}`, `DELETE /components/{name}` e `GET /components/{name}/usages` (RF3 a RF7, RF32).
- `PATCH` com `application/merge-patch+json` ou `application/json`: identificador divergente ou `null` em campo obrigatório responde `400`; lista alterada enviada completa; resposta `200` com o recurso completo e normalizado (D-22, D-23).
- Respostas sem campos nulos ou vazios, com `active: false` presente (D-21).
</requirements>

## Subtarefas

- [ ] 5.1 Criar os DTOs de `entrypoint/model/dictionary`, `entrypoint/model/products` e `entrypoint/model/components`, com `toDomain`/`fromDomain`, `@JsonProperty` e Bean Validation, reutilizando os tipos de extensão criados na tarefa 2.0.
- [ ] 5.2 Criar `ProductMergePatch` e `ComponentMergePatch`, que implementam as portas `ProductPatch` e `ComponentPatch` sobre o `JsonMergePatch` da tarefa 1.0: serializam o atual com o DTO de resposta, aplicam o corpo, recusam a troca do identificador e convertem o resultado no DTO de requisição validado.
- [ ] 5.3 Criar `DictionaryController`, `ProductController` e `ComponentController` em `entrypoint/{dictionary,products,components}`.
- [ ] 5.4 Criar `DictionaryConfiguration`, `ProductConfiguration` e `ComponentConfiguration` em `app/config`, compondo os casos de uso das tarefas 2.0 e 3.0 com os gateways das tarefas 3.0 e 4.0.
- [ ] 5.5 Escrever os testes de documentação e preencher `dictionary.adoc`, `products.adoc` e `components.adoc` com o texto escrito à mão (nome como identificador, duas formas de stack, normalização do dicionário, edição em uso e recusas) e os `include` dos snippets.
- [ ] 5.6 Executar `grep -rn "io.swagger" app/src/main domain/src/main` (vazio), `./mvnw -pl app -am verify -Dit.groups=integration -Djacoco.haltOnFailure=false` e `./mvnw verify`, conferindo os snippets em `app/target/generated-snippets` e as seções no HTML de `app/target/generated-docs`.

## Detalhes de implementação

- Contratos, parâmetros, status e exemplos: TechSpec, seção *Endpoints da API* (`/products`, `/components` e `/dictionary`).
- Fluxo do `PATCH`: seções *Visão dos componentes* (*Fluxo de uma alteração parcial*) e *Alteração parcial (`PATCH`)*.
- Formatos: seção *Modelos de dados* (`Product`, `CatalogComponent`, `ComponentUsages` e `DictionaryTerm`); códigos de erro em `ProblemDetail` — envelope de erro, já traduzidos pela tarefa 2.0.
- Os testes de documentação usam o suporte de REST Docs da tarefa 1.0 (pré-processadores e descritores de `ProblemDetail`), verificam os campos omitidos com `jsonPath(...).doesNotExist()` e documentam o corpo de `PATCH` só com os campos enviados.
- `GET /products/{name}/graph` fica na tarefa 6.0, no `GraphController`.

## Critérios de aceitação relacionados

- CA-01
- CA-02
- CA-03
- CA-04
- CA-11
- CA-12
- CA-14
- CA-21
- CA-23

## Testes da tarefa

### Testes de unidade

- [ ] TU-24 (parte desta tarefa) — `ComponentRequest`/`Response` e `ProductRequest`/`Response`: `toDomain`/`fromDomain` preservam formas e nulabilidade.
- [ ] TU-40 (parte desta tarefa) — `ProductMergePatchTest` e `ComponentMergePatchTest`: aplicam o corpo ao recurso atual; `{ "label": ... }` muda só o rótulo; `info.language.version` muda só a versão e preserva `language.name` e `stack`; identificador divergente e `null` em campo obrigatório são recusados.

### Testes de integração

- [ ] TI-12 — `ProductControllerDocumentationTest`: listar, criar (`201` com `Location`), consultar, alterar só o rótulo (`PATCH`), desativar, `404` e `409`.
- [ ] TI-13 — `ComponentControllerDocumentationTest`: as duas formas de stack, cada `info`, `PATCH` só da descrição, nome em uso, exclusão em uso, usos e `chosen-version-in-use`.
- [ ] TI-16 — `DictionaryControllerDocumentationTest`: sugestões (prefixo, exato, vazio), listar, criar (`201`, `200` variação, `409`).

## Arquivos relevantes

- `backend/app/src/main/java/com/nuclea/catalog/entrypoint/{dictionary,products,components}/`
- `backend/app/src/main/java/com/nuclea/catalog/entrypoint/model/{dictionary,products,components}/`
- `backend/app/src/main/java/com/nuclea/catalog/config/{DictionaryConfiguration,ProductConfiguration,ComponentConfiguration}.java`
- `backend/app/src/docs/asciidoc/{dictionary,products,components}.adoc`
- `backend/app/src/test/java/com/nuclea/catalog/entrypoint/{dictionary,products,components}/`
