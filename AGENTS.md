# Contexto do projeto

Catálogo de aplicações: uma aplicação web que registra os produtos da empresa, os componentes de cada produto (aplicações, bancos de dados, mensageria e elementos externos), as integrações entre eles e as tecnologias que cada componente usa. Além do CRUD, ela gera o desenho da arquitetura de um produto no modelo C4 e oferece uma busca com filtros por produto, componente, tecnologia e versão.

Os requisitos de produto estão em [`tasks/prd-catalogo-app-init/prd.md`](tasks/prd-catalogo-app-init/prd.md), e a especificação técnica (arquitetura, contratos da API e testes), em [`tasks/prd-catalogo-app-init/techspec.md`](tasks/prd-catalogo-app-init/techspec.md).

"Aplicação" designa qualquer unidade implantável, seja um microsserviço ou um monolito. Não use "microsserviço" como sinônimo de aplicação no código, na interface ou na documentação.

## Padrões de codificação

Os padrões de codificação são separados por aplicativo.

Frontend:

- [`.agents/rules/code-standards-frontend.md`](.agents/rules/code-standards-frontend.md): comentários, tamanho de arquivos e funções, cláusulas de guarda, parâmetros, constantes e dados sensíveis no código TypeScript.
- [`.agents/rules/javascript-typescript.md`](.agents/rules/javascript-typescript.md): uso de `const`, comparações estritas, tipagem, arrow functions, ternários e validação com linter.
- [`.agents/rules/react.md`](.agents/rules/react.md): componentes, hooks, acesso ao backend, acessibilidade e estilização com Tailwind CSS.
- [`.agents/rules/node.md`](.agents/rules/node.md): assincronismo, variáveis de ambiente, lock files e dependências entre módulos. Neste projeto, elas se aplicam ao ferramental Node.js do frontend e dos testes E2E da interface (npm, Vite, Playwright, lock files e variáveis de ambiente).

Backend:

- [`.agents/rules/code-standards.md`](.agents/rules/code-standards.md): comentários, tamanho de classes e métodos, formatação, cláusulas de guarda, SOLID, interfaces na injeção de dependências, generics, conversões `toDomain`/`fromDomain` e dados sensíveis no código Java.
- [`.agents/rules/java.md`](.agents/rules/java.md): versão da linguagem (Java 25), estilo, nulabilidade, modelagem e injeção de dependências no Spring.
- [`.agents/rules/clean-architecture.md`](.agents/rules/clean-architecture.md): direção das dependências entre `app` e `domain`, responsabilidades das camadas, portas de saída e conversões nas fronteiras.
- [`.agents/rules/maven.md`](.agents/rules/maven.md): Maven Wrapper, POMs, dependências, plugins e ciclo de vida do build. O backend usa Maven com JDK 25; [`.agents/rules/gradle.md`](.agents/rules/gradle.md) não se aplica a este projeto.
- [`.agents/rules/logs.md`](.agents/rules/logs.md): níveis, formato e proteção de dados sensíveis nos logs.
- [`.agents/rules/spring-rest-docs.md`](.agents/rules/spring-rest-docs.md): documentação da API gerada por testes com Spring REST Docs, sem anotações do Swagger/OpenAPI. No Maven, a geração usa o `asciidoctor-maven-plugin`.

## Regras de testes

As regras de testes são separadas por aplicativo.

Frontend:

- [`.agents/rules/tests-frontend.md`](.agents/rules/tests-frontend.md): cobertura mínima de 80%, princípio FIRST, pirâmide e ordem de criação dos testes.
- [`.agents/rules/unit-tests-frontend.md`](.agents/rules/unit-tests-frontend.md): testes unitários e de componentes com Vitest e Testing Library, ao lado do código em `frontend/src/`.
- [`.agents/rules/e2e-tests-frontend.md`](.agents/rules/e2e-tests-frontend.md): testes E2E da interface com Playwright, em `e2e/`.

Backend:

- [`.agents/rules/unit-tests.md`](.agents/rules/unit-tests.md): testes unitários com JUnit e Mockito, suítes do backend e cobertura de 100% de linhas e ramificações.
- [`.agents/rules/e2e-tests.md`](.agents/rules/e2e-tests.md): testes E2E da API com Spring Boot e MongoDB por Testcontainers.

