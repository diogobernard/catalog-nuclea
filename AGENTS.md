# Contexto do projeto

Catálogo de aplicações: uma aplicação web que registra os produtos da empresa, os componentes de cada produto (aplicações, bancos de dados, mensageria e elementos externos), as integrações entre eles e as tecnologias que cada componente usa. Além do CRUD, ela gera o desenho da arquitetura de um produto no modelo C4 e oferece uma busca com filtros por produto, componente, tecnologia e versão.

Os requisitos de produto estão em [`tasks/prd-catalogo-app-init/prd.md`](tasks/prd-catalogo-app-init/prd.md).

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
- [`.agents/rules/gradle.md`](.agents/rules/gradle.md): Wrapper, toolchain e scripts Gradle Kotlin DSL. O backend usa Gradle; [`.agents/rules/maven.md`](.agents/rules/maven.md) vale somente para módulos construídos com Maven.
- [`.agents/rules/logs.md`](.agents/rules/logs.md): níveis, formato e proteção de dados sensíveis nos logs.
- [`.agents/rules/spring-rest-docs.md`](.agents/rules/spring-rest-docs.md): documentação da API gerada por testes com Spring REST Docs, sem anotações do Swagger/OpenAPI.

## Regras de testes

As regras de testes são separadas por aplicativo.

Frontend:

- [`.agents/rules/tests-frontend.md`](.agents/rules/tests-frontend.md): cobertura mínima de 80%, princípio FIRST, pirâmide e ordem de criação dos testes.
- [`.agents/rules/unit-tests-frontend.md`](.agents/rules/unit-tests-frontend.md): testes unitários e de componentes com Vitest e Testing Library, ao lado do código em `frontend/src/`.
- [`.agents/rules/e2e-tests-frontend.md`](.agents/rules/e2e-tests-frontend.md): testes E2E da interface com Playwright, em `e2e/`.

Backend:

- [`.agents/rules/unit-tests.md`](.agents/rules/unit-tests.md): testes unitários com JUnit e Mockito, suítes do backend e cobertura de 100% de linhas e ramificações.
- [`.agents/rules/e2e-tests.md`](.agents/rules/e2e-tests.md): testes E2E da API com Spring Boot e MongoDB por Testcontainers.

Este repositório contém dois aplicativos independentes, um frontend e um backend. Os comandos abaixo devem ser executados dentro da pasta do aplicativo correspondente; não existe build na raiz.

## Estrutura do projeto

Consulte [`.agents/rules/folder-structure.md`](.agents/rules/folder-structure.md) para a organização de pastas e arquivos do frontend, backend e testes.

## Frontend

- Papel: interface web com o CRUD de produtos, componentes, sistemas, integrações e dicionário; o desenho C4 de um produto; e a busca com filtros.
- Tecnologia: React, TypeScript, Vite, Tailwind CSS e ESLint. O desenho C4 usa React Flow com layout automático (ELK ou dagre).
- Diretório: `frontend/`.
- Desenvolvimento: `http://localhost:5173` (porta padrão do Vite).
- API consumida: o backend em `http://localhost:8080`.

### Rule obrigatória

Antes de realizar qualquer implementação, correção, refatoração ou revisão de código no frontend, leia [`.agents/rules/react.md`](.agents/rules/react.md) e siga suas regras. Isso se aplica a componentes, hooks, integração com backend, acessibilidade, estilização e testes do frontend.

## Backend

- Papel: API HTTP do catálogo, persistência no MongoDB, validação das regras de domínio, montagem do grafo de cada produto e busca com filtros.
- Tecnologia: Java, Spring Boot e Spring Data MongoDB.
- Diretório: `backend/`.
- Desenvolvimento: `http://localhost:8080` (porta padrão do Spring Boot).
- Banco: MongoDB, configurado por `spring.data.mongodb.uri` (variável de ambiente `SPRING_DATA_MONGODB_URI`).
- Não há login nem perfis de usuário nesta versão.

