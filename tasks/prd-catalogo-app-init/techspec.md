# Especificação técnica

> Catálogo de aplicações — versão 1. Requisitos, objetivos e escopo estão no [PRD](prd.md); modelo de dados, regras de domínio e comandos estão no [`AGENTS.md`](../../AGENTS.md). Esta TechSpec registra as decisões técnicas, os contratos e os testes. Itens marcados com *(premissa)* foram assumidos e podem ser revistos sem impacto na arquitetura.

## Resumo

A solução é composta por dois aplicativos independentes no repositório. O **backend** é uma API HTTP em Java 25 (JDK 25) e Spring Boot 4, construída com **Maven** pelo Maven Wrapper, em dois módulos de um reator Maven: `domain`, com os modelos, as regras de domínio, a normalização do dicionário, a montagem do grafo e os casos de uso, sem Spring; e `app`, com os controllers, a tradução de erros para `ProblemDetail`, os gateways Spring Data MongoDB e a composição. Todas as regras de integridade do `AGENTS.md` são verificadas uma única vez no `domain`. Os índices únicos do MongoDB reforçam as regras de unicidade sob concorrência, e o adaptador traduz `DuplicateKeyException` para a exceção do domínio. O **frontend** em React, TypeScript, Vite e Tailwind consome a API por `services/` e `hooks/`. Ele desenha o diagrama C4 a partir do grafo JSON do backend, com React Flow e layout ELK, e gera no navegador todas as exportações: PNG e SVG com html-to-image; Mermaid C4 e flowchart, XML do draw.io, JSON, Structurizr DSL e C4-PlantUML com conversores próprios em `src/c4/`.

As principais decisões são estas:

- O produto é identificado pela sigla imutável, exposta como `name`; o nome de exibição fica em `label`, que pode ser editado.
- Produtos não são excluídos, só desativados. Um produto desativado fica oculto e somente leitura.
- O dicionário normaliza termos por uma forma de comparação calculada no `domain` e gravada no campo indexado `match_keys`. Assim, o autocompletar e a normalização viram consultas exatas ou por prefixo no índice, sem carregar categorias inteiras.
- A edição de um componente em uso é aceita. Uma tecnologia nova com `available_versions` deixa a escolha pendente nos sistemas afetados, e a remoção de uma versão que algum produto escolheu é recusada.
- Não há transações: as escritas são ordenadas para nunca deixar referências quebradas.

A implementação segue a ordem de dependência dos dados: fundação, dicionário, produtos, componentes, sistemas, integrações, grafo e busca, frontend e E2E da interface.

## Arquitetura do sistema

### Visão dos componentes

Todos os componentes são novos: o repositório contém hoje somente documentação, rules e skills.

```text
Navegador ──► frontend (Vite :5173) ──fetch(VITE_API_URL)──► backend app (:8080) ──► MongoDB (:27017, banco catalog)
               views → hooks → services                       entrypoint → usecase (domain) → gateway (domain)
               view do desenho → c4 → components/c4                                             ↓ implementação
                                                                                   gateway/mongo (app) → Spring Data
```

**Backend — módulo `domain`** (`backend/domain`, pacote `com.nuclea.catalog`, sem Spring, Jackson ou driver):

| Componente | Pacote | Função |
| --- | --- | --- |
| `Product` | `model/product` | Sigla (`name`), `label`, segmentação, subsegmentação e `active`; valida o formato da sigla e exige produto ativo para alterar sistema e integrações. |
| `CatalogComponent`, `ComponentType`, `ComponentKind`, `ComponentInfo` (`ApplicationInfo`, `ResourceInfo`, `ExternalInfo`), `Language`, `StackItem` (`FixedVersion`, `AvailableVersions`) | `model/component` | Componente e invariantes de forma: `type` × `info.kind`, item de stack com `version` **ou** `available_versions`, versões em texto. |
| `ComponentUsages` | `model/component` | Produtos e integrações que usam um componente. |
| `ProductSystem`, `SystemComponent`, `ChosenVersion`, `PendingChoice` | `model/system` | Composição do produto; aplica as regras 1 a 3 e calcula as escolhas pendentes. |
| `Integration`, `IntegrationMode`, `Permission` | `model/integration` | Aresta do produto; aplica a permissão em integrações com banco e exige origem diferente do destino. |
| `DictionaryTerm`, `DictionaryCategory`, `TermNormalizer`, `DictionaryKey`, `ControlledValue` | `model/dictionary` | Termo, categorias, forma de comparação, `match_keys`, derivação da chave a partir do rótulo. |
| `ProductGraph`, `GraphNode`, `GraphEdge`, `TechnologyVersion`, `VersionSource`, `ProductGraphAssembler` | `model/graph` | Grafo do produto (nós e arestas) sem lógica de desenho. |
| `SearchFilters`, `SearchCandidate`, `SearchResult`, `SearchResultItem`, `SearchResultAssembler` | `model/search` | Filtros, candidatos do gateway e resultado com a origem de cada versão. |
| Casos de uso | `usecase/<funcionalidade>` | Porta de entrada e implementação por operação (ver [Principais interfaces](#principais-interfaces)). |
| `ControlledValueResolver` | `usecase/validations` | Política compartilhada: resolve valores controlados no dicionário e devolve os sinônimos a registrar. |
| Gateways | `gateway` | Portas de saída específicas por operação. |
| Exceções | `exception` | Recusas do negócio, sem `HttpStatus`. |

**Backend — módulo `app`** (`backend/app`):

| Componente | Pacote | Função |
| --- | --- | --- |
| `Application` | raiz | Inicialização Spring Boot. |
| `*Configuration` (uma por funcionalidade) | `config` | Compõe os casos de uso do `domain` como beans, expondo seus contratos. |
| `CatalogProperties`, `MongoClientProperties`, `CorsProperties` | `config/properties` | Propriedades tipadas: timeouts do cliente, origens CORS. |
| `MongoClientConfiguration`, `MongoIndexConfiguration` | `config/mongo` | Timeouts do `MongoClient`, criação dos índices na inicialização e registro da configuração sanitizada. |
| `WebConfiguration` | `config` | CORS a partir de `CorsProperties`. |
| Controllers (`ProductController`, `ComponentController`, `SystemController`, `IntegrationController`, `DictionaryController`, `GraphController`, `SearchController`) | `entrypoint/<recurso>` | Protocolo HTTP; delegam aos casos de uso. |
| `ApiExceptionHandler`, `ProblemDetails` | `entrypoint/handlers` | Tradução das exceções para `ProblemDetail` com `code` e extensões. |
| DTOs de requisição e resposta | `entrypoint/model/<recurso>` | Contrato JSON em snake_case, com `toDomain` e `fromDomain`. |
| Gateways Mongo (`MongoProductGateway`, `MongoComponentGateway`, `MongoComponentUsagesGateway`, `MongoSystemGateway`, `MongoIntegrationGateway`, `MongoDictionaryGateway`, `MongoSearchCatalogGateway`) e documentos (`ProductDocument`, `ComponentDocument`, `StackItemDocument`, `SystemDocument`, `IntegrationDocument`, `DictionaryTermDocument`) | `gateway/mongo` | Implementação das portas com `MongoOperations`; conversões; tradução de `DuplicateKeyException` e registro de falhas. |
| `LogSanitizer` | `gateway/mongo` | Remove URIs `mongodb://`/`mongodb+srv://` e credenciais das mensagens do driver antes do log. |

**Frontend** (`frontend/`), conforme [folder-structure.md](../../.agents/rules/folder-structure.md):

| Componente | Local | Função |
| --- | --- | --- |
| Rotas | `src/App.tsx` | Rotas da [tabela de telas](#telas-e-rotas-do-frontend); a tela do desenho é carregada sob demanda (`React.lazy`). |
| Cliente HTTP | `src/services/httpClient.ts` | Lê `import.meta.env.VITE_API_URL` a cada chamada, envia JSON e converte `ProblemDetail` em `ApiError` (com `status`, `code`, `detail` e extensões). |
| Módulos de recurso | `src/services/{products,components,systems,integrations,dictionary,graph,search}.ts` | Uma função por endpoint. |
| Hooks | `src/hooks/` | Carregamento, sucesso e erro (`useProducts`, `useProduct`, `useComponent`, `useSystem`, `useIntegrations`, `useDictionarySuggestions`, `useProductGraph`, `useDiagramLayout`, `useSearch`, `useSubmit`). |
| `DictionaryAutocomplete` | `src/components/` | Combobox acessível (padrão WAI-ARIA *combobox* com *listbox*): sugestões por categoria, teclado, termo final após a normalização e opção "Salvar como termo novo". |
| Componentes de formulário e exibição | `src/components/` | `FormField`, `ProblemAlert` (mensagem da API, `role="alert"`), `StackItemEditor`, `VersionChoiceSelect`, `VersionSourceBadge`, `InactiveProductNotice`, `UsageList`, `DataTable`. |
| Formas C4 | `src/components/c4/` | Nós `ContainerNode`, `ContainerDbNode`, `ContainerQueueNode`, `PersonNode`, `SystemExtNode`, o nó de grupo `SoftwareSystemBoundary` e a aresta `RelEdge`. |
| Lógica do desenho | `src/c4/` | `shapes.ts` (tipo → forma C4), `relLabel.ts`, `toFlowElements.ts`, `layout.ts` (ELK), `identifiers.ts` (aliases seguros), `exporters/` (um arquivo por formato) e `exportImage.ts`. |
| Telas | `src/views/{products,components,systems,integrations,dictionary,diagram,search}/` | Coordenam hooks e componentes. |
| Tipos | `src/types/` | Um tipo por arquivo, espelhando o contrato JSON em snake_case. |

**Testes E2E da interface** (`e2e/`): Playwright com `webServer` que sobe backend e frontend em portas próprias, com fixtures que criam os dados pela API.

**Infraestrutura local**: `backend/compose.yaml` com o MongoDB em versão fixada, porta 27017 e volume nomeado.

**Fluxo de dados de uma gravação** (exemplo: componente):

1. A view envia o formulário por `services/components.ts`.
2. O controller valida o formato do JSON e converte o DTO com `toDomain`.
3. `CreateComponentUseCase` resolve os valores controlados com `ControlledValueResolver` (consulta por `match_keys`), recusa nome em uso e grava com o gateway.
4. Em seguida, o caso de uso registra os sinônimos novos (`$addToSet`) e devolve o componente normalizado.
5. O controller responde `201` com `Location`, e a view exibe o componente com `postgres` no lugar de `POSTGRES`.

**Fluxo do desenho:**

1. A view do desenho chama `GET /products/{name}/graph`.
2. `c4/toFlowElements` mapeia nós e arestas para formas C4, `c4/layout` posiciona os nós com ELK e o React Flow renderiza.
3. As exportações usam o mesmo grafo e as mesmas posições.

## Design de implementação

### Principais interfaces

Cada interface pública fica em arquivo próprio. As assinaturas abaixo resumem os contratos.

Portas de entrada — produtos, componentes e sistemas (`domain/usecase/...`):

```text
CreateProduct          execute(Product) -> Product
UpdateProduct          execute(Product) -> Product                  // sigla imutável; altera label, segmentações e active
FindProduct            execute(String name) -> Optional<Product>
ListProducts           execute(boolean includeInactive) -> List<Product>
CreateComponent        execute(CatalogComponent) -> CatalogComponent
UpdateComponent        execute(CatalogComponent) -> CatalogComponent
FindComponent          execute(String name) -> Optional<CatalogComponent>
ListComponents         execute(ComponentType typeOrNull) -> List<CatalogComponent>
DeleteComponent        execute(String name) -> void
FindComponentUsages    execute(String name) -> ComponentUsages
CreateSystem           execute(ProductSystem) -> ProductSystem
UpdateSystem           execute(ProductSystem) -> ProductSystem
FindSystem             execute(String product) -> Optional<SystemView> // SystemView = sistema + PendingChoice[]
```

Portas de entrada — integrações, dicionário, grafo e busca:

```text
CreateIntegration      execute(Integration) -> Integration
UpdateIntegration      execute(Integration) -> Integration          // produto imutável
DeleteIntegration      execute(String id) -> void
FindIntegration        execute(String id) -> Optional<Integration>
ListIntegrations       execute(String product) -> List<Integration>
SuggestTerms           execute(TermQuery) -> List<TermSuggestion>   // TermQuery = categorias, prefixo, limite
CreateTerm             execute(NewTerm) -> TermCreation             // TermCreation = termo + created|matched
FindTerm               execute(String id) -> Optional<DictionaryTerm>
ListTerms              execute(DictionaryCategory) -> List<DictionaryTerm>
FindProductGraph       execute(String product) -> Optional<ProductGraph>
SearchCatalog          execute(SearchFilters) -> SearchResult
```

Portas de saída (`domain/gateway/`):

```text
SaveProductGateway          insert(Product) -> Product           // sigla em uso -> ProductNameInUseException
                            update(Product) -> Product
FindProductGateway          findByName(String) -> Optional<Product>; list(boolean includeInactive) -> List<Product>
SaveComponentGateway        insert(CatalogComponent) -> CatalogComponent  // _id duplicado -> ComponentNameInUseException
                            update(CatalogComponent) -> CatalogComponent
FindComponentsGateway       findByName(String) -> Optional<..>; findByNames(Collection<String>) -> List<..>; list(ComponentType)
DeleteComponentGateway      delete(String name) -> void
FindComponentUsagesGateway  findUsages(String name) -> ComponentUsages
SaveSystemGateway           insert(ProductSystem) -> ProductSystem      // índice único -> SystemAlreadyExistsException
                            replace(ProductSystem) -> ProductSystem
FindSystemGateway           findByProduct(String) -> Optional<ProductSystem>; findByComponent(String) -> List<ProductSystem>
SaveIntegrationGateway      exists(IntegrationKey) -> boolean; insert(Integration) -> Integration; update(Integration) -> Integration
FindIntegrationsGateway     findById(String) -> Optional<..>; findByProduct(String) -> List<..>; findByProductAndComponent(String, String)
DeleteIntegrationGateway    delete(String id) -> void
FindDictionaryTermGateway   findByMatchKey(Set<DictionaryCategory>, String) -> Optional<DictionaryTerm>
                            suggest(Set<DictionaryCategory>, MatchPrefix, int limit) -> List<DictionaryTerm>
SaveDictionaryTermGateway   insert(DictionaryTerm) -> DictionaryTerm; addSynonym(String termId, Synonym) -> void
SearchCatalogGateway        findCandidates(SearchFilters) -> List<SearchCandidate>
```

Políticas e regras do domínio (métodos de modelo, sem gateways):

```text
TermNormalizer.comparisonForms(String typed) -> ComparisonForms   // compacta e sem sufixo
TermNormalizer.matchKeys(DictionaryTerm) -> Set<String>
DictionaryKey.fromLabel(String label) -> String                   // "Spring Boot" -> "spring-boot"
ControlledValueResolver.resolve(List<ControlledValue>) -> Resolution // termos + sinônimos a registrar
CatalogComponent.controlledValues() -> List<ControlledValue>
CatalogComponent.withResolvedValues(Resolution) -> CatalogComponent
CatalogComponent.removedChosenVersions(CatalogComponent previous, List<ProductSystem>) -> List<RemovedChoice>
ProductSystem.requireConsistentWith(List<CatalogComponent>)       // regras 1, 2 e 3
ProductSystem.pendingChoices(List<CatalogComponent>) -> List<PendingChoice>
ProductSystem.requireContains(String originId, String destinationId) // regra 4
Integration.requirePermissionFor(CatalogComponent origin, CatalogComponent destination)
ProductGraphAssembler.assemble(Product, ProductSystem, List<CatalogComponent>, List<Integration>) -> ProductGraph
SearchResultAssembler.assemble(SearchFilters, List<SearchCandidate>) -> SearchResult
```

Frontend — serviços e lógica do desenho (TypeScript):

```text
services/products.ts      listProducts(includeInactive) / getProduct(name) / createProduct(input) / updateProduct(name, input)
services/components.ts    listComponents(type?) / getComponent / createComponent / updateComponent / deleteComponent / getUsages
services/systems.ts       getSystem(product) / createSystem(input) / updateSystem(product, input)
services/integrations.ts  listIntegrations(product) / createIntegration / updateIntegration(id, input) / deleteIntegration(id)
services/dictionary.ts    suggestTerms(query, signal) / createTerm(input) / listTerms(category)
services/graph.ts         getProductGraph(product) -> Promise<ProductGraph>
services/search.ts        searchCatalog(filters) -> Promise<SearchResult>
c4/shapes.ts              toC4Shape({ type, kind }) -> C4Shape
c4/relLabel.ts            toRelLabel(edge) -> { label, technology }
c4/layout.ts              layoutGraph(nodes, edges) -> Promise<PositionedGraph>
c4/exporters/*.ts         toMermaidC4 / toMermaidFlowchart / toDrawioXml / toGraphJson / toStructurizrDsl / toC4PlantUml
c4/exportImage.ts         exportPng(viewport, bounds) / exportSvg(viewport, bounds) -> Promise<string>
```

**Normalização do dicionário (`TermNormalizer`)**, com valores de referência fixos nos testes:

1. A **forma compacta** converte o texto para minúsculas com `Locale.ROOT` e remove espaços, hífens e pontos: `postgres DB` vira `postgresdb`, `Node.js` vira `nodejs` e `DB2` vira `db2`.
2. A **forma sem sufixo** remove da forma compacta um sufixo de `IGNORED_SUFFIXES = ["db", "database"]`, desde que sobre algum caractere *(premissa: lista inicial)*. `postgresdb` vira `postgres`. `db2` e `log4j` ficam iguais, porque não terminam com um sufixo da lista.
3. `match_keys` de um termo é o conjunto das duas formas da chave, do rótulo e de cada sinônimo. Ele é recalculado a cada sinônimo novo.
4. **Correspondência exata:** a forma sem sufixo do texto digitado ou a sua forma compacta pertence a `match_keys` de um termo das categorias do campo. Não há similaridade de texto: `postgis` não corresponde a `postgres`.
5. **Sugestão:** termos cujo `match_keys` tem um elemento que começa com a forma compacta digitada, além da correspondência exata. Cada sugestão traz `exact` para a tela mostrar o termo final ("será gravado como postgres").
6. **Sinônimo:** quando o texto digitado corresponde a um termo, mas não é igual à chave, ao rótulo nem a um sinônimo existente, ele é registrado em `synonyms` (`$addToSet`) depois da gravação principal. Isso gera um log `INFO evento=sinonimo_registrado`.
7. **Sem correspondência:** a gravação de produto, componente ou integração é recusada com `422 unknown-term`. O termo novo é criado explicitamente por `POST /dictionary/terms`.

**Ordem das escritas, sem transações** (o MongoDB de desenvolvimento não é replica set):

| Operação | Ordem | Efeito de uma falha no meio |
| --- | --- | --- |
| Gravar componente, produto ou integração com valores controlados | 1) resolver e validar (só leitura); 2) gravar o documento; 3) registrar os sinônimos | Sem o passo 3, falta só o sinônimo. O valor já foi gravado normalizado, e a variação será registrada na próxima ocorrência. Log `ERROR`. |
| Criar termo | `insert` com índice único `{category, match_keys}` | Uma concorrência gera chave duplicada; o caso de uso refaz a correspondência e devolve o termo existente. |
| Editar componente em uso | 1) ler os sistemas que usam o componente; 2) recusar se uma versão escolhida for removida; 3) gravar | Uma corrida com a gravação de um sistema é tolerada na leitura: escolhas inválidas aparecem como pendências *(risco aceito)*. |