No Maven, os testes de unidade rodam no Surefire, e os de integração (tag `integration`) e os E2E da API (tag `e2e`), no Failsafe. Os comandos estão em [Testes, validações e build](#testes-validações-e-build).

Este repositório contém dois aplicativos independentes, um frontend e um backend. Os comandos abaixo devem ser executados dentro da pasta do aplicativo correspondente; não existe build na raiz.

## Estrutura do projeto

Consulte [`.agents/rules/folder-structure.md`](.agents/rules/folder-structure.md) para a organização de pastas e arquivos do frontend, backend e testes. Na raiz de `backend/`, o build usa `pom.xml` (agregador), `mvnw`, `mvnw.cmd` e `.mvn/`; cada módulo (`app` e `domain`) tem o seu `pom.xml`.

## Frontend

- Papel: interface web com o cadastro de produtos, componentes, sistemas, integrações e dicionário; o desenho C4 de um produto; e a busca com filtros.
- Tecnologia: React, TypeScript, Vite, Tailwind CSS e ESLint. O desenho C4 usa React Flow com layout automático ELK (`elkjs`). As exportações (PNG, SVG, Mermaid C4 e flowchart, XML do draw.io, JSON, Structurizr DSL e C4-PlantUML) são geradas no navegador.
- Diretório: `frontend/`.
- Desenvolvimento: `http://localhost:5173` (porta padrão do Vite).
- API consumida: o backend em `http://localhost:8080`, configurado por `VITE_API_URL` (`frontend/.env`, com `.env.example` versionado).

### Rule obrigatória

Antes de realizar qualquer implementação, correção, refatoração ou revisão de código no frontend, leia [`.agents/rules/react.md`](.agents/rules/react.md) e siga suas regras. Isso se aplica a componentes, hooks, integração com backend, acessibilidade, estilização e testes do frontend.

## Backend

- Papel: API HTTP do catálogo, persistência no MongoDB, validação das regras de domínio, montagem do grafo de cada produto e busca com filtros.
- Tecnologia: Java 25 (JDK 25), Spring Boot 4.1.2, Spring Data MongoDB e Maven, executado pelo Maven Wrapper (`./mvnw`, Maven 3.10.3).
- Módulos Maven: `domain` (modelos, regras de domínio e casos de uso, sem Spring) e `app` (API HTTP, gateways MongoDB e composição), com dependência `app → domain`.
- Diretório: `backend/`.
- Desenvolvimento: `http://localhost:8080` (porta padrão do Spring Boot).
- Banco: MongoDB, configurado por `spring.mongodb.uri` a partir da variável de ambiente `SPRING_DATA_MONGODB_URI` (padrão `mongodb://localhost:27017/catalog`). O Spring Boot 4 renomeou a propriedade `spring.data.mongodb.uri`, mas a variável de ambiente continua a mesma.
- CORS: origens liberadas por `CATALOG_CORS_ALLOWED_ORIGINS` (padrão `http://localhost:5173`).
- Alterações: `PATCH` com JSON Merge Patch (RFC 7396), sem `PUT`. Só os atributos enviados mudam, `null` remove um campo opcional, e o gateway grava só os caminhos alterados (`$set` e `$unset`), nunca o documento inteiro. Uma lista que muda é enviada completa, com todos os elementos; o backend a compara com a gravada para validar os elementos a mais, a menos e alterados, e a grava inteira.
- Erros: recusas em `ProblemDetail` com a extensão `code`: `400` para forma inválida, `404` para recurso inexistente, `409` para conflito com o estado atual, `422` para regra de domínio violada e `503` para banco indisponível. Os códigos estão na TechSpec.
- Health check: `/actuator/health`, fora da API do catálogo e sem logs.
- Não há login nem perfis de usuário nesta versão.

## Modelo de dados

O MongoDB guarda cinco coleções. Todos os campos usam **snake_case**. Os índices são criados pela aplicação na inicialização, nunca à mão nem pelos testes.

Campos nulos ou vazios são **omitidos** em todo o projeto: nas respostas da API, nos corpos enviados pelo frontend e nos documentos do MongoDB. `false` e `0` são valores e aparecem; uma lista ausente é lida como vazia.

| Coleção | Conteúdo |
| --- | --- |
| `products` | Produto: `_id` (sigla), `label`, `segmentation`, `sub_segmentation`, `active`. |
| `components` | Aplicações, bancos, mensageria e elementos externos numa coleção só. |
| `systems` | O conjunto de componentes de um produto, um documento por produto. |
| `integrations` | Uma aresta por ligação entre componentes, sempre dentro de um produto. |
| `dictionary` | Valores controlados: linguagens, frameworks, tecnologias, segmentações, subsegmentações e protocolos. |

### Produtos

- O `_id` é a sigla do produto (`pcr`), no formato `^[a-z0-9-]+$`. Ela não pode ser alterada e é exposta como `name` no JSON.
- `label` é o nome de exibição e pode ser editado.
- `segmentation` e `sub_segmentation` guardam chaves do dicionário.
- Produtos não são excluídos: `active: false` desativa o produto, e `active: true` o reativa. Um produto desativado:
  - fica fora das listas e da busca, a menos que a consulta peça para incluir os desativados;
  - continua com o desenho C4 e o link direto, que exibem um aviso;
  - tem o sistema e as integrações somente leitura.

```js
{ _id: "pcr", label: "Pagamentos com Cartão", segmentation: "pagamentos",
  sub_segmentation: "cartoes", active: true }
```

### Componentes

- `type` traz a categoria e `info.kind`, o subtipo:

  | `type` | `info.kind` |
  | --- | --- |
  | `application` | — |
  | `database` | `relational`, `non-relational` |
  | `messaging` | `queue`, `topic` |
  | `external` | `person`, `system` |

- O `_id` é o nome real do componente (`firp-core`, `atl.client.batch.01`), no formato `^[a-z0-9][a-z0-9._-]*$`. No backend, ele é exposto como `name` no JSON: anote o campo `name` com `@Id` no Spring Data. Se um nome mudar, cria-se um componente novo e refazem-se as associações.
- `info.language` é um objeto `{ name, version }`.
- Cada item de `info.stack` tem `name` e **uma** destas formas:
  - `version`: a versão é fixa e igual em todos os produtos (ex.: `jboss` 8);
  - `available_versions`: a versão varia por produto e é escolhida em `systems` (ex.: `atlante`).
- Bancos e mensageria usam `info.technology`, `info.kind` e `info.version`.
- Versões são texto e são comparadas por igualdade: `"8"` e `"8.0"` são versões diferentes.

```js
{ _id: "connector-cd-plugin", type: "application", description: "...",
  info: { language: { name: "java", version: "8" },
          stack: [ { name: "jboss", version: "8" },
                   { name: "atlante", available_versions: ["1", "2", "3"] } ] } }

{ _id: "db-firp-core", type: "database", description: "...",
  info: { technology: "postgres", kind: "relational", version: "16" } }
```

Índices de `components`:

```js
db.components.createIndex({ type: 1 })
db.components.createIndex({ "info.language.name": 1 })
db.components.createIndex({ "info.stack.name": 1 })
db.components.createIndex({ "info.technology": 1 })
```

### Sistemas

Cada item de `components` guarda `component`, a `version` da aplicação naquele produto e, em `stack`, só as tecnologias que variam por produto, com a versão escolhida. Um componente pode estar em vários produtos.

```js
{ product: "pcr",
  components: [
    { component: "connector-cd-plugin", version: "3",
      stack: [ { name: "atlante", version: "2" } ] },
    { component: "atl.client.batch.01" } ] }
```

- Quando um componente em uso ganha um item com `available_versions`, a escolha fica pendente no sistema de cada produto que o usa. A consulta do sistema informa a pendência, e o próximo salvamento do sistema exige a escolha.
- Escolhas de itens que deixaram de ter `available_versions` (item removido ou convertido em versão fixa) são ignoradas na leitura e descartadas no próximo salvamento do sistema.

Índices de `systems`:

```js
db.systems.createIndex({ product: 1 }, { unique: true })
db.systems.createIndex({ "components.stack.name": 1, "components.stack.version": 1 })
db.systems.createIndex({ "components.component": 1 })
```

### Integrações

- Campos: `product`, `origin_id`, `destination_id`, `mode` (`sync` ou `async`), `protocol`, `permission` e `description`.
- `protocol` é obrigatório e vem do dicionário; `description` é opcional e serve de rótulo da seta no desenho.
- A direção segue o fluxo dos dados: produtor → fila e fila → consumidor. Não existe campo `role`.
- Em integrações com banco, `permission` é obrigatória e vale `read` ou `write` (`write` inclui `read`). Nos demais casos, `permission` fica ausente.
- Origem e destino são componentes diferentes.
- Um produto não chama outro: origem e destino pertencem ao sistema do mesmo `product`. Elementos externos também precisam estar no sistema do produto.

Índices de `integrations`:

```js
db.integrations.createIndex({ product: 1, origin_id: 1, destination_id: 1 }, { unique: true })
db.integrations.createIndex({ origin_id: 1 })
db.integrations.createIndex({ destination_id: 1 })
```

### Dicionário

```js
{ _id: "framework:spring-boot", category: "framework", key: "spring-boot",
  label: "Spring Boot", synonyms: ["spring boot"], active: true,
  match_keys: ["springboot"] }
```

- `key` usa só letras minúsculas, números e hífen (`^[a-z0-9-]+$`). O rótulo para exibição fica em `label`.
- Tecnologia e versão ficam sempre em campos separados; o nome nunca carrega a versão.
- `match_keys` é derivado pelo backend (veja [Normalização do dicionário](#normalização-do-dicionário)) e nunca é exposto na API.
- Categorias e campos que as usam:

  | Categoria | Campos |
  | --- | --- |
  | `segmentation` | `products.segmentation` |
  | `sub-segmentation` | `products.sub_segmentation` (independente da segmentação) |
  | `language` | `info.language.name` |
  | `framework` e `technology` | `info.stack[].name`; a mesma chave não existe nas duas categorias |
  | `technology` | `info.technology` de bancos e mensageria |
  | `protocol` | `integrations.protocol` |

Índice de `dictionary`, que impede dois termos da mesma categoria com a mesma forma de comparação:

```js
db.dictionary.createIndex({ category: 1, match_keys: 1 }, { unique: true })
```

## Regras de domínio

O MongoDB não tem chave estrangeira. O backend garante estas regras ao salvar:

1. Cada `component` em `systems` existe em `components`.
2. Cada versão escolhida em `systems.components[].stack` está nas `available_versions` daquele item no componente.
3. Todo item de `stack` com `available_versions` tem uma versão escolhida em cada produto que usa o componente, verificada ao salvar o sistema do produto.
4. `origin_id` e `destination_id` de uma integração fazem parte do sistema do seu `product`.
5. Não há integração repetida para o mesmo `product`, `origin_id` e `destination_id`.
6. Valores controlados existem em `dictionary`.
7. Um componente usado em sistemas ou integrações não é excluído; a recusa informa os produtos e as integrações que o usam.
8. A edição de um componente não remove uma versão disponível que algum produto escolheu; a recusa lista esses produtos.
9. Um componente que é origem ou destino de integrações de um produto não sai do sistema desse produto enquanto essas integrações existirem.
10. O sistema e as integrações de um produto desativado não são criados, alterados nem excluídos.

As regras de unicidade (sigla do produto, nome do componente, um sistema por produto, integração não repetida e termo do dicionário) são verificadas no caso de uso e reforçadas por índice único, que as garante sob concorrência.

### Normalização do dicionário

- A normalização é **automática**: uma variação de um termo existente é gravada como esse termo. `postgresDB`, `postgres DB` e `POSTGRES` viram `postgres`; a variação nunca vira termo novo.
- A comparação ignora maiúsculas, espaços, hífens, pontos e uma lista de sufixos comuns (`db` e `database`), e compara também com `synonyms`. Cada variação reconhecida entra nos `synonyms` do termo.
- `match_keys` guarda as formas de comparação da chave, do rótulo e de cada sinônimo:
  - a forma compacta, sem maiúsculas, espaços, hífens e pontos;
  - a mesma forma sem o sufixo da lista, desde que sobre algum caractere.

  Números que fazem parte do nome são preservados (`DB2` → `db2`, `log4j`).
- Não use similaridade de texto para normalizar automaticamente: ela uniria termos diferentes (ex.: `postgis` e `postgres`).
- Sem correspondência, a gravação do valor é recusada, e o termo novo pode ser criado explicitamente por qualquer usuário.

### Consultas

- A busca com filtros combina `systems` (versões escolhidas por produto) e `components` (versões fixas). O resultado indica de onde veio cada versão.
- Produtos desativados ficam fora da busca, a menos que a consulta peça para incluí-los.
- Para filtrar nome e versão no mesmo item de uma lista, use `$elemMatch`:

  ```js
  db.systems.find({ components: { $elemMatch: {
    stack: { $elemMatch: { name: "atlante", version: "1" } } } } })
  ```

### Desenho C4

- O backend devolve o grafo de um produto em JSON (nós e arestas), sem lógica de desenho. O frontend desenha e gera as exportações.
- Mapeamento: produto → *Software System*; `application` → *Container*; `database` → *ContainerDb*; `messaging` → *ContainerQueue*; `external`/`person` → *Person*; `external`/`system` → *System_Ext*; integração → *Rel* (rótulo com `description`, `mode` e `protocol`).
- O desenho mostra um produto por vez.

## Pré-requisitos

É necessário ter Node.js e npm (frontend e E2E da interface), JDK 25 (backend; ele compila o código e executa o Maven) e Docker (MongoDB de desenvolvimento e Testcontainers). O Maven não precisa estar instalado: o Wrapper (`./mvnw`) baixa a versão do projeto.

Para desenvolvimento local, o MongoDB roda pelo `compose.yaml` do backend, com versão fixada e volume persistente:

```bash
cd backend
docker compose up -d
```

## Instalação

```bash
cd frontend
npm install

cd ../backend
./mvnw verify
```

## Execução em desenvolvimento

Execute frontend e backend em terminais separados:

```bash
# terminal 1
cd backend
./mvnw -pl app -am spring-boot:run

# terminal 2
cd frontend
npm run dev
```

O backend ficará em `http://localhost:8080` e o frontend em `http://localhost:5173`.

Para usar outra porta no backend, defina `SERVER_PORT`, por exemplo:

```bash
cd backend
SERVER_PORT=8081 ./mvnw -pl app -am spring-boot:run
```

Nesse caso, também é necessário atualizar `VITE_API_URL` no frontend e incluir a origem do frontend em `CATALOG_CORS_ALLOWED_ORIGINS`, se ela mudar.

## Testes, validações e build

### Frontend

```bash
cd frontend
npm run lint       # executa o ESLint
npm run typecheck  # verifica os tipos com TypeScript
npm run test       # executa os testes com cobertura
npm run build      # typecheck + build de produção em dist/
```

### Backend

```bash
cd backend
./mvnw test                                                                    # testes de unidade (Surefire)
./mvnw -pl app -am verify -Dit.groups=integration -Djacoco.haltOnFailure=false # gateway MongoDB e documentação da API (Failsafe, Testcontainers)
./mvnw -pl app -am verify -Dit.groups=e2e -Djacoco.haltOnFailure=false         # testes E2E da API (Failsafe, Testcontainers)
./mvnw verify                                                                  # compila, executa todas as suítes, verifica a cobertura e gera a documentação
```

As execuções parciais servem para diagnóstico; só o `./mvnw verify` completo comprova a meta de cobertura. Os testes de integração e E2E exigem Docker.

### Testes E2E da interface

Exigem o MongoDB do `compose.yaml` em execução, conforme [`.agents/rules/e2e-tests-frontend.md`](.agents/rules/e2e-tests-frontend.md). O Playwright sobe o backend na porta `18080` e o frontend na porta `15173`, e usa o banco exclusivo `catalog-e2e`, apagado antes de cada execução. As portas e a URI ficam em `e2e/.env`, com `e2e/.env.example` versionado.

```bash
cd e2e
npm install
npx playwright install chromium
npm test           # sobe backend e frontend e executa o Playwright
```

## Observações para alterações

- Preserve a separação entre `frontend/` e `backend/`; as dependências são instaladas e os scripts são executados por diretório.
- Mantenha os campos em snake_case, sem campos nulos ou vazios, e as chaves do dicionário no formato `^[a-z0-9-]+$`.
- Toda regra de domínio nova entra no backend, com teste.
- Antes de concluir alterações no frontend, execute `npm run lint`, `npm run typecheck`, `npm run test` e `npm run build` dentro de `frontend/`.
- Antes de concluir alterações no backend, execute `./mvnw verify` dentro de `backend/`.

<critical>SEMPRE SIGA AS REGRAS DE TESTE DO APLICATIVO ALTERADO e implemente os testes para o código produzido: no frontend, .agents/rules/tests-frontend.md, .agents/rules/unit-tests-frontend.md e .agents/rules/e2e-tests-frontend.md; no backend, .agents/rules/unit-tests.md e .agents/rules/e2e-tests.md</critical>