## Modelo de dados

O MongoDB guarda cinco coleções. Todos os campos usam **snake_case**.

| Coleção | Conteúdo |
| --- | --- |
| `products` | Produto: `_id`, `name`, `segmentation`, `sub_segmentation`. |
| `components` | Aplicações, bancos, mensageria e elementos externos numa coleção só. |
| `systems` | O conjunto de componentes de um produto, um documento por produto. |
| `integrations` | Uma aresta por ligação entre componentes, sempre dentro de um produto. |
| `dictionary` | Valores controlados: linguagens, frameworks, tecnologias, segmentações e protocolos. |

### Componentes

- `type` traz a categoria e `info.kind`, o subtipo:

  | `type` | `info.kind` |
  | --- | --- |
  | `application` | — |
  | `database` | `relational`, `non-relational` |
  | `messaging` | `queue`, `topic` |
  | `external` | `person`, `system` |

- O `_id` é o nome real do componente (`firp-core`, `atl.client.batch.01`). No backend, ele é exposto como `name` no JSON: anote o campo `name` com `@Id` no Spring Data. Se um nome mudar, cria-se um componente novo e refazem-se as associações.
- `info.language` é um objeto `{ name, version }`.
- Cada item de `info.stack` tem `name` e **uma** destas formas:
  - `version`: a versão é fixa e igual em todos os produtos (ex.: `jboss` 8);
  - `available_versions`: a versão varia por produto e é escolhida em `systems` (ex.: `atlante`).
- Bancos e mensageria usam `info.technology`, `info.kind` e `info.version`.

```js
{ _id: "connector-cd-plugin", type: "application", description: "...",
  info: { language: { name: "java", version: "8" },
          stack: [ { name: "jboss", version: "8" },
                   { name: "atlante", available_versions: ["1", "2", "3"] } ] } }

{ _id: "db-firp-core", type: "database", description: "...",
  info: { technology: "postgres", kind: "relational", version: "16" } }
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

Índices de `systems`:

```js
db.systems.createIndex({ product: 1 }, { unique: true })
db.systems.createIndex({ "components.stack.name": 1, "components.stack.version": 1 })
```

### Integrações

- Campos: `product`, `origin_id`, `destination_id`, `mode` (`sync` ou `async`), `protocol`, `permission` e `description`.
- A direção segue o fluxo dos dados: produtor → fila e fila → consumidor. Não existe campo `role`.
- Em integrações com banco, `permission` é `read` ou `write` (`write` inclui `read`).
- Um produto não chama outro: origem e destino pertencem ao sistema do mesmo `product`. Elementos externos também precisam estar no sistema do produto.

### Dicionário

```js
{ _id: "framework:spring-boot", category: "framework", key: "spring-boot",
  label: "Spring Boot", synonyms: ["spring boot"], active: true }