### Modelos de dados

O contrato JSON entre backend e UI usa **snake_case**. Campos opcionais ausentes saem como `null` nas respostas, exceto listas, que saem vazias (`[]`).

#### `Product` — produto

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| `name` | `string` | sim | Sigla do produto, identificador imutável (`_id` no MongoDB). Formato `^[a-z0-9-]+$` *(premissa)*. |
| `label` | `string` | sim | Nome de exibição, editável. |
| `segmentation` | `string` | sim | Chave de termo da categoria `segmentation`. Na entrada, aceita variações, que são normalizadas. |
| `sub_segmentation` | `string` | sim | Chave de termo da categoria `sub-segmentation`, independente da segmentação. |
| `active` | `boolean` | não na criação (padrão `true`); sim na edição | `false` desativa o produto (ver variante abaixo). |

```text
{
  "name": "pcr",
  "label": "Pagamentos com Cartão",
  "segmentation": "pagamentos",
  "sub_segmentation": "cartoes",
  "active": true
}
```

> **Produto desativado:** `active: false`. O produto sai de `GET /products` e da busca, a menos que `include_inactive=true` seja informado. O desenho e o link direto continuam abrindo, e o grafo traz `product.active: false` para a tela exibir um aviso. Criar ou alterar o sistema e criar, editar ou excluir integrações do produto é recusado com `409 product-inactive`. O próprio produto continua editável, o que permite reativá-lo. Produtos não são excluídos: não existe `DELETE /products/{name}`.

#### `CatalogComponent` — componente

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| `name` | `string` | sim | Nome real do componente (`_id`), imutável. Formato `^[a-z0-9][a-z0-9._-]*$` *(premissa)*. |
| `type` | `string` | sim | `application`, `database`, `messaging` ou `external`. |
| `description` | `string` | não | Texto livre. |
| `info` | `object` | sim | Forma conforme `type` (blocos abaixo). |

`info` de `application`:

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| `language.name` | `string` | sim | Termo da categoria `language`. |
| `language.version` | `string` | sim | Versão em texto (`"8"`, `"21"`). |
| `stack[]` | `StackItem[]` | não (padrão `[]`) | Tecnologias da aplicação. |
| `stack[].name` | `string` | sim | Termo das categorias `framework` ou `technology`. |
| `stack[].version` | `string` | uma das duas | Versão fixa, igual em todos os produtos. |
| `stack[].available_versions` | `string[]` | uma das duas | Versões escolhidas por produto; ao menos uma; sem repetição. |

`info` de `database` e `messaging`:

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| `technology` | `string` | sim | Termo da categoria `technology` (`postgres`, `kafka`). |
| `kind` | `string` | sim | `relational` ou `non-relational` (`database`); `queue` ou `topic` (`messaging`). |
| `version` | `string` | sim | Versão em texto. |

`info` de `external`:

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| `kind` | `string` | sim | `person` ou `system`. |

```text
{
  "name": "connector-cd-plugin",
  "type": "application",
  "description": "Conector de crédito e débito",
  "info": {
    "language": { "name": "java", "version": "8" },
    "stack": [
      { "name": "jboss", "version": "8" },
      { "name": "atlante", "available_versions": ["1", "2", "3"] }
    ]
  }
}
```

```text
{
  "name": "db-firp-core",
  "type": "database",
  "description": "Base transacional do FIRP",
  "info": { "technology": "postgres", "kind": "relational", "version": "16" }
}
```

> **Normalização na resposta:** a resposta de `POST` e `PUT` devolve os valores controlados já normalizados. Um `"technology": "POSTGRES"` enviado volta como `"postgres"`.

> **Edição de componente em uso:** mudar uma versão fixa reflete direto no desenho e na busca. Acrescentar versões a um item com `available_versions` não afeta os produtos. Acrescentar um item com `available_versions` é aceito, e cada produto que usa o componente passa a ter uma escolha pendente (`pending_choices` em `GET /systems/{product}`), exigida no próximo salvamento do sistema. Remover uma versão disponível que algum produto escolheu é recusado com `409 chosen-version-in-use`, listando os produtos. Remover o item ou convertê-lo em versão fixa torna as escolhas obsoletas: elas são ignoradas na leitura e descartadas no próximo salvamento do sistema.

#### `ComponentUsages` — onde um componente é usado

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| `component` | `string` | sim | Nome do componente. |
| `products[]` | `object[]` | sim | Produtos cujo sistema contém o componente: `name`, `label`, `active`. |
| `integrations[]` | `object[]` | sim | Integrações em que ele é origem ou destino: `id`, `product`, `origin_id`, `destination_id`. |

```text
{
  "component": "db-firp-core",
  "products": [ { "name": "pcr", "label": "Pagamentos com Cartão", "active": true } ],
  "integrations": [
    { "id": "6763a1f0c2b4e91a5d0f1a20", "product": "pcr", "origin_id": "connector-cd-plugin", "destination_id": "db-firp-core" }
  ]
}
```

#### `ProductSystem` — composição do produto

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| `product` | `string` | sim (só no `POST`) | Sigla do produto; na edição vem do caminho. |
| `components[]` | `object[]` | sim (pode ser vazio) | Componentes do produto, sem repetição. |
| `components[].component` | `string` | sim | Nome de um componente existente (regra 1). |
| `components[].version` | `string` | não | Versão da aplicação neste produto. |
| `components[].stack[]` | `ChosenVersion[]` | não (padrão `[]`) | Uma escolha por item com `available_versions` (regras 2 e 3). |
| `components[].stack[].name` | `string` | sim | Nome do item de stack do componente. |
| `components[].stack[].version` | `string` | sim | Uma das `available_versions` do item. |
| `pending_choices[]` | `PendingChoice[]` | só na resposta | Escolhas pendentes após edição do componente: `component`, `technology`, `available_versions`. |

```text
{
  "product": "pcr",
  "components": [
    { "component": "connector-cd-plugin", "version": "3", "stack": [ { "name": "atlante", "version": "2" } ] },
    { "component": "db-firp-core", "version": null, "stack": [] }
  ],
  "pending_choices": []
}
```

> **Pendência após edição de componente:** quando um item com `available_versions` é acrescentado a um componente já usado, `pending_choices` lista o item. O `PUT` seguinte só é aceito com a escolha.

```text
{
  "pending_choices": [
    { "component": "connector-cd-plugin", "technology": "spring-boot", "available_versions": ["3", "4"] }
  ]
}
```

#### `Integration` — integração

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| `id` | `string` | só na resposta | `ObjectId` em hexadecimal. |
| `product` | `string` | sim | Sigla do produto; imutável na edição. |
| `origin_id` | `string` | sim | Componente do sistema do produto (regra 4). |
| `destination_id` | `string` | sim | Componente do sistema do produto; diferente da origem. |
| `mode` | `string` | sim | `sync` ou `async`. |
| `protocol` | `string` | sim | Termo da categoria `protocol` (`https`, `jdbc`, `amqp`). |
| `permission` | `string` | condicional | `read` ou `write`, obrigatório quando a origem ou o destino é `database`; deve ser `null` nos demais casos *(premissa)*. |
| `description` | `string` | não | Rótulo da seta no desenho. |

```text
{
  "id": "6763a1f0c2b4e91a5d0f1a20",
  "product": "pcr",
  "origin_id": "connector-cd-plugin",
  "destination_id": "db-firp-core",
  "mode": "sync",
  "protocol": "jdbc",
  "permission": "write",
  "description": "Grava as transações"
}
```

#### `DictionaryTerm` e `TermSuggestion` — dicionário

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| `id` | `string` | só na resposta | `category:key` (`technology:postgres`). |
| `category` | `string` | sim | `language`, `framework`, `technology`, `segmentation`, `sub-segmentation` ou `protocol`. |
| `key` | `string` | não na criação | `^[a-z0-9-]+$`. Derivada de `label` quando ausente. |
| `label` | `string` | sim | Rótulo de exibição. |
| `synonyms` | `string[]` | só na resposta | Variações reconhecidas. |
| `active` | `boolean` | só na resposta | Sempre `true` na v1 *(premissa: não há desativação de termos)*. |
| `exact` | `boolean` | só na sugestão | `true` quando o texto digitado é uma variação deste termo e será gravado como ele. |

Uso das categorias por campo:

| Campo | Categorias |
| --- | --- |
| `products.segmentation` | `segmentation` |
| `products.sub_segmentation` | `sub-segmentation` |
| `info.language.name` | `language` |
| `info.stack[].name` | `framework` e `technology` (espaço de chaves compartilhado: a mesma chave não existe nas duas) |
| `info.technology` (banco e mensageria) | `technology` |
| `integrations.protocol` | `protocol` |
| Filtro `technology` da busca | `language`, `framework` e `technology` |

```text
{
  "id": "technology:postgres",
  "category": "technology",
  "key": "postgres",
  "label": "PostgreSQL",
  "synonyms": ["postgresDB", "postgres DB", "POSTGRES"],
  "active": true
}
```

```text
[
  { "id": "technology:postgres", "category": "technology", "key": "postgres", "label": "PostgreSQL", "exact": false }
]
```

#### `ProductGraph` — grafo do produto

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| `product` | `Product` | sim | Produto completo, incluindo `active`. |
| `nodes[]` | `GraphNode[]` | sim | Componentes do sistema, ordenados por nome. |
| `nodes[].name` | `string` | sim | Nome do componente. |
| `nodes[].type` | `string` | sim | Tipo do componente. |
| `nodes[].kind` | `string` | não | Subtipo; `null` em `application`. |
| `nodes[].description` | `string` | não | Descrição do componente. |
| `nodes[].version` | `string` | não | Versão da aplicação no produto. |
| `nodes[].technologies[]` | `TechnologyVersion[]` | sim | `name`, `version` (`null` quando pendente) e `source` (`component` ou `product`). |
| `edges[]` | `GraphEdge[]` | sim | Integrações do produto: `id`, `origin_id`, `destination_id`, `mode`, `protocol`, `permission`, `description`. |

```text
{
  "product": { "name": "pcr", "label": "Pagamentos com Cartão", "segmentation": "pagamentos", "sub_segmentation": "cartoes", "active": true },
  "nodes": [
    { "name": "cliente", "type": "external", "kind": "person", "description": "Portador do cartão", "version": null, "technologies": [] },
    { "name": "connector-cd-plugin", "type": "application", "kind": null, "description": "Conector de crédito e débito", "version": "3",
      "technologies": [
        { "name": "java", "version": "8", "source": "component" },
        { "name": "jboss", "version": "8", "source": "component" },
        { "name": "atlante", "version": "2", "source": "product" } ] },
    { "name": "db-firp-core", "type": "database", "kind": "relational", "description": "Base transacional do FIRP", "version": null,
      "technologies": [ { "name": "postgres", "version": "16", "source": "component" } ] }
  ],
  "edges": [
    { "id": "6763a1f0c2b4e91a5d0f1a20", "origin_id": "connector-cd-plugin", "destination_id": "db-firp-core",
      "mode": "sync", "protocol": "jdbc", "permission": "write", "description": "Grava as transações" }
  ]
}
```