```

- `key` usa só letras minúsculas, números e hífen (`^[a-z0-9-]+$`). O rótulo para exibição fica em `label`.
- Tecnologia e versão ficam sempre em campos separados; o nome nunca carrega a versão.

## Regras de domínio

O MongoDB não tem chave estrangeira. O backend garante estas regras ao salvar:

1. Cada `component` em `systems` existe em `components`.
2. Cada versão escolhida em `systems.components[].stack` está nas `available_versions` daquele item no componente.
3. Todo item de `stack` com `available_versions` tem uma versão escolhida em cada produto que usa o componente.
4. `origin_id` e `destination_id` de uma integração fazem parte do sistema do seu `product`.
5. Não há integração repetida para o mesmo `product`, `origin_id` e `destination_id`.
6. Valores controlados existem em `dictionary`.

### Normalização do dicionário

- A normalização é **automática**: uma variação de um termo existente é gravada como esse termo. `postgresDB`, `postgres DB` e `POSTGRES` viram `postgres`; a variação nunca vira termo novo.
- A comparação ignora maiúsculas, espaços, hífens, pontos e uma lista de sufixos comuns (como `db`), e compara também com `synonyms`. Cada variação reconhecida entra nos `synonyms` do termo.
- Não use similaridade de texto para normalizar automaticamente: ela uniria termos diferentes (ex.: `postgis` e `postgres`).
- Sem correspondência, o termo novo pode ser criado por qualquer usuário.

### Consultas

- A busca com filtros combina `systems` (versões escolhidas por produto) e `components` (versões fixas). O resultado indica de onde veio cada versão.
- Para filtrar nome e versão no mesmo item de uma lista, use `$elemMatch`:

  ```js
  db.systems.find({ components: { $elemMatch: {
    stack: { $elemMatch: { name: "atlante", version: "1" } } } } })
  ```

### Desenho C4

- O backend devolve o grafo de um produto em JSON (nós e arestas), sem lógica de desenho. O frontend desenha.
- Mapeamento: produto → *Software System*; `application` → *Container*; `database` → *ContainerDb*; `messaging` → *ContainerQueue*; `external`/`person` → *Person*; `external`/`system` → *System_Ext*; integração → *Rel* (rótulo com `description`, `mode` e `protocol`).
- O desenho mostra um produto por vez.

## Pré-requisitos

É necessário ter Node.js e npm (frontend), JDK (backend) e um MongoDB acessível. Para desenvolvimento local, o MongoDB pode rodar em Docker:

```bash
docker run -d --name catalogo-mongo -p 27017:27017 mongo
```

## Instalação

```bash
cd frontend
npm install

cd ../backend
./gradlew build
```

## Execução em desenvolvimento

Execute frontend e backend em terminais separados:

```bash
# terminal 1
cd backend
./gradlew bootRun

# terminal 2
cd frontend
npm run dev
```

O backend ficará em `http://localhost:8080` e o frontend em `http://localhost:5173`.

Para usar outra porta no backend, defina `SERVER_PORT`, por exemplo:

```bash
cd backend
SERVER_PORT=8081 ./gradlew bootRun
```

Nesse caso, também é necessário atualizar a URL da API usada pelo frontend.

## Testes, validações e build

### Frontend

```bash
cd frontend
npm run lint       # executa o ESLint
npm run typecheck  # verifica os tipos com TypeScript
npm run test       # executa os testes
npm run build      # typecheck + build de produção em dist/
```

### Backend

```bash
cd backend
./gradlew test                  # executa os testes
./gradlew :app:integrationTest  # testa o gateway MongoDB com Testcontainers
./gradlew :app:e2eTest          # executa os testes E2E da API
./gradlew build                 # compila, testa e empacota
```

### Testes E2E da interface

Exigem Docker ou um MongoDB exclusivo para os E2E, conforme [`.agents/rules/e2e-tests-frontend.md`](.agents/rules/e2e-tests-frontend.md).

```bash
cd e2e
npm install
npx playwright install chromium
npm test           # sobe backend e frontend e executa o Playwright
```

## Observações para alterações

- Preserve a separação entre `frontend/` e `backend/`; as dependências são instaladas e os scripts são executados por diretório.
- Mantenha os campos em snake_case e as chaves do dicionário no formato `^[a-z0-9-]+$`.
- Toda regra de domínio nova entra no backend, com teste.
- Antes de concluir alterações no frontend, execute `npm run lint`, `npm run typecheck`, `npm run test` e `npm run build` dentro de `frontend/`.
- Antes de concluir alterações no backend, execute `./gradlew build` dentro de `backend/`.

<critical>SEMPRE SIGA AS REGRAS DE TESTE DO APLICATIVO ALTERADO e implemente os testes para o código produzido: no frontend, .agents/rules/tests-frontend.md, .agents/rules/unit-tests-frontend.md e .agents/rules/e2e-tests-frontend.md; no backend, .agents/rules/unit-tests.md e .agents/rules/e2e-tests.md</critical>