> **Produto sem sistema:** `nodes` e `edges` vazios, com status `200`. O desenho mostra só a fronteira do produto e a mensagem "Este produto ainda não tem componentes".

#### `SearchResult` — resultado da busca

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| `items[]` | `SearchResultItem[]` | sim | Um item por par (produto, componente), ordenado por produto e componente. |
| `items[].product` | `string` | não | Sigla do produto; `null` para um componente que não está em nenhum sistema. |
| `items[].component` | `string` | sim | Nome do componente. |
| `items[].type` | `string` | sim | Tipo do componente. |
| `items[].technologies[]` | `TechnologyVersion[]` | sim | Com filtro de tecnologia, só as que casam; sem filtro, todas (linguagem, stack e tecnologia). `source` indica a origem da versão. |

```text
{
  "items": [
    { "product": "pcr", "component": "connector-cd-plugin", "type": "application",
      "technologies": [ { "name": "atlante", "version": "1", "source": "product" } ] },
    { "product": "sgr", "component": "atl.client.batch.01", "type": "application",
      "technologies": [ { "name": "jboss", "version": "8", "source": "component" } ] }
  ]
}
```

> **Item variável sem produto:** um componente fora de qualquer sistema traz `product: null`. Seus itens com `available_versions` aparecem com `version: null` e `source: "product"`, porque a versão só existe quando um produto a escolhe, e não casam com um filtro de versão.

#### `ProblemDetail` — envelope de erro

Todas as recusas usam `application/problem+json` ([RFC 9457](https://www.rfc-editor.org/rfc/rfc9457)), com a extensão `code` estável e extensões de contexto. O `detail` em português diz o que impediu a ação e como resolver. Ele nunca contém a mensagem do driver nem a URI do banco.

| Código | HTTP | Significado | Extensões |
| --- | --- | --- | --- |
| `invalid-request` | `400` | JSON malformado, campo obrigatório ausente (Bean Validation) ou invariante de forma violada: formato da sigla ou do nome, item de stack com `version` e `available_versions`, `kind` incompatível com `type`, `mode` inválido, `version` sem `technology` na busca. | `errors[]` (`field`, `message`) |
| `product-not-found` | `404` | Produto inexistente no caminho. | — |
| `component-not-found` | `404` | Componente inexistente no caminho. | — |
| `system-not-found` | `404` | Produto sem sistema. | — |
| `integration-not-found` | `404` | Integração inexistente. | — |
| `term-not-found` | `404` | Termo inexistente. | — |
| `product-name-in-use` | `409` | Sigla já cadastrada. | — |
| `component-name-in-use` | `409` | Nome de componente já cadastrado (CA-03). | — |
| `component-in-use` | `409` | Exclusão de componente usado (CA-04). | `usages` (`ComponentUsages`) |
| `chosen-version-in-use` | `409` | Edição remove versão escolhida por produtos. | `technology`, `version`, `products[]` |
| `system-already-exists` | `409` | Segundo sistema do produto (CA-05). | — |
| `component-has-integrations` | `409` | Edição do sistema remove componente com integrações no produto. | `integrations[]` |
| `duplicate-integration` | `409` | Mesmo produto, origem e destino (CA-10). | — |
| `product-inactive` | `409` | Alteração de sistema ou integração de produto desativado. | — |
| `term-key-in-use` | `409` | Chave derivada ou informada já usada por outro termo da categoria ou da categoria-par (`framework`/`technology`). | `existing_id` |
| `unknown-product` | `422` | Sistema ou integração referencia produto inexistente. | — |
| `unknown-components` | `422` | Sistema referencia componentes inexistentes (regra 1). | `components[]` |
| `duplicate-system-component` | `422` | Componente repetido no sistema. | `components[]` |
| `version-not-available` | `422` | Versão escolhida fora das disponíveis (CA-06). | `component`, `technology`, `version`, `available_versions` |
| `missing-version-choice` | `422` | Item com `available_versions` sem escolha (CA-07). | `pending[]` (`component`, `technology`, `available_versions`) |
| `integration-outside-product` | `422` | Origem ou destino fora do sistema do produto (CA-09). | `components[]` |
| `invalid-permission` | `422` | `permission` ausente em integração com banco ou presente sem banco. | — |
| `unknown-term` | `422` | Valor controlado sem correspondência no dicionário. | `field`, `categories[]`, `value` |
| `database-unavailable` | `503` | Falha de conexão ou timeout do MongoDB; numa escrita, o resultado é desconhecido. | — |

```text
{
  "type": "about:blank",
  "title": "Versão indisponível",
  "status": 422,
  "detail": "A versão 4 do atlante não está entre as disponíveis: 1, 2, 3. Escolha uma delas para o componente connector-cd-plugin.",
  "instance": "/systems",
  "code": "version-not-available",
  "component": "connector-cd-plugin",
  "technology": "atlante",
  "version": "4",
  "available_versions": ["1", "2", "3"]
}
```

```text
{
  "type": "about:blank",
  "title": "Componente em uso",
  "status": 409,
  "detail": "O componente db-firp-core é usado pelo produto pcr e por 1 integração. Remova-o do sistema e exclua as integrações antes de excluí-lo.",
  "instance": "/components/db-firp-core",
  "code": "component-in-use",
  "usages": { "component": "db-firp-core", "products": [ { "name": "pcr", "label": "Pagamentos com Cartão", "active": true } ],
              "integrations": [ { "id": "6763a1f0c2b4e91a5d0f1a20", "product": "pcr", "origin_id": "connector-cd-plugin", "destination_id": "db-firp-core" } ] }
}
```

> **Falha do banco:** `503 database-unavailable` com o `detail` "O banco do catálogo não respondeu. Tente novamente em instantes; se estava gravando, consulte o registro antes de repetir." O evento é registrado como `ERROR` no adaptador, com a mensagem original sanitizada. A falha nunca vira `404` nem lista vazia.

#### Coleção `products`

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| `_id` | `string` | sim | Sigla (exposta como `name`). |
| `label` | `string` | sim | Nome de exibição. |
| `segmentation` | `string` | sim | Chave do termo. |
| `sub_segmentation` | `string` | sim | Chave do termo. |
| `active` | `bool` | sim | Ausente em documentos legados é lido como `true`. |

```text
{ _id: "pcr", label: "Pagamentos com Cartão", segmentation: "pagamentos", sub_segmentation: "cartoes", active: true }
```

Índices: `_id` (único, nativo).

#### Coleção `components`

O formato é o do `AGENTS.md`, e o `_id` é o nome. Índices criados pela aplicação:

```text
db.components.createIndex({ type: 1 })
db.components.createIndex({ "info.language.name": 1 })
db.components.createIndex({ "info.stack.name": 1 })
db.components.createIndex({ "info.technology": 1 })
```

#### Coleção `systems`

O formato é o do `AGENTS.md`, com `_id` `ObjectId` gerado. Os itens sem `version` ou sem `stack` são gravados sem o campo. Índices:

```text
db.systems.createIndex({ product: 1 }, { unique: true })
db.systems.createIndex({ "components.stack.name": 1, "components.stack.version": 1 })
db.systems.createIndex({ "components.component": 1 })
```

#### Coleção `integrations`

```text
{ _id: ObjectId("6763a1f0c2b4e91a5d0f1a20"), product: "pcr", origin_id: "connector-cd-plugin", destination_id: "db-firp-core",
  mode: "sync", protocol: "jdbc", permission: "write", description: "Grava as transações" }
```

Índices:

```text
db.integrations.createIndex({ product: 1, origin_id: 1, destination_id: 1 }, { unique: true })
db.integrations.createIndex({ origin_id: 1 })
db.integrations.createIndex({ destination_id: 1 })
```

#### Coleção `dictionary`

Mesmos campos do `AGENTS.md`, mais `match_keys`, que é derivado e nunca exposto na API.

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| `_id` | `string` | sim | `category:key`. |
| `category` | `string` | sim | Categoria. |
| `key` | `string` | sim | `^[a-z0-9-]+$`. |
| `label` | `string` | sim | Rótulo. |
| `synonyms` | `string[]` | sim | Variações reconhecidas. |
| `active` | `bool` | sim | `true`. |
| `match_keys` | `string[]` | sim | Formas compacta e sem sufixo de `key`, `label` e `synonyms`. |

```text
{ _id: "technology:postgres", category: "technology", key: "postgres", label: "PostgreSQL",
  synonyms: ["postgresDB"], active: true, match_keys: ["postgres", "postgresql", "postgresdb"] }
```

Índices:

```text
db.dictionary.createIndex({ category: 1, match_keys: 1 }, { unique: true })
```

O índice único multikey impede que dois termos da mesma categoria compartilhem uma forma de comparação. Isso torna "nenhum termo duplicado" uma garantia sob concorrência. Ele também atende à consulta exata e à consulta por prefixo (`^prefixo`, com o prefixo escapado).

#### Mapeamento das formas C4 (frontend)

| `type` / `info.kind` | Forma C4 | Componente React Flow | Mermaid / C4-PlantUML | Structurizr DSL | draw.io (estilo) |
| --- | --- | --- | --- | --- | --- |
| produto | *Software System* (fronteira) | `SoftwareSystemBoundary` | `System_Boundary` | `softwareSystem` | contêiner tracejado |
| `application` | *Container* | `ContainerNode` | `Container` | `container` | retângulo arredondado |
| `database` | *ContainerDb* | `ContainerDbNode` | `ContainerDb` | `container` + `tags "Database"` | `shape=cylinder3` |
| `messaging` | *ContainerQueue* | `ContainerQueueNode` | `ContainerQueue` | `container` + `tags "Queue"` | `shape=cylinder3;direction=south` |
| `external` / `person` | *Person* | `PersonNode` | `Person` | `person` | `shape=actor` |
| `external` / `system` | *System_Ext* | `SystemExtNode` | `System_Ext` | `softwareSystem` + `tags "External"` | retângulo cinza |
| integração | *Rel* | `RelEdge` | `Rel(origem, destino, description, "mode · protocol")` | `origem -> destino "description" "mode · protocol"` | aresta com rótulo |

- A tecnologia de cada container é a lista de `technologies` no formato "java 8, jboss 8, atlante 2".
- Os aliases de Mermaid, PlantUML e Structurizr são derivados do nome por `c4/identifiers.ts`: caracteres fora de `[A-Za-z0-9_]` viram `_`, com um prefixo quando o alias começa por dígito e um sufixo numérico em colisões. `atl.client.batch.01` vira `atl_client_batch_01`.
- O nome original vai sempre no rótulo.

#### Arquivos exportados (frontend)

| Formato | Nome do arquivo | Conteúdo |
| --- | --- | --- |
| PNG | `<produto>-c4.png` | `toPng` do html-to-image sobre o viewport ajustado aos limites dos nós (`getNodesBounds` e `getViewportForBounds`). |
| SVG | `<produto>-c4.svg` | `toSvg` com os mesmos limites. |
| Mermaid C4 | `<produto>-c4.mmd` | `C4Container`, com fronteira do produto e `Rel`. |
| Mermaid flowchart | `<produto>-flowchart.mmd` | `flowchart LR` com formas por tipo (`[( )]` para banco, `>]` para fila) e rótulos nas arestas. |
| draw.io | `<produto>-c4.drawio` | `<mxfile><diagram><mxGraphModel>` com as posições do layout ELK. |
| JSON | `<produto>-graph.json` | O `ProductGraph` recebido, formatado. |
| Structurizr DSL | `<produto>-c4.dsl` | `workspace { model { ... } views { container <sistema> { include * autolayout lr } } }`. |
| C4-PlantUML | `<produto>-c4.puml` | `@startuml` com `!include <C4/C4_Container>`, elementos, `Rel` e `@enduml`. |

### Endpoints da API

A API não tem prefixo de caminho, e o corpo usa `application/json`. As listas não são paginadas, porque o volume do PRD é baixo, e vêm ordenadas pelo identificador. Não há autenticação na v1. Os exemplos de corpo referenciam os [Modelos de dados](#modelos-de-dados).

#### Visão geral

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` | `/products` | Lista produtos. |
| `POST` | `/products` | Cria produto. |
| `GET` | `/products/{name}` | Consulta produto. |
| `PUT` | `/products/{name}` | Edita produto, inclusive `active`. |
| `GET` | `/products/{name}/graph` | Grafo C4 do produto. |
| `GET` | `/components` | Lista componentes. |
| `POST` | `/components` | Cria componente. |
| `GET` | `/components/{name}` | Consulta componente. |
| `PUT` | `/components/{name}` | Edita componente. |
| `DELETE` | `/components/{name}` | Exclui componente sem uso. |
| `GET` | `/components/{name}/usages` | Produtos e integrações que usam o componente. |
| `POST` | `/systems` | Cria o sistema de um produto. |
| `GET` | `/systems/{product}` | Consulta o sistema, com pendências. |
| `PUT` | `/systems/{product}` | Substitui a composição do sistema. |
| `GET` | `/integrations` | Lista as integrações de um produto. |
| `POST` | `/integrations` | Cria integração. |
| `GET` | `/integrations/{id}` | Consulta integração. |
| `PUT` | `/integrations/{id}` | Edita integração. |
| `DELETE` | `/integrations/{id}` | Exclui integração. |
| `GET` | `/dictionary/suggestions` | Sugestões do autocompletar. |
| `GET` | `/dictionary/terms` | Lista termos de uma categoria. |
| `POST` | `/dictionary/terms` | Cria termo, ou devolve o existente quando é variação. |
| `GET` | `/dictionary/terms/{id}` | Consulta termo. |
| `GET` | `/search` | Busca com filtros. |

`GET /actuator/health` existe para operação, fica fora da API do catálogo e não gera logs.

---

#### `GET /products`

Lista os produtos para as telas de cadastro e para o seletor do desenho.

**Parâmetros de consulta**

| Parâmetro | Tipo | Padrão | Regras |
| --- | --- | --- | --- |
| `include_inactive` | `boolean` | `false` | `true` inclui produtos desativados. |

**Respostas**

| Status | Corpo | Quando |
| --- | --- | --- |
| `200` | `Product[]` | Sempre, inclusive vazio. |
| `503` | `ProblemDetail` | Banco indisponível. |

**Exemplo — sucesso**

```http
GET /products
```

```text
[ { "name": "pcr", "label": "Pagamentos com Cartão", "segmentation": "pagamentos", "sub_segmentation": "cartoes", "active": true } ]
```

**Exemplo — nenhum produto**

```http
GET /products
```

```text
[]
```

---

#### `POST /products`

Cria um produto (CA-01).

**Corpo**

| Parâmetro | Tipo | Padrão | Regras |
| --- | --- | --- | --- |
| `name` | `string` | — | Obrigatório, `^[a-z0-9-]+$`, único. |
| `label` | `string` | — | Obrigatório, não vazio. |
| `segmentation` | `string` | — | Obrigatório; normalizado na categoria `segmentation`. |
| `sub_segmentation` | `string` | — | Obrigatório; normalizado na categoria `sub-segmentation`. |
| `active` | `boolean` | `true` | Opcional. |

**Respostas**

| Status | Corpo | Quando |
| --- | --- | --- |
| `201` | `Product` + `Location: /products/{name}` | Criado. |
| `400` | `ProblemDetail` `invalid-request` | Campo ausente ou sigla fora do formato. |
| `409` | `ProblemDetail` `product-name-in-use` | Sigla já cadastrada. |
| `422` | `ProblemDetail` `unknown-term` | Segmentação sem termo no dicionário. |
| `503` | `ProblemDetail` `database-unavailable` | Banco indisponível. |

**Exemplo — sucesso**

```http
POST /products
```

```text
{ "name": "pcr", "label": "Pagamentos com Cartão", "segmentation": "Pagamentos", "sub_segmentation": "cartoes" }
```

```text
HTTP/1.1 201 Created
Location: /products/pcr

{ "name": "pcr", "label": "Pagamentos com Cartão", "segmentation": "pagamentos", "sub_segmentation": "cartoes", "active": true }
```

**Exemplo — segmentação inexistente**

```text
{
  "status": 422,
  "code": "unknown-term",
  "detail": "A segmentação \"varejo\" não existe no dicionário. Escolha uma sugestão ou salve-a como termo novo.",
  "field": "segmentation",
  "categories": ["segmentation"],
  "value": "varejo"
}
```

---

#### `GET /products/{name}`

Consulta um produto, ativo ou desativado.

| Parâmetro | Tipo | Padrão | Regras |
| --- | --- | --- | --- |
| `name` (caminho) | `string` | — | Sigla. |

| Status | Corpo | Quando |
| --- | --- | --- |
| `200` | `Product` | Encontrado. |
| `404` | `ProblemDetail` `product-not-found` | Inexistente. |
| `503` | `ProblemDetail` | Banco indisponível. |

---

#### `PUT /products/{name}`

Edita rótulo, segmentações e `active`. A sigla é imutável.

**Corpo:** `label`, `segmentation`, `sub_segmentation` e `active`, todos obrigatórios. Se o corpo trouxer `name`, ele precisa ser igual ao do caminho; senão, a resposta é `400`.

| Status | Corpo | Quando |
| --- | --- | --- |
| `200` | `Product` | Editado. |
| `400` | `ProblemDetail` `invalid-request` | Campo ausente ou `name` divergente. |
| `404` | `ProblemDetail` `product-not-found` | Inexistente. |
| `422` | `ProblemDetail` `unknown-term` | Segmentação sem termo. |

> Enviar `active: false` desativa o produto, e `active: true`, reativa. Não há outra forma de remover produtos.

---

#### `GET /products/{name}/graph`

Devolve o grafo do produto para o desenho C4 (CA-15, CA-18).

| Status | Corpo | Quando |
| --- | --- | --- |
| `200` | `ProductGraph` | Produto existente, com ou sem sistema, ativo ou não. |
| `404` | `ProblemDetail` `product-not-found` | Produto inexistente. |
| `503` | `ProblemDetail` | Banco indisponível. |

**Exemplo — sucesso:** ver o exemplo de `ProductGraph`.

**Exemplo — produto sem sistema**

```text
{ "product": { "name": "sgr", "label": "Seguros", "segmentation": "seguros", "sub_segmentation": "vida", "active": true }, "nodes": [], "edges": [] }
```

> O grafo é montado no `domain` com quatro leituras: produto, sistema, componentes por nome (`$in`) e integrações do produto. Escolhas pendentes saem com `version: null`.

---

#### `GET /components`

| Parâmetro | Tipo | Padrão | Regras |
| --- | --- | --- | --- |
| `type` | `string` | — | Opcional: `application`, `database`, `messaging` ou `external`; outro valor gera `400`. |

| Status | Corpo | Quando |
| --- | --- | --- |
| `200` | `CatalogComponent[]` | Sempre, inclusive vazio. |
| `400` | `ProblemDetail` `invalid-request` | `type` inválido. |

---

#### `POST /components`

Cria um componente (CA-02, CA-03, CA-12, CA-13).

**Corpo:** ver `CatalogComponent`. Os valores controlados são normalizados conforme a tabela de categorias.

| Status | Corpo | Quando |
| --- | --- | --- |
| `201` | `CatalogComponent` normalizado + `Location: /components/{name}` | Criado. |
| `400` | `ProblemDetail` `invalid-request` | Nome fora do formato, `kind` incompatível, item de stack com as duas formas ou nenhuma, `available_versions` vazia ou repetida. |
| `409` | `ProblemDetail` `component-name-in-use` | Nome já existe. |
| `422` | `ProblemDetail` `unknown-term` | Linguagem, item de stack ou tecnologia sem termo. |

**Exemplo — variação normalizada (CA-12)**

```http
POST /components
```

```text
{ "name": "db-firp-core", "type": "database", "info": { "technology": "postgres DB", "kind": "relational", "version": "16" } }
```

```text
HTTP/1.1 201 Created
Location: /components/db-firp-core

{ "name": "db-firp-core", "type": "database", "description": null, "info": { "technology": "postgres", "kind": "relational", "version": "16" } }
```

**Exemplo — nome em uso (CA-03)**

```text
{ "status": 409, "code": "component-name-in-use",
  "detail": "Já existe um componente chamado db-firp-core. Use outro nome ou edite o componente existente." }
```

---

#### `GET /components/{name}`

| Status | Corpo | Quando |
| --- | --- | --- |
| `200` | `CatalogComponent` | Encontrado. |
| `404` | `ProblemDetail` `component-not-found` | Inexistente. |

---

#### `PUT /components/{name}`

Edita descrição, `type` e `info`. O nome é imutável: renomear é criar outro componente (RF6).

| Status | Corpo | Quando |
| --- | --- | --- |
| `200` | `CatalogComponent` | Editado. |
| `400` | `ProblemDetail` `invalid-request` | Mesmas regras do `POST`; `name` no corpo diferente do caminho. |
| `404` | `ProblemDetail` `component-not-found` | Inexistente. |
| `409` | `ProblemDetail` `chosen-version-in-use` | Remove uma versão disponível escolhida por produtos. |
| `422` | `ProblemDetail` `unknown-term` | Valor controlado sem termo. |

**Exemplo — versão escolhida em uso**

```text
{ "status": 409, "code": "chosen-version-in-use",
  "detail": "A versão 1 do atlante é usada pelos produtos pcr, sgr. Altere a versão escolhida nesses produtos antes de removê-la.",
  "technology": "atlante", "version": "1", "products": ["pcr", "sgr"] }
```

> Trocar o `type` de um componente em uso é permitido *(premissa)*. As integrações com `permission` deixam de ser consistentes quando o componente deixa de ser banco; esse caso é recusado com `409 component-in-use`, listando os usos.

---

#### `DELETE /components/{name}`

Exclui um componente que não está em sistemas nem em integrações (RF7, CA-04).

| Status | Corpo | Quando |
| --- | --- | --- |
| `204` | — | Excluído. |
| `404` | `ProblemDetail` `component-not-found` | Inexistente. |
| `409` | `ProblemDetail` `component-in-use` com `usages` | Usado em sistemas, incluindo os de produtos desativados, ou em integrações. |

**Exemplo — em uso:** ver o exemplo de `component-in-use` em `ProblemDetail`.

---

#### `GET /components/{name}/usages`

Navegação do componente para os produtos que o usam (PRD, fluxo de cadastro).

| Status | Corpo | Quando |
| --- | --- | --- |
| `200` | `ComponentUsages` | Componente existente, inclusive sem usos (listas vazias). |
| `404` | `ProblemDetail` `component-not-found` | Inexistente. |

---

#### `POST /systems`

Cria o sistema de um produto (CA-05 a CA-08).

**Corpo:** ver `ProductSystem`, sem `pending_choices`.

| Status | Corpo | Quando |
| --- | --- | --- |
| `201` | `ProductSystem` + `Location: /systems/{product}` | Criado. |
| `400` | `ProblemDetail` `invalid-request` | Campo ausente. |
| `409` | `ProblemDetail` `system-already-exists` | Produto já tem sistema, inclusive sob concorrência (índice único). |
| `409` | `ProblemDetail` `product-inactive` | Produto desativado. |
| `422` | `ProblemDetail` `unknown-product`, `unknown-components`, `duplicate-system-component`, `version-not-available` ou `missing-version-choice` | Regras 1 a 3. |

**Exemplo — escolha pendente (CA-07)**

```text
{ "status": 422, "code": "missing-version-choice",
  "detail": "Escolha a versão do atlante para o componente connector-cd-plugin. Versões disponíveis: 1, 2, 3.",
  "pending": [ { "component": "connector-cd-plugin", "technology": "atlante", "available_versions": ["1", "2", "3"] } ] }
```

**Exemplo — segundo sistema (CA-05)**

```text
{ "status": 409, "code": "system-already-exists",
  "detail": "O produto pcr já tem um sistema. Edite o sistema existente em vez de criar outro." }
```

> Quando há várias violações, a ordem de verificação é fixa: produto, componentes inexistentes, componentes repetidos, versões fora das disponíveis e escolhas pendentes. A primeira encontrada é devolvida com todos os itens dela.

---

#### `GET /systems/{product}`

| Status | Corpo | Quando |
| --- | --- | --- |
| `200` | `ProductSystem` com `pending_choices` | Sistema existente. |
| `404` | `ProblemDetail` `product-not-found` ou `system-not-found` | Produto inexistente ou sem sistema. |

---

#### `PUT /systems/{product}`

Substitui a lista de componentes do sistema.

| Status | Corpo | Quando |
| --- | --- | --- |
| `200` | `ProductSystem` | Editado; escolhas obsoletas descartadas. |
| `404` | `ProblemDetail` `system-not-found` | Produto sem sistema. |
| `409` | `ProblemDetail` `product-inactive` | Produto desativado. |
| `409` | `ProblemDetail` `component-has-integrations` | A edição retira um componente que é origem ou destino de integrações do produto. |
| `422` | Mesmos códigos do `POST` | Regras 1 a 3. |

**Exemplo — componente com integrações**

```text
{ "status": 409, "code": "component-has-integrations",
  "detail": "O componente db-firp-core participa de 1 integração do produto pcr. Exclua essas integrações antes de retirá-lo do sistema.",
  "integrations": [ { "id": "6763a1f0c2b4e91a5d0f1a20", "product": "pcr", "origin_id": "connector-cd-plugin", "destination_id": "db-firp-core" } ] }
```

---

#### `GET /integrations`

| Parâmetro | Tipo | Padrão | Regras |
| --- | --- | --- | --- |
| `product` | `string` | — | Obrigatório. |

| Status | Corpo | Quando |
| --- | --- | --- |
| `200` | `Integration[]` | Produto existente, inclusive sem integrações. |
| `400` | `ProblemDetail` `invalid-request` | `product` ausente. |
| `404` | `ProblemDetail` `product-not-found` | Produto inexistente. |

---

#### `POST /integrations`

Cria uma integração (CA-09, CA-10).

**Corpo:** ver `Integration`, sem `id`.

| Status | Corpo | Quando |
| --- | --- | --- |
| `201` | `Integration` + `Location: /integrations/{id}` | Criada. |
| `400` | `ProblemDetail` `invalid-request` | Campo ausente, `mode` ou `permission` com valor fora do conjunto, origem igual ao destino. |
| `409` | `ProblemDetail` `duplicate-integration` | Mesmo produto, origem e destino, inclusive sob concorrência. |
| `409` | `ProblemDetail` `product-inactive` | Produto desativado. |
| `422` | `ProblemDetail` `unknown-product`, `integration-outside-product`, `invalid-permission` ou `unknown-term` | Regras 4 e 6 e permissão. |

**Exemplo — fora do produto (CA-09)**

```text
{ "status": 422, "code": "integration-outside-product",
  "detail": "O componente queue-firp-events não faz parte do sistema do produto pcr. Adicione-o ao sistema antes de integrá-lo.",
  "components": ["queue-firp-events"] }
```

**Exemplo — repetida (CA-10)**

```text
{ "status": 409, "code": "duplicate-integration",
  "detail": "Já existe uma integração de connector-cd-plugin para db-firp-core no produto pcr. Edite a integração existente." }
```

---

#### `GET /integrations/{id}`, `PUT /integrations/{id}` e `DELETE /integrations/{id}`

| Método | Status | Corpo | Quando |
| --- | --- | --- | --- |
| `GET` | `200` | `Integration` | Encontrada. |
| `GET`/`PUT`/`DELETE` | `404` | `ProblemDetail` `integration-not-found` | Inexistente ou `id` em formato inválido. |
| `PUT` | `200` | `Integration` | Editada. Reaplica as validações do `POST`, ignorando a própria integração na verificação de repetição. `product` divergente gera `400`. |
| `PUT`/`DELETE` | `409` | `ProblemDetail` `product-inactive` ou `duplicate-integration` | Produto desativado; a edição gera uma repetição. |
| `DELETE` | `204` | — | Excluída. |

---

#### `GET /dictionary/suggestions`

Sugestões do autocompletar (CA-11). É chamado a cada tecla, e a chamada anterior é cancelada pelo frontend.

**Parâmetros de consulta**

| Parâmetro | Tipo | Padrão | Regras |
| --- | --- | --- | --- |
| `category` | `string` (repetível) | — | Obrigatório, uma ou mais categorias válidas (`category=framework&category=technology` no item de stack). |
| `prefix` | `string` | — | Obrigatório, de 1 a 100 caracteres. |
| `limit` | `integer` | `10` | De 1 a 50. |

**Respostas**

| Status | Corpo | Quando |
| --- | --- | --- |
| `200` | `TermSuggestion[]` | Sempre. A correspondência exata vem primeiro; as demais seguem em ordem alfabética de `key`. |
| `400` | `ProblemDetail` `invalid-request` | Categoria inválida, `prefix` vazio ou `limit` fora da faixa. |

**Exemplo — sucesso**

```http
GET /dictionary/suggestions?category=technology&prefix=post
```

```text
[ { "id": "technology:postgres", "category": "technology", "key": "postgres", "label": "PostgreSQL", "exact": false } ]
```

**Exemplo — variação reconhecida**

```http
GET /dictionary/suggestions?category=technology&prefix=postgresDB
```

```text
[ { "id": "technology:postgres", "category": "technology", "key": "postgres", "label": "PostgreSQL", "exact": true } ]
```

**Exemplo — nenhuma correspondência**

```http
GET /dictionary/suggestions?category=technology&prefix=kafka
```

```text
[]
```

> Com a lista vazia, ou sem nenhum item `exact`, o `DictionaryAutocomplete` mostra a opção "Salvar \"kafka\" como termo novo". Com um item `exact`, ele mostra "Será gravado como postgres".

---

#### `GET /dictionary/terms`

| Parâmetro | Tipo | Padrão | Regras |
| --- | --- | --- | --- |
| `category` | `string` | — | Obrigatório, categoria válida. |

| Status | Corpo | Quando |
| --- | --- | --- |
| `200` | `DictionaryTerm[]` | Sempre, ordenado por `key`. |
| `400` | `ProblemDetail` `invalid-request` | Categoria ausente ou inválida. |

---

#### `POST /dictionary/terms`

Cria um termo novo (RF19, CA-14).

**Corpo**

| Parâmetro | Tipo | Padrão | Regras |
| --- | --- | --- | --- |
| `category` | `string` | — | Obrigatório, categoria válida. |
| `label` | `string` | — | Obrigatório, de 1 a 100 caracteres, sem versão no texto (RF20, orientação na tela). |
| `key` | `string` | derivada de `label` | Opcional, `^[a-z0-9-]+$`. A derivação usa minúsculas, troca espaços, pontos e `_` por `-`, remove outros caracteres e junta hífens repetidos: `Spring Boot` vira `spring-boot`. |

**Respostas**

| Status | Corpo | Quando |
| --- | --- | --- |
| `201` | `DictionaryTerm` + `Location: /dictionary/terms/{id}` | Termo criado. Log `INFO evento=termo_criado`. |
| `200` | `DictionaryTerm` existente | O rótulo é variação de um termo da categoria: nenhum termo novo é criado, e a variação vira sinônimo (RF17, RF18). |
| `400` | `ProblemDetail` `invalid-request` | Categoria inválida, chave fora do formato ou derivação vazia, como em `C++`. O `detail` pede uma chave. |
| `409` | `ProblemDetail` `term-key-in-use` | A chave já é usada por outro termo da categoria, ou de `framework`/`technology` entre si. |

**Exemplo — termo novo**

```http
POST /dictionary/terms
```

```text
{ "category": "technology", "label": "Kafka" }
```

```text
HTTP/1.1 201 Created
Location: /dictionary/terms/technology:kafka

{ "id": "technology:kafka", "category": "technology", "key": "kafka", "label": "Kafka", "synonyms": [], "active": true }
```

---

#### `GET /dictionary/terms/{id}`

| Status | Corpo | Quando |
| --- | --- | --- |
| `200` | `DictionaryTerm` | Encontrado. |
| `404` | `ProblemDetail` `term-not-found` | Inexistente. |

---

#### `GET /search`

Busca com filtros combinados por "e" (RF28 a RF30, CA-19, CA-20).

**Parâmetros de consulta**

| Parâmetro | Tipo | Padrão | Regras |
| --- | --- | --- | --- |
| `product` | `string` | — | Sigla exata. |
| `component` | `string` | — | Nome exato do componente. |
| `technology` | `string` | — | Resolvido pela normalização nas categorias `language`, `framework` e `technology`. Sem termo correspondente, o resultado é vazio. |
| `version` | `string` | — | Igualdade de texto com a versão da tecnologia filtrada. Exige `technology`. |
| `include_inactive` | `boolean` | `false` | Inclui produtos desativados. |

Nenhum filtro é obrigatório. Sem filtros, a busca lista todos os pares (produto, componente).

**Respostas**

| Status | Corpo | Quando |
| --- | --- | --- |
| `200` | `SearchResult` | Sempre, inclusive vazio. |
| `400` | `ProblemDetail` `invalid-request` | `version` sem `technology`. |
| `503` | `ProblemDetail` | Banco indisponível. |

**Exemplo — atlante na versão 1 (CA-19)**

```http
GET /search?technology=atlante&version=1
```

```text
{ "items": [ { "product": "pcr", "component": "connector-cd-plugin", "type": "application",
               "technologies": [ { "name": "atlante", "version": "1", "source": "product" } ] } ] }
```

**Exemplo — jboss em versão fixa (CA-20):** ver o exemplo de `SearchResult` (`source: "component"`).

**Exemplo — nenhuma correspondência**

```http
GET /search?technology=cobol
```

```text
{ "items": [] }
```

> **Execução:** `MongoSearchCatalogGateway` faz uma agregação a partir de `components`.
> 1. `$match` por nome e tecnologia, em `info.language.name`, `info.stack.name` e `info.technology`. Com versão, usa `$elemMatch` em `info.stack` com `{ name, version }` ou `{ name, available_versions }`, para não casar o nome de um item com a versão de outro.
> 2. `$lookup` em `systems` pelo índice `components.component`, já com o `$elemMatch` de `components.stack` quando há versão.
> 3. `$lookup` em `products` para `active`.
>
> O `domain` (`SearchResultAssembler`) aplica a regra final de versão, atribui `source` e monta os itens. O gateway só restringe os candidatos pelos índices.

---

## Pontos de integração

O único sistema externo do backend é o **MongoDB**, pelo Spring Data MongoDB. Não há serviços de terceiros nem autenticação na v1.

| Ambiente | Onde roda | Conexão | Banco |
| --- | --- | --- | --- |
| Desenvolvimento | `backend/compose.yaml` (novo): `docker compose up -d` em `backend/`; imagem `mongo:8.0.<patch>` fixada no compose *(confirmar a tag de patch vigente no Docker Hub ao criar o arquivo)*, volume nomeado `catalog-mongo-data`, porta `27017` | `SPRING_DATA_MONGODB_URI=mongodb://localhost:27017/catalog` (padrão do `application.yml`) | `catalog` |
| Testes de integração e E2E da API | Testcontainers, `MongoDBContainer` com a mesma imagem e tag do compose, conectado por `@ServiceConnection` | Fornecida pelo Testcontainers | descartável |
| E2E da interface | O mesmo MongoDB do compose; o backend dos E2E sobe na porta `18080`, e o frontend, na `15173` *(premissa)* | `mongodb://localhost:27017/catalog-e2e`, apagado no `globalSetup` do Playwright | `catalog-e2e` |
| Implantação na rede interna | Fora do escopo da v1 *(premissa)*: a TechSpec cobre a execução local | Qualquer URI por `SPRING_DATA_MONGODB_URI`, com credenciais só em variável de ambiente | — |

- **Propriedade:** o Spring Boot 4 renomeou `spring.data.mongodb.uri` para `spring.mongodb.uri`. O `application.yml` declara `spring.mongodb.uri: ${SPRING_DATA_MONGODB_URI:mongodb://localhost:27017/catalog}` e mantém a variável de ambiente documentada no `AGENTS.md`.
- **Timeouts** (`MongoClientProperties`, prefixo `catalog.mongo`, aplicados por `MongoClientSettingsBuilderCustomizer`): `connect-timeout=5s`, `server-selection-timeout=5s` e `socket-timeout=10s` *(premissa)*.
- **Modos de falha:**
  - Falha de conexão, seleção de servidor ou timeout: `ERROR` no adaptador, com recurso, operação, identificadores e mensagem original sanitizada, e resposta `503 database-unavailable`. Não há retry na aplicação; os retries de leitura e escrita do driver ficam ativos (padrão).
  - Chave duplicada: tratada como recusa do domínio, não como falha.
  - Timeout após o envio de uma escrita: resposta `503` com orientação para consultar antes de repetir, nunca como gravação confirmada.
- **Idempotência:** `POST` não é idempotente, e a repetição é barrada pelos índices únicos. `PUT` e `DELETE` são idempotentes no efeito; um `DELETE` repetido responde `404`. O registro de sinônimos usa `$addToSet`, idempotente.
- **Índices:** são criados pela aplicação na inicialização (`MongoIndexConfiguration`, com `IndexOperations.ensureIndex`), nunca pelos testes. Uma falha na criação impede a subida, com log `ERROR`.
- **CORS:** `CorsProperties` (`catalog.cors.allowed-origins`, variável `CATALOG_CORS_ALLOWED_ORIGINS`, padrão `http://localhost:5173`) libera `GET`, `POST`, `PUT` e `DELETE` e expõe o header `Location`. Os E2E da interface informam a origem `http://localhost:15173`.
- **Navegador:** as exportações usam a API de download do navegador (`URL.createObjectURL` com `<a download>`); o link direto é a rota `/products/{name}/diagram` do frontend.

### Telas e rotas do frontend

| Rota | View | Conteúdo |
| --- | --- | --- |
| `/` | — | Redireciona para `/products`. |
| `/products` | `views/products/ProductListView` | Lista, filtro "incluir desativados" e botão "Novo produto". |
| `/products/new` | `views/products/ProductFormView` | Sigla, rótulo e segmentações com autocompletar. |
| `/products/:name` | `views/products/ProductDetailView` | Dados do produto, edição, ativar/desativar (com confirmação) e links para sistema, integrações e desenho. |
| `/products/:name/system` | `views/systems/SystemView` | Composição: adicionar componentes, versão no produto e escolha de versões restrita às disponíveis; pendências destacadas. Somente leitura quando o produto está desativado. |
| `/products/:name/integrations` | `views/integrations/IntegrationsView` | Lista e formulário (origem e destino entre os componentes do sistema, modo, protocolo, permissão e descrição). |
| `/products/:name/diagram` | `views/diagram/DiagramView` | Link direto (RF27). Desenho interativo, menu de exportação, aviso de produto desativado e alternativa textual (tabelas de componentes e integrações). Clicar em um nó abre `/components/:name`. |
| `/components` | `views/components/ComponentListView` | Lista com filtro por tipo. |
| `/components/new` e `/components/:name` | `views/components/ComponentFormView` e `ComponentDetailView` | Formulário por tipo, editor de stack com as duas formas, usos e exclusão com a lista de usos em caso de recusa. |
| `/dictionary` | `views/dictionary/DictionaryView` | Termos por categoria e criação de termo. |
| `/search` | `views/search/SearchView` | Filtros sincronizados com a query string, para a URL ser compartilhável, e resultado com `VersionSourceBadge` ("fixa no componente" / "escolhida no produto"). |

## Abordagem de testes

As metas de cobertura são as das rules: **100% de linhas e ramificações** em `domain` e em `app`, medidas por módulo com o `jacoco-maven-plugin` (goal `check` na fase `verify`). No `app`, a medição junta os dados do Surefire e do Failsafe (`prepare-agent`, `prepare-agent-integration`, `merge`, `report` e `check`). No frontend, a meta é **80%** (linhas, ramificações, funções e instruções) pelo Vitest com `v8`, e `npm run test` falha abaixo dela.

Suítes do backend, separadas por tag do JUnit, conforme [maven.md](../../.agents/rules/maven.md):

| Suíte | Plugin e fase | Tag | Conteúdo |
| --- | --- | --- | --- |
| Unidade do `domain` | `maven-surefire-plugin`, fase `test` | — | `TU-*` do `domain`. |
| Unidade do `app` | `maven-surefire-plugin`, fase `test`, com `<excludedGroups>integration,e2e</excludedGroups>` | exclui `integration` e `e2e` | `TU-*` do `app`. |
| Integração do `app` | `maven-failsafe-plugin`, goals `integration-test` e `verify` | `integration` | `TI-*` do backend: gateways contra MongoDB (Testcontainers, classes `*IT`) e testes de documentação (`@WebMvcTest` com REST Docs, classes `*DocumentationTest`). |
| E2E da API | `maven-failsafe-plugin`, goals `integration-test` e `verify` | `e2e` | `E2E-01` a `E2E-09`. |

- O Failsafe inclui `**/*IT.java` e `**/*Test.java` e filtra pela propriedade `it.groups`, cujo padrão é `integration,e2e`.
- O Surefire e o Failsafe recebem `@{argLine} -javaagent:${org.mockito:mockito-core:jar}`: o caminho do agente vem do goal `properties` do `maven-dependency-plugin`, e o `@{argLine}` preserva o agente do JaCoCo.
- O `asciidoctor-maven-plugin` (`process-asciidoc`) é vinculado à fase `verify`, depois de gerados os snippets em `app/target/generated-snippets`. O HTML vai para `app/target/generated-docs` e não entra no jar *(premissa)*.

Comandos, executados em `backend/`:

```sh
./mvnw test                                                                    # testes de unidade dos dois módulos
./mvnw -pl app -am verify -Dit.groups=integration -Djacoco.haltOnFailure=false # TI-* do backend
./mvnw -pl app -am verify -Dit.groups=e2e -Djacoco.haltOnFailure=false         # E2E-01 a E2E-09
./mvnw verify                                                                  # todas as suítes, cobertura e documentação
```

`./mvnw verify` é o build completo do `AGENTS.md`: executa todas as suítes, verifica a cobertura e precisa de Docker. As execuções parciais servem para diagnóstico e não comprovam a meta de cobertura.

### Testes de unidade

| ID | Nome do caso de teste | Critérios de aceitação | Resultado esperado |
| --- | --- | --- | --- |
| TU-01 | `ProductTest`: aceita sigla `pcr` e recusa sigla com maiúscula, espaço ou vazia | CA-01 | `IllegalArgumentException` com mensagem do formato; sigla válida construída. |
| TU-02 | `CreateProductUseCaseTest`: grava produto com segmentações normalizadas e recusa sigla em uso | CA-01 | Fake com o produto gravado com `pagamentos`; `ProductNameInUseException` sem gravação. |
| TU-03 | `UpdateProductUseCaseTest`: desativa e reativa; recusa produto inexistente | CA-01, CA-21 | `active` alterado; `ProductNotFoundException`. |
| TU-04 | `AvailableVersionsTest`: aceita versão disponível e recusa a 4 com a mensagem das disponíveis | CA-06 | Mensagem exata "A versão 4 do atlante não está entre as disponíveis: 1, 2, 3". |
| TU-05 | `CatalogComponentTest`: aplicação com item fixo e item com `available_versions`; recusa item com as duas formas ou nenhuma, lista vazia ou repetida, e `kind` incompatível com `type` | CA-02 | Formas preservadas; `IllegalArgumentException` em cada recusa. |
| TU-06 | `CreateComponentUseCaseTest`: recusa nome em uso e resolve valores controlados antes de gravar | CA-03, CA-12 | `ComponentNameInUseException` sem gravação; componente gravado com `postgres` e sinônimo registrado após a gravação. |
| TU-07 | `DeleteComponentUseCaseTest`: recusa componente em sistema ou integração, informando os usos; exclui componente livre | CA-04 | `ComponentInUseException` com produtos e integrações; exclusão chamada uma vez. |
| TU-08 | `UpdateComponentUseCaseTest`: recusa remover versão escolhida; aceita acrescentar item com `available_versions`; aceita mudar versão fixa | CA-22, CA-23 | `ChosenVersionInUseException` com `["pcr"]`; gravações aceitas. |
| TU-09 | `ProductSystemTest`: regras 1 a 3 (componente inexistente, repetido, versão fora, escolha ausente) na ordem definida | CA-06, CA-07 | Exceção correspondente com todos os itens da violação. |
| TU-10 | `ProductSystemPendingChoicesTest`: calcula pendências e ignora escolhas obsoletas | CA-07, CA-22 | Lista de `PendingChoice` esperada; escolha de item fixo ignorada. |
| TU-11 | `CreateSystemUseCaseTest`: recusa segundo sistema, produto inexistente e produto desativado | CA-05, CA-21 | `SystemAlreadyExistsException`, `UnknownProductException`, `ProductInactiveException`, sem gravação. |
| TU-12 | `UpdateSystemUseCaseTest`: recusa retirar componente com integrações; descarta escolhas obsoletas | CA-22 (RF33, D-04) | `ComponentHasIntegrationsException` com as integrações; sistema gravado sem a escolha obsoleta. |
| TU-13 | `IntegrationTest`: permissão obrigatória com banco e proibida sem banco; origem diferente do destino | CA-09 | Exceções de permissão e de mesma origem e destino. |
| TU-14 | `CreateIntegrationUseCaseTest`: recusa destino fora do sistema, integração repetida e produto desativado; propaga falha do gateway sem gravar | CA-09, CA-10 | `IntegrationOutsideProductException` com o componente; `DuplicateIntegrationException`; falha propagada e `insert` nunca chamado. |
| TU-15 | `TermNormalizerTest` (parametrizado): `postgresDB`, `postgres DB`, `POSTGRES` → `postgres`; `DB2` → `db2`; `log4j` intacto; `db` sozinho não vira vazio | CA-12, CA-13 | Formas compacta e sem sufixo esperadas. |
| TU-16 | `TermMatcherTest`: correspondência por `match_keys` e sinônimos; `postgis` não corresponde a `postgres` | CA-12, CA-13 | `Optional` com o termo ou vazio. |
| TU-17 | `DictionaryKeyTest`: deriva `spring-boot` de "Spring Boot"; recusa derivação vazia; valida `^[a-z0-9-]+$` | CA-14 | Chave derivada; `IllegalArgumentException`. |
| TU-18 | `ControlledValueResolverTest`: resolve variações, lista sinônimos novos só quando o texto difere, recusa valor sem termo, consulta `framework` e `technology` no item de stack | CA-12, CA-13 | `Resolution` com termos e sinônimos; `UnknownDictionaryTermException` com `field` e categorias. |
| TU-19 | `CreateTermUseCaseTest`: cria termo; variação devolve o existente e registra sinônimo; chave em uso na categoria-par; chave duplicada concorrente devolve o existente | CA-12, CA-14 | `TermCreation` `created`/`matched`; `TermKeyInUseException`. |
| TU-20 | `SuggestTermsUseCaseTest`: prefixo pela forma compacta, exato primeiro, limite respeitado | CA-11 | Ordem e `exact` esperados. |
| TU-21 | `ProductGraphAssemblerTest`: nós com `type`, `kind` e tecnologias com `source`; arestas com `description`, `mode` e `protocol`; pendência com versão nula; produto sem sistema | CA-15 | `ProductGraph` igual ao esperado. |
| TU-22 | `SearchResultAssemblerTest`: atlante 1 só nos produtos com 1; jboss fixo com `source=component`; filtros combinados; componente sem produto; produto desativado excluído por padrão | CA-19, CA-20 | Itens esperados. |
| TU-23 | `SearchCatalogUseCaseTest`: `version` sem `technology` recusado; tecnologia sem termo devolve vazio sem consultar candidatos | CA-19 | `IllegalArgumentException`; resultado vazio e gateway não chamado. |
| TU-24 | DTOs (`ComponentRequest`/`Response`, `ProductRequest`/`Response`, `SystemRequest`/`Response`, `IntegrationRequest`/`Response`, `SearchResponse`, `GraphResponse`): `toDomain`/`fromDomain` preservam formas e nulabilidade | CA-01, CA-02, CA-15, CA-20 | Igualdade com o modelo de referência. |
| TU-25 | Documentos (`ComponentDocument`, `StackItemDocument`, `SystemDocument`, `ProductDocument`, `DictionaryTermDocument`): conversões, item de sistema sem `stack`, `active` ausente lido como `true` | CA-02, CA-08 | Igualdade com o modelo de referência. |
| TU-26 | `ApiExceptionHandlerTest`: cada exceção do domínio vira o status, o `code`, o `detail` e as extensões da tabela; falha de banco vira `503` sem mensagem do driver | CA-03 a CA-10 | `ProblemDetail` esperado por caso. |
| TU-27 | `LogSanitizerTest`: remove URIs `mongodb://usuario:<DB_PASSWORD_FICTICIA>@...` e `mongodb+srv://` e neutraliza quebras de linha | — (logs.md) | Texto com `[REMOVIDO]`, sem fragmentos. |
| TU-28 | `shapes.test.ts`: cada `type`/`kind` mapeia para a forma C4 | CA-15 | Forma esperada por caso. |
| TU-29 | `relLabel.test.ts` e `toFlowElements.test.ts`: rótulo com descrição, modo e protocolo; nós com nome acessível "nome (Forma)"; fronteira do produto | CA-15, CA-16 | Elementos e rótulos esperados. |
| TU-30 | `layout.test.ts`: todos os nós recebem posição; grafo vazio não falha | CA-15 | Posições numéricas para todos os nós. |
| TU-31 | `identifiers.test.ts`: aliases seguros e únicos (`atl.client.batch.01`, colisões, início numérico) | CA-17 | Aliases esperados. |
| TU-32 | `exporters/*.test.ts` (um por formato): grafo pequeno com container, banco, fila, pessoa e sistema externo comparado ao texto esperado | CA-17 | Mermaid C4, flowchart, draw.io, JSON, Structurizr e C4-PlantUML iguais ao esperado. |
| TU-33 | `exportImage.test.ts`: calcula limites e viewport e chama o html-to-image com dimensões e fundo | CA-17 | Chamadas com os parâmetros esperados (html-to-image simulado). |
| TU-34 | `services/*.test.ts`: URL a partir de `VITE_API_URL`, método, corpo e conversão; `ApiError` com `code`, `detail` e extensões do `ProblemDetail` | CA-03 a CA-10 | Chamadas e erros esperados. |
| TU-35 | `useDictionarySuggestions.test.ts`: busca a cada tecla, cancela a requisição anterior e ignora resposta obsoleta | CA-11 | Sugestões da última digitação; `abort` chamado. |
| TU-36 | `DictionaryAutocomplete.test.tsx`: seleção por teclado, "Será gravado como postgres" com `exact`, opção "Salvar como termo novo" sem correspondência, `Escape` fecha | CA-11, CA-12, CA-14 | Callbacks e textos visíveis esperados. |
| TU-37 | `VersionChoiceSelect.test.tsx` e `VersionSourceBadge.test.tsx`: só versões disponíveis; campo pendente com `aria-invalid`; rótulos de origem | CA-06, CA-07, CA-20 | Opções e textos esperados. |

- **Backend:** os casos de uso são testados com fakes em memória fiéis aos contratos dos gateways (Liskov). Mockito é usado só para verificar ausência de gravação e propagação de falha. Não há Spring nem Docker no `domain`. Os nomes dos métodos ficam em português, em `snake_case`, com Arrange/Act/Assert.
- **Frontend:** as funções de `c4/` são testadas sem renderizar; `fetch` é simulado só nos testes de `services/`, e o módulo de `services/`, nos de hooks e views. O canvas do React Flow não é renderizado no `jsdom`.
- **Cenários críticos:** regras de domínio 1 a 6, normalização com valores de referência, origem da versão e conversores de exportação.

### Testes de integração

| ID | Nome do caso de teste | Critérios de aceitação | Resultado esperado |
| --- | --- | --- | --- |
| TI-01 | `MongoProductGatewayIT`: insere, consulta e edita; sigla duplicada vira `ProductNameInUseException`; lista sem desativados por padrão | CA-01 | Documento em snake_case; exceção do domínio; filtro aplicado. |
| TI-02 | `MongoComponentGatewayIT`: grava e lê as duas formas de stack e os três formatos de `info`; `_id` duplicado vira `ComponentNameInUseException` | CA-02, CA-03 | Ida e volta sem perda; exceção do domínio. |
| TI-03 | `MongoComponentUsagesGatewayIT`: encontra sistemas e integrações (origem e destino) que usam o componente | CA-04 | `ComponentUsages` completo. |
| TI-04 | `MongoSystemGatewayIT`: duas inserções concorrentes para o mesmo produto, uma gravada e outra recusada; item sem `stack` gravado sem o campo | CA-05 | Exatamente uma `SystemAlreadyExistsException`. |
| TI-05 | `MongoSystemGatewayIT`: o mesmo componente em dois produtos com versões de atlante diferentes | CA-08 | Cada sistema lido com a sua escolha. |
| TI-06 | `MongoIntegrationGatewayIT`: duas inserções concorrentes da mesma integração; `findByProductAndComponent` | CA-10 | Exatamente uma `DuplicateIntegrationException`. |
| TI-07 | `MongoDictionaryGatewayIT`: busca exata por `match_keys`, prefixo escapado (`c++`), `addSynonym` idempotente com atualização de `match_keys`, índice único entre termos | CA-11, CA-12, CA-14 | Termos esperados; sem duplicata. |
| TI-08 | `MongoSearchCatalogGatewayIT`: `$elemMatch` não casa nome de um item com versão de outro; candidatos de atlante 1 e de jboss; componente sem sistema | CA-19, CA-20 | Candidatos esperados. |
| TI-09 | `MongoIndexConfigurationIT`: os índices da seção de coleções são criados na subida | CA-05, CA-10, CA-12 | `listIndexes` contém os índices, com `unique` onde especificado. |
| TI-10 | `MongoFailureIT`: com o container pausado, uma operação gera `ERROR` sanitizado e lança a exceção de falha, sem virar vazio ou `404` | — (logs.md) | Log com `recurso`, `operacao` e sem URI; exceção preservando a causa. |
| TI-11 | `HealthLoggingIT`: `GET /actuator/health` (com e sem query string) não gera log | — (logs.md) | Nenhuma linha de log capturada. |
| TI-12 | `ProductControllerDocumentationTest`: listar, criar (`201` com `Location`), consultar, editar, desativar, `404` e `409` | CA-01 | Snippets `products/*` gerados; status e campos verificados. |
| TI-13 | `ComponentControllerDocumentationTest`: as duas formas de stack, cada `info`, nome em uso, exclusão em uso, usos e `chosen-version-in-use` | CA-02, CA-03, CA-04, CA-23 | Snippets `components/*`. |
| TI-14 | `SystemControllerDocumentationTest`: criar, consultar com pendências, editar, segundo sistema, versão indisponível, escolha pendente, componente com integrações | CA-05, CA-06, CA-07, CA-22 | Snippets `systems/*`. |
| TI-15 | `IntegrationControllerDocumentationTest`: CRUD, fora do produto, repetida, permissão, produto desativado | CA-09, CA-10 | Snippets `integrations/*`. |
| TI-16 | `DictionaryControllerDocumentationTest`: sugestões (prefixo, exato, vazio), listar, criar (`201`, `200` variação, `409`) | CA-11, CA-12, CA-14 | Snippets `dictionary/*`. |
| TI-17 | `GraphControllerDocumentationTest`: grafo completo, produto sem sistema e `404` | CA-15 | Snippets `graph/*`. |
| TI-18 | `SearchControllerDocumentationTest`: filtros combinados, origem da versão, vazio e `400` | CA-19, CA-20 | Snippets `search/*`. |
| TI-19 | `ProductFormView.test.tsx` e `ProductDetailView.test.tsx`: preenche com autocompletar, envia e navega para o produto; exibe o `detail` de um `409`; desativar pede confirmação e mostra o produto como desativado | CA-01, CA-21 | Navegação e mensagem visíveis. |
| TI-20 | `ComponentFormView.test.tsx`: aplicação com item fixo e item variável enviada corretamente; exibe nome em uso | CA-02, CA-03 | Corpo enviado e mensagem visíveis. |
| TI-21 | `ComponentDetailView.test.tsx`: exclusão recusada mostra produtos e integrações | CA-04 | Lista de usos visível. |
| TI-22 | `SystemView.test.tsx`: escolha restrita às disponíveis; `422 missing-version-choice` marca o campo; `422 version-not-available` mostra as disponíveis; somente leitura com produto desativado; pendência após edição do componente destacada | CA-06, CA-07, CA-08, CA-21, CA-22 | Campos e mensagens esperados. |
| TI-23 | `IntegrationsView.test.tsx`: origem e destino listam só componentes do sistema; recusas exibidas | CA-09, CA-10 | Opções e mensagens esperadas. |
| TI-24 | `DiagramView.test.tsx`: alternativa textual lista componentes e integrações; aviso de produto desativado; menu de exportação aciona cada conversor | CA-15, CA-17, CA-18 | Tabelas e downloads simulados. |
| TI-25 | `SearchView.test.tsx`: filtros na query string, resultado com origem da versão e estado vazio | CA-19, CA-20 | URL, linhas e badges esperados. |

- Os testes do MongoDB usam um único `MongoDBContainer` por suíte, com a mesma imagem e tag do `compose.yaml`, e limpam as coleções entre os testes. Os índices são criados pela configuração da aplicação.
- Os testes de documentação usam `@WebMvcTest` com dublês dos casos de uso, `@AutoConfigureRestDocs`, modo estrito de campos e dados sintéticos (`pcr`, `connector-cd-plugin`, `db-firp-core`, `atlante`, `jboss`).
- `TI-19` a `TI-25` rodam no Vitest, com hooks e componentes reais e só `services/` simulado.

### Testes E2E

| ID | Nome do caso de teste | Critérios de aceitação | Resultado esperado |
| --- | --- | --- | --- |
| E2E-01 | API — jornada de produto: criar (`201` + `Location`), consultar, listar, editar, desativar e ocultar da lista, reativar | CA-01 | Respostas e listas refletem cada passo. |
| E2E-02 | API — componentes: aplicação com as duas formas, banco e fila com `technology`, `kind` e `version`, `_id` exposto como `name`, nome em uso `409` | CA-02, CA-03 | Corpos esperados; documento em snake_case. |
| E2E-03 | API — exclusão de componente em uso recusada com produtos e integrações | CA-04 | `409 component-in-use` com `usages`. |
| E2E-04 | API — sistemas: segundo sistema `409`; atlante 4 `422` com disponíveis; sem escolha `422` com pendência; mesmo componente em dois produtos com versões distintas; nova tecnologia variável no componente gera `pending_choices`; remover versão escolhida `409 chosen-version-in-use` | CA-05, CA-06, CA-07, CA-08, CA-22, CA-23 | Status, códigos e versões por produto. |
| E2E-05 | API — integrações: destino fora `422`; repetida `409`; banco só com `read`/`write`; gravações simultâneas, uma aceita | CA-09, CA-10 | Status e códigos esperados. |
| E2E-06 | API — dicionário: `post` sugere `postgres`; `postgresDB`, `postgres DB` e `POSTGRES` gravam `postgres` e viram sinônimos; `DB2` grava `db2`; `postgis` não corresponde; termo novo passa a ser sugerido | CA-11, CA-12, CA-13, CA-14 | Respostas e documento do termo esperados. |
| E2E-07 | API — grafo com nós (`type`, `kind`) e arestas (`description`, `mode`, `protocol`); produto inexistente `404` | CA-15, CA-18 | Grafo esperado. |
| E2E-08 | API — busca: atlante 1 só produtos com 1; jboss com `source=component`; filtros combinados | CA-19, CA-20 | Itens esperados. |
| E2E-09 | API — produto desativado: sistema e integrações `409 product-inactive`; fora da busca por padrão e presente com `include_inactive`; grafo com `product.active: false` | CA-21 | Status e resultados esperados. |
| E2E-10 | UI `registration.spec.ts` — cadastra produto, componentes, sistema e integração pela interface e navega do produto ao sistema; a escolha de atlante mostra só as disponíveis, e salvar sem escolher indica o campo; nome em uso exibe a mensagem | CA-01, CA-02, CA-03, CA-07 | Elementos visíveis nas listas; campo pendente e mensagem anunciados. |
| E2E-11 | UI `registration.spec.ts` — exclusão de componente em uso exibe produtos e integrações | CA-04 | Lista de usos visível. |
| E2E-12 | UI `dictionary.spec.ts` — `post` sugere `postgres`; `POSTGRES` grava e exibe `postgres`; termo novo salvo passa a ser sugerido; uma jornada só pelo teclado | CA-11, CA-12, CA-14 | Sugestões e valores exibidos. |
| E2E-13 | UI `c4-diagram.spec.ts` — cada elemento com a forma C4 do tipo (nome acessível "nome (Forma)"); integração mostra descrição, modo e protocolo; clique abre o cadastro; link do produto abre o desenho; alternativa textual | CA-15, CA-16, CA-18 | Elementos e navegação esperados. |
| E2E-14 | UI `export.spec.ts` — cada formato gera download com nome e extensão; assinatura PNG, raiz `<svg>`, JSON legível, `C4Container`, `flowchart`, `<mxfile>`, `workspace`, `@startuml` | CA-17 | Arquivos válidos. |
| E2E-15 | UI `search.spec.ts` — atlante 1 só produtos com 1; jboss indica "fixa no componente" | CA-19, CA-20 | Linhas e badges esperados. |

- **E2E da API (`E2E-01` a `E2E-09`):** `@SpringBootTest(webEnvironment = RANDOM_PORT)`, cliente HTTP real e MongoDB por Testcontainers, em `backend/app/src/test/java/com/nuclea/catalog/e2e/`. Cada teste usa nomes exclusivos.
- **E2E da interface (`E2E-10` a `E2E-15`):** Playwright em `e2e/` com Chromium.
  - O `webServer` sobe o backend (`./mvnw -pl app -am spring-boot:run` em `../backend`, `SERVER_PORT=18080`, `SPRING_DATA_MONGODB_URI=mongodb://localhost:27017/catalog-e2e` e `CATALOG_CORS_ALLOWED_ORIGINS=http://localhost:15173`) e o frontend (`VITE_API_URL=http://localhost:18080`, porta `15173`).
  - O `globalSetup` apaga o banco `catalog-e2e`, e as fixtures em `e2e/fixtures/` criam os dados pela API com nomes derivados de `testInfo`.
  - Portas e URIs vêm de `e2e/.env` (dotenv), com valores padrão documentados em `e2e/.env.example`.
  - Os localizadores são acessíveis, sem `waitForTimeout`, com `trace: 'on-first-retry'`.
- **Validação manual no QA:** as metas de desempenho do PRD (desenho em até 3 s e busca em até 2 s) são medidas no QA com uma massa no volume do PRD (cerca de 300 componentes e 50 produtos). Elas não viram asserções de tempo automatizadas, que seriam instáveis.

## Sequenciamento do desenvolvimento

### Ordem de construção

1. **Fundação do backend:**
   - `backend/pom.xml` agregador (`<packaging>pom</packaging>`, parent `spring-boot-starter-parent` 4.1.2, `java.version=25`, módulos `domain` e `app`), `domain/pom.xml` (biblioteca, sem `spring-boot-maven-plugin`) e `app/pom.xml` (executável);
   - propriedade `spring-boot.run.skip` em `true` no POM raiz, herdada pelo `domain`, e em `false` no `app`. Com `-am`, o `./mvnw -pl app -am spring-boot:run` executa o goal também no POM raiz e no `domain`, que não têm classe principal; sem a propriedade, o build falha no POM raiz com "Unable to find a suitable main class". Comportamento verificado com Maven 3.10.3 e Spring Boot 4.1.2;
   - Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`, tipo `only-script`, Maven 3.10.3 com `distributionSha256Sum`) e `maven-enforcer-plugin` exigindo JDK 25 e Maven 3.10.x;
   - Surefire e Failsafe separados por tag, Mockito como agente Java, JaCoCo com 100% por módulo, Asciidoctor e REST Docs;
   - `compose.yaml`, `application.yml`, propriedades tipadas, timeouts, `MongoIndexConfiguration`, CORS e Actuator `health`;
   - `ApiExceptionHandler`, `LogSanitizer` e o `.gitignore` atualizado.

   É a base de todas as demais tarefas.
2. **Dicionário:** normalização, `match_keys`, sugestões, criação de termo e `ControlledValueResolver`. Todos os cadastros dependem dos valores controlados.
3. **Produtos:** CRUD sem exclusão, `active` e o produto desativado.
4. **Componentes:** cadastro com formas de stack, usos, exclusão bloqueada e edição em uso (`chosen-version-in-use`).
5. **Sistemas:** regras 1 a 3, pendências, unicidade por produto e retirada de componente com integrações.
6. **Integrações:** regras 4 e 5, permissão e unicidade.
7. **Grafo e busca:** `ProductGraphAssembler`, agregação de busca e `SearchResultAssembler`. Fecham as suítes `E2E-01` a `E2E-09`.
8. **Fundação do frontend:**
   - Vite, React, TypeScript, Tailwind, React Router, ESLint e Vitest com cobertura;
   - `httpClient`, `ApiError`, `ProblemAlert` e o layout com navegação;
   - `DictionaryAutocomplete` com `useDictionarySuggestions`.
9. **Telas de cadastro:** produtos, componentes, sistema, integrações e dicionário.
10. **Desenho C4:** `c4/` (formas, layout ELK, aliases e conversores), `components/c4/`, `DiagramView` com link direto, alternativa textual e exportações.
11. **Busca:** `SearchView` com filtros na URL e origem da versão.
12. **E2E da interface:** projeto `e2e/`, fixtures, `globalSetup` e as seis jornadas. Depende de backend e frontend completos.

As etapas 2 a 7 podem avançar em paralelo com a 8, que depende só do contrato desta TechSpec.

### Dependências técnicas

- **Ambiente:** JDK 25, que compila o código e executa o Maven (o Wrapper baixa o Maven 3.10.3; outro JDK só por `~/.m2/toolchains.xml`, sem versionar), Docker (compose de desenvolvimento, Testcontainers e `./mvnw verify`), Node.js LTS com npm e Chromium do Playwright.
- **Versões do backend:**
  - Spring Boot **4.1.2**, a versão de correção mais recente da linha 4.1 (23/10/2026), indicada como estável na documentação oficial (D-20); atualizar só para patches 4.1.x posteriores;
  - Spring Data MongoDB, driver, JUnit Jupiter (linha 6 no Spring Boot 4), Mockito, Testcontainers 2.x (`org.testcontainers.mongodb.MongoDBContainer`) e REST Docs gerenciados pelo BOM do Spring Boot;
  - plugins `maven-surefire-plugin`, `maven-failsafe-plugin`, `maven-dependency-plugin` e `spring-boot-maven-plugin` gerenciados pelo parent do Spring Boot; `jacoco-maven-plugin`, `asciidoctor-maven-plugin` (com `spring-restdocs-asciidoctor`) e `maven-enforcer-plugin` com versão fixada em `<pluginManagement>` quando o parent não a fornecer, compatíveis com Java 25.
- **Versões do frontend:**
  - React 19, Vite, TypeScript, Tailwind CSS 4 (`@tailwindcss/vite`), React Router 7, `@xyflow/react` 12 e `elkjs`, nas versões estáveis vigentes, fixadas no `package-lock.json`;
  - `html-to-image` fixado em `1.11.11`, como no exemplo oficial do React Flow, que aponta problemas de exportação em versões posteriores;
  - Vitest com `@vitest/coverage-v8`, Testing Library (`react`, `user-event`, `jest-dom`) e `jsdom`;
  - Playwright em `e2e/` com `dotenv`.
- **Serviços externos:** nenhum.

## Monitoramento e observabilidade

- **Health check:** `spring-boot-starter-actuator`, expondo só `health` (`management.endpoints.web.exposure.include=health`), com o indicador do MongoDB. As chamadas a `/actuator/health` e aos seus subcaminhos não geram nenhum log (`TI-11`). Não há stack de métricas na v1 *(premissa)*.
- **Formato dos logs:** SLF4J/Logback com timestamp ISO-8601 com fuso explícito, nível, logger e mensagem `chave=valor` (`evento`, `recurso`, `operacao` e identificadores). Quebras de linha e caracteres de controle das entradas são neutralizados, e nenhum payload ou `description` é registrado.

| Nível | Evento | Onde |
| --- | --- | --- |
| `INFO` | `configuracao_mongo`: host, porta, banco e timeouts, sem usuário, senha ou opções da URI | `MongoClientConfiguration`, uma vez na subida. |
| `INFO` | `indices_confirmados`: lista dos índices criados ou confirmados | `MongoIndexConfiguration`. |
| `INFO` | `termo_criado` e `sinonimo_registrado`, com `termo` e `variacao` | Gateway do dicionário, após a gravação. |
| `WARN` | `documento_inesperado`: documento fora do formato (item de stack sem `version` nem `available_versions`, `type` desconhecido) | Conversão `toDomain` dos documentos. |
| `ERROR` | `falha_banco`: recurso, operação, identificadores, `tipoErro`, `duracaoMs` e mensagem original sanitizada | Gateways Mongo, uma vez por falha. |
| `ERROR` | `falha_indices`: falha ao criar índices, que interrompe a subida | `MongoIndexConfiguration`. |
| `ERROR` | `erro_inesperado` | `ApiExceptionHandler`, para exceções não mapeadas. |

- Recusas previstas no contrato (`400`, `404`, `409`, `422`) não geram `ERROR` nem stack trace. `DuplicateKeyException` é recusa do domínio, não falha.
- O log de consultas do `MongoTemplate` e o `DEBUG` do driver ficam desligados por padrão.

## Considerações técnicas

### Principais decisões

| ID | Decisão | Justificativa | Alternativas descartadas |
| --- | --- | --- | --- |
| D-01 | O produto é identificado pela sigla imutável no `_id`, exposta como `name` no JSON, com `label` editável e `active`. | Pedido do usuário. Mantém `systems.product` e `integrations.product` estáveis e o link direto legível. | `_id` igual ao nome editável (exigiria refazer referências); `ObjectId` (links ilegíveis). |
| D-02 | Produtos não são excluídos. Um produto desativado fica fora das listas e da busca por padrão, o desenho e o link continuam abrindo com aviso, e sistema e integrações ficam somente leitura. | Pedido do usuário, registrado no PRD como RF31 e CA-21. Preserva o histórico sem exclusão em cascata. | Exclusão em cascata; marcador apenas visual. |
| D-03 | A edição de componente em uso é aceita. Um item novo com `available_versions` gera pendência nos sistemas. Remover uma versão escolhida é recusado. Escolhas obsoletas são ignoradas na leitura e descartadas no próximo salvamento. | Confirmado com o usuário, registrado no PRD como RF32, CA-22 e CA-23. Evita o impasse de não poder acrescentar tecnologia variável a um componente em uso, sem aceitar referência quebrada. | Recusar toda edição que afete sistemas; gravar uma versão inicial em todos os sistemas (escrita em vários documentos sem transação). |
| D-04 | Retirar do sistema um componente com integrações no produto é recusado, listando as integrações. | Registrado no PRD como RF33 *(premissa)*. Coerente com RF7 e RF13 e com a preferência do usuário por não apagar dados em cascata. | Apagar as integrações em cascata. |
| D-05 | As categorias são `language`, `framework`, `technology`, `segmentation`, `sub-segmentation` e `protocol`. A stack usa `framework` e `technology`, com chaves exclusivas entre as duas, e a subsegmentação é independente. | Escolha do usuário. Cobre jboss, atlante e spring-boot sem forçar uma classificação única. | Subsegmentação ligada à segmentação; stack só com `framework`. |
| D-06 | A normalização usa a forma compacta e a sem sufixo, gravadas em `match_keys` com índice único por categoria. A comparação é sempre exata ou por prefixo; nunca por similaridade. | Atende RF16 a RF18 com consultas indexadas, sem carregar categorias em memória (code-standards), e garante "nenhum termo duplicado" sob concorrência. | Carregar a categoria e comparar em Java; similaridade de texto (proibida no `AGENTS.md`). |
| D-07 | Valor controlado sem termo é recusado com `422 unknown-term`; o termo novo é criado explicitamente. Uma variação enviada ao `POST /dictionary/terms` devolve o termo existente (`200`). | Regra 6 e RF19: a criação é uma ação consciente, e a variação nunca vira termo. | Criar o termo automaticamente na gravação do componente. |
| D-08 | Os status são `400` (forma), `404`, `409` (conflito com o estado atual), `422` (regra semântica do payload) e `503` (banco), sempre com `ProblemDetail` e `code`. | Permite ao frontend mapear os campos pendentes pelas extensões, sem reimplementar as regras. | Usar só `400` para todas as recusas. |
| D-09 | O desenho e todas as exportações ficam no frontend: React Flow com ELK (`elkjs`, layout `layered`, roteamento ortogonal) e html-to-image para PNG e SVG. | O `AGENTS.md` exige um backend sem lógica de desenho. O ELK roteia arestas e reserva espaço para rótulos; o dagre não roteia arestas. | Dagre; exportação no backend (Structurizr ou PlantUML no servidor). |
| D-10 | Na busca, o gateway pré-filtra com uma agregação indexada e `$elemMatch`, e o `domain` decide a versão final e a origem. | Respeita "o gateway lê, o domínio decide" e mantém a regra de origem testável sem banco. | Toda a lógica numa agregação Mongo (sem testes de unidade da regra); filtrar coleções inteiras em Java. |
| D-11 | O MongoDB de desenvolvimento sobe pelo `backend/compose.yaml`, com `mongo:8.0.<patch>` fixado, banco `catalog` e banco `catalog-e2e` para o Playwright. Os testes de backend usam Testcontainers com a mesma imagem. A variável `SPRING_DATA_MONGODB_URI` é mapeada para `spring.mongodb.uri`. | Escolha do usuário, com versão igual para todos. Preserva a variável do `AGENTS.md` com a propriedade renomeada no Spring Boot 4. | `docker run` manual com `mongo:latest`. |
| D-12 | Não há transações multidocumento; a ordem das escritas evita referências quebradas. | O MongoDB de desenvolvimento não é replica set (clean-architecture.md, §8), e o volume é baixo. | Replica set só para transações. |
| D-13 | A API não tem prefixo de caminho nem paginação. As listas vêm ordenadas, e os nomes seguem os exemplos das rules (`/products`, `/components/{name}`). | Volume baixo; consistência com rules e exemplos de REST Docs. | Prefixo `/api`; paginação. |
| D-14 | Os testes de documentação (`@WebMvcTest`) e os de gateway rodam no Failsafe com a tag `integration`, e os E2E da API, com a tag `e2e`; o Surefire exclui as duas tags. `./mvnw verify` executa todas as suítes, a cobertura e o Asciidoctor (fase `verify`). | Testes com contexto Spring não são unitários (unit-tests.md); maven.md manda separar Surefire e Failsafe por tag; o build precisa executar todas as suítes. | Rodar os testes de documentação no Surefire; perfis Maven para cada suíte. |
| D-15 | O nome do componente segue `^[a-z0-9][a-z0-9._-]*$` *(premissa)*. | Evita duplicatas que diferem só por caixa (`Firp-Core` e `firp-core`) e permite os nomes reais com ponto. | Nome livre. |
| D-16 | Na integração, `protocol` é obrigatório (dicionário), `description` é opcional e `permission` é obrigatória só com banco; origem e destino são diferentes, e o produto é imutável na edição *(premissa)*. | O rótulo C4 precisa de modo e protocolo (RF22), e a permissão só tem sentido com banco. | Protocolo opcional. |
| D-17 | Os tipos do frontend espelham o contrato snake_case, sem conversão para camelCase. | Evita uma camada de mapeamento e as divergências que ela traz; os services só tipam e tratam erros. | Converter cada resposta para camelCase. |
| D-18 | A implantação fora do ambiente local fica fora do escopo da v1 *(premissa)*. | O PRD não define o ambiente de produção; a configuração por variáveis de ambiente já permite implantar depois. | Dockerfiles e compose de produção agora. |
| D-19 | O backend é construído com **Maven**: Maven Wrapper (Maven 3.10.3, tipo `only-script`), POM agregador com parent `spring-boot-starter-parent` e `java.version=25`, e módulos `domain` e `app`. O JDK 25 compila o código e executa o Maven, e o `maven-enforcer-plugin` falha cedo com outro JDK. | Decisão explícita do usuário. [maven.md](../../.agents/rules/maven.md) passa a valer para o backend, e [gradle.md](../../.agents/rules/gradle.md) deixa de valer. O repositório ainda não tem build, então não há migração. | Gradle Kotlin DSL, previsto antes no `AGENTS.md` e nas rules. |
| D-20 | Spring Boot **4.1.2**, a versão de correção mais recente da linha 4.1, em vez da 4.2. | Decisão do usuário: a linha 4.1 é a estável mais madura, e a 4.1.2 é a indicada como estável na documentação oficial. Ela é compatível com o JDK 25 e já usa `spring.mongodb.uri`. | Spring Boot 4.2.x, recém-lançado e sem confirmação oficial da versão final na pesquisa. |

### Riscos conhecidos

| Risco | Mitigação |
| --- | --- |
| O diagrama C4 do Mermaid ainda é experimental e pode renderizar de forma diferente entre versões. | Exportar também o Mermaid flowchart; os testes validam a estrutura do texto, não a renderização; documentar a versão do Mermaid usada na validação manual. |
| O html-to-image tem problemas conhecidos de exportação em versões após a 1.11.11 e com estilos externos. | Fixar a `1.11.11`; renderizar as formas só com Tailwind e SVG inline; `E2E-14` valida PNG e SVG reais no Chromium. |
| O bundle do `elkjs` é grande. | Carregar a rota do desenho sob demanda (`React.lazy`); usar o `elk.bundled.js` só nessa rota. |
| Sem transações, uma falha entre a gravação e o registro do sinônimo deixa o sinônimo faltando. | Ordem de escrita documentada; o sinônimo é registrado na próxima ocorrência; log `ERROR`. |
| Corrida entre editar um componente (removendo uma versão) e salvar um sistema com essa versão. | Volume e concorrência baixos (PRD); a leitura tolera e expõe a inconsistência como pendência; risco aceito. |
| Um sufixo ignorado pode unir termos diferentes (por exemplo, `couchdb` e `couch`). | Lista mínima (`db`, `database`) em constante documentada; testes com valores de referência; um termo novo só é criado quando não há correspondência, e o termo final aparece para a pessoa antes de salvar. |
| O MongoDB 8.0 pode falhar ao iniciar em kernel Linux 6.19 (aviso oficial da MongoDB), o que afeta CI e runners. | Fixar a tag e validar o ambiente de CI; o Docker Desktop no macOS usa kernel próprio. |
| A meta de 100% de ramificações no `app` exige cobrir os caminhos de falha dos gateways. | `TI-10` cobre as falhas contra o container pausado; manter os adaptadores finos. |
| A regra de no máximo 30 linhas por componente React e por função TS, com arquivos de até 100 linhas, exige muitos arquivos pequenos nas telas e nos conversores. | Um conversor por arquivo, com funções auxiliares em `c4/exporters/` e subcomponentes por tela. |
| O `AGENTS.md` está desatualizado em relação a esta TechSpec (produto, categorias, compose, `match_keys`). | Atualizar o `AGENTS.md` na primeira tarefa (ver arquivos dependentes). |

### Conformidade com o AGENTS.md e as rules

Foram lidos o [`AGENTS.md`](../../AGENTS.md), que é o mesmo arquivo do `CLAUDE.md`, e todas as rules em `.agents/rules/`:

| Rule | Aplicação nesta TechSpec |
| --- | --- |
| [folder-structure.md](../../.agents/rules/folder-structure.md) | Pastas e pacotes de `frontend/`, `backend/app`, `backend/domain` e `e2e/` seguidos à risca; nomes `CatalogComponent` e `ProductSystem`; testes do backend em `src/test/java` de cada módulo e do frontend ao lado do código. Na raiz de `backend/`, `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/` e `compose.yaml`, como na árvore da rule (D-19). |
| [clean-architecture.md](../../.agents/rules/clean-architecture.md) | Dependência só `app → domain`; regras 1 a 6 no `domain`; portas por necessidade do caso de uso; índices únicos no `app/config/mongo` reforçando garantias do domínio; controllers só com protocolo; sem transações no domínio. |
| [code-standards.md](../../.agents/rules/code-standards.md) | Classes Java com até 150 linhas e métodos com até 30; até três parâmetros (records de contrato são exceção prevista); interfaces na injeção; `toDomain`/`fromDomain` nos tipos de borda; nenhum Mapper nem gateway genérico; constantes para coleções, campos e sufixos; `$elemMatch` na busca. |
| [java.md](../../.agents/rules/java.md) | Java 25 sem preview; `sealed` para `StackItem` e `ComponentInfo`; enums com `switch` exaustivo; versões como texto; `Locale.ROOT` na normalização; `@JsonProperty` e `@Field` fixando snake_case; nenhum nome totalmente qualificado. |
| [maven.md](../../.agents/rules/maven.md) | Aplicável (D-19): Maven Wrapper `only-script` com `distributionSha256Sum`; Maven 3.10.3, sem Maven 4; `java.version=25` pelo parent do Spring Boot (sem `source`/`target`); POM agregador com `modelVersion` 4.0.0; módulos `domain` e `app` com dependência por `${project.version}`; versões pelo BOM e `<pluginManagement>`; Surefire para unidade e Failsafe para `integration` e `e2e`; `spring-boot-maven-plugin` só no `app`; enforcer com JDK 25; `verify` como fase de validação; sem `-DskipTests` para declarar build verde. |
| [gradle.md](../../.agents/rules/gradle.md) | Não aplicável: o backend usa Maven por decisão do usuário (D-19). |
| [logs.md](../../.agents/rules/logs.md) | Tabela de eventos e níveis; sanitização da URI; health sem logs; `DuplicateKeyException` sem `ERROR`; falhas sempre registradas no adaptador. |
| [spring-rest-docs.md](../../.agents/rules/spring-rest-docs.md) | Nenhuma anotação Swagger/OpenAPI; `TI-12` a `TI-18` geram os snippets; `index.adoc` em `app/src/docs/asciidoc/`. `asciidoctor-maven-plugin` como na rule: `spring-restdocs-mockmvc` em `test`, `spring-restdocs-asciidoctor` como dependência do plugin e `process-asciidoc` na fase `verify`. |
| [unit-tests.md](../../.agents/rules/unit-tests.md) | As quatro suítes da rule, no Maven: Surefire para unidade de `domain` e `app` e Failsafe para `integration` e `e2e`; 100% de linhas e ramificações por módulo com o `jacoco-maven-plugin`; Mockito como agente Java; fakes fiéis; nomes em `snake_case`. |
| [e2e-tests.md](../../.agents/rules/e2e-tests.md) | `E2E-01` a `E2E-09` cobrem as jornadas listadas na rule, com Testcontainers e tag `e2e`, executados pelo Failsafe (`./mvnw -pl app -am verify -Dit.groups=e2e`), como prevê a rule. |
| [code-standards-frontend.md](../../.agents/rules/code-standards-frontend.md) | Arquivos com até 100 linhas e funções com até 30; até três parâmetros; sem comentários; constantes para formatos e nomes de arquivo; nenhum segredo (só `VITE_API_URL`). |
| [javascript-typescript.md](../../.agents/rules/javascript-typescript.md) | Sem `any`; `unknown` na leitura do `ProblemDetail`; `const`, `===`, imutabilidade; `npm run lint`. |
| [react.md](../../.agents/rules/react.md) | Componentes com até 30 linhas e props explícitas; backend acessado só em `services/`, via hooks; `useEffect` só para requisições; ARIA no autocompletar e nos nós do desenho; Tailwind. |
| [node.md](../../.agents/rules/node.md) | npm com `package-lock.json` em `frontend/` e `e2e/`. O Vite carrega `.env` nativamente no frontend, então o `dotenv` só é usado em `e2e/`. |
| [tests-frontend.md](../../.agents/rules/tests-frontend.md) | Cobertura de 80% com falha abaixo dela; pirâmide e ordem de criação (`c4/` primeiro). |
| [unit-tests-frontend.md](../../.agents/rules/unit-tests-frontend.md) | Vitest, Testing Library, `jsdom`, `restoreMocks`/`unstubEnvs`/`unstubGlobals`; React Flow não renderizado em unidade. |
| [e2e-tests-frontend.md](../../.agents/rules/e2e-tests-frontend.md) | Seis jornadas por arquivo, `webServer` com portas próprias, banco `catalog-e2e` apagado no `globalSetup` e fixtures pela API. |

Alterações aplicadas em 14/12/2026 para alinhar os documentos a esta TechSpec:

- **`AGENTS.md`:**
  - produto (sigla no `_id` exposta como `name`, `label`, `active`, sem exclusão);
  - formato do nome do componente;
  - pendências e escolhas obsoletas nos sistemas;
  - campos obrigatórios das integrações;
  - categorias do dicionário e `match_keys`;
  - regras de domínio 7 a 10 e todos os índices;
  - Maven com JDK 25 e Spring Boot 4.1.2;
  - `spring.mongodb.uri` a partir de `SPRING_DATA_MONGODB_URI`, CORS e convenção de erros;
  - `compose.yaml`, comandos `./mvnw` e portas e banco dos E2E da interface.
- **PRD:**
  - US1, RF1 e CA-01 (sigla e nome de exibição, sem exclusão);
  - RF31 e CA-21 (desativação de produto);
  - RF32, CA-22 e CA-23 (edição de componente em uso);
  - RF33 (retirada de componente com integrações, *premissa*);
  - casos de borda, categorias do dicionário, restrição de Java 25 e Maven e itens fora do escopo.
- **Rules:** `folder-structure.md`, `spring-rest-docs.md`, `unit-tests.md`, `e2e-tests.md`, `e2e-tests-frontend.md`, `code-standards.md`, `clean-architecture.md` e `java.md` passaram a descrever o Maven (D-19), e `maven.md` passou a excluir do Surefire também a tag `integration`.

### Conformidade com skills

- **`criar-tasks`:** próximo passo. Decompõe esta TechSpec em tarefas usando os IDs `TU-*`, `TI-*` e `E2E-*` como fonte dos testes.
- **`executar-task`:** implementa cada tarefa conforme esta TechSpec.
- **`executar-review`:** verifica a conformidade com as rules e a aderência aos contratos.
- **`executar-qa`:** valida os CA-01 a CA-23 no navegador, incluindo acessibilidade (teclado no autocompletar, alternativa textual do desenho) e as metas de desempenho medidas manualmente.

`aws-ec2-lab` não se aplica: não há laboratório na AWS, e a implantação está fora do escopo da v1 (D-18). Não há desvios em relação às skills aplicáveis.

### Arquivos relevantes e dependentes

Existentes, atualizados ou a atualizar:

- `AGENTS.md`: atualizado em 14/12/2026 (ver a seção anterior).
- `tasks/prd-catalogo-app-init/prd.md`: atualizado em 14/12/2026 (RF31 a RF33, CA-21 a CA-23).
- `.agents/rules/`: alinhadas ao Maven em 14/12/2026 (D-19).
- `.gitignore`: acrescentar `target/`, `node_modules/`, `dist/` (hoje só `/dist/` na raiz), `coverage/`, `test-results/`, `playwright-report/` e `e2e/.env`.

Backend (novos):

- `backend/pom.xml` (agregador), `backend/mvnw`, `backend/mvnw.cmd`, `backend/.mvn/wrapper/maven-wrapper.properties` e `backend/.mvn/maven.config`
- `backend/compose.yaml`
- `backend/domain/pom.xml` e `backend/domain/src/test/resources/junit-platform.properties`
- `backend/domain/src/main/java/com/nuclea/catalog/{model/{product,component,system,integration,dictionary,graph,search},exception,gateway,usecase/{product,component,system,integration,dictionary,graph,search,validations}}/`
- `backend/app/pom.xml` e `backend/app/src/test/resources/junit-platform.properties`
- `backend/app/src/main/java/com/nuclea/catalog/Application.java`
- `backend/app/src/main/java/com/nuclea/catalog/config/{,mongo,properties}/`
- `backend/app/src/main/java/com/nuclea/catalog/entrypoint/{products,components,systems,integrations,dictionary,graph,search,handlers,model}/`
- `backend/app/src/main/java/com/nuclea/catalog/gateway/mongo/`
- `backend/app/src/main/resources/application.yml`
- `backend/app/src/docs/asciidoc/index.adoc`
- `backend/app/src/test/java/com/nuclea/catalog/{entrypoint,gateway/mongo,config,e2e}/`

Frontend (novos):

- `frontend/package.json`, `package-lock.json`, `vite.config.ts`, `tsconfig.json`, `eslint.config.js`, `index.html` e `.env.example` (`VITE_API_URL=http://localhost:8080`)
- `frontend/src/{App.tsx,main.tsx,index.css}`
- `frontend/src/{services,hooks,types,components,components/c4,c4,c4/exporters,views/*,test}/`

E2E da interface (novos):

- `e2e/package.json`, `package-lock.json`, `playwright.config.ts`, `global-setup.ts` e `.env.example`
- `e2e/fixtures/catalog.ts`
- `e2e/{registration,dictionary,c4-diagram,export,search}.spec.ts`
