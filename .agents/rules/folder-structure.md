# Estrutura de pastas

Este documento define a organização de pastas do frontend, do backend e dos testes do Catálogo de aplicações. O repositório tem dois aplicativos independentes, `frontend/` e `backend/`, e a pasta `e2e/` para os testes de ponta a ponta da interface. Não existe build na raiz: cada pasta mantém seus próprios arquivos de configuração, dependências e scripts, conforme o [`AGENTS.md`](../../AGENTS.md) e o [PRD](../../tasks/prd-catalogo-app-init/prd.md).

## Visão geral

```text
catalog-nuclea/
├── .agents/
│   ├── rules/
│   └── skills/
├── frontend/
├── backend/
│   ├── .mvn/
│   ├── app/
│   ├── domain/
│   ├── compose.yaml
│   ├── mvnw
│   ├── mvnw.cmd
│   └── pom.xml
├── e2e/
├── tasks/
│   └── prd-<slug>/
├── AGENTS.md
└── CLAUDE.md -> AGENTS.md
```

- `frontend/`: interface web em React, TypeScript, Vite e Tailwind CSS.
- `backend/`: API HTTP em Java e Spring Boot, com persistência no MongoDB, dividida nos módulos Maven `app` e `domain` e construída pelo Maven Wrapper.
- `e2e/`: testes E2E da interface com Playwright, fora de `frontend/` e `backend/`.
- `tasks/prd-<slug>/`: `prd.md`, `techspec.md`, tarefas e `evidences/` de cada funcionalidade, criados pelas skills de PRD, TechSpec e tarefas.

Crie cada diretório somente quando houver conteúdo para ele.

## Frontend

```text
frontend/
├── public/
├── src/
│   ├── assets/
│   ├── c4/
│   ├── components/
│   │   └── c4/
│   ├── hooks/
│   ├── services/
│   ├── test/
│   ├── types/
│   ├── views/
│   ├── App.tsx
│   ├── main.tsx
│   └── index.css
├── .env.example
├── eslint.config.js
├── index.html
├── package.json
├── tsconfig.json
└── vite.config.ts
```

- `components/`: componentes React reutilizáveis, como tabelas, formulários, mensagens de erro e o campo de autocompletar do dicionário. Componentes usados por uma única tela podem ficar em uma subpasta própria.
- `components/c4/`: nós e arestas do React Flow para cada forma C4 (*Container*, *ContainerDb*, *ContainerQueue*, *Person*, *System_Ext* e *Rel*).
- `c4/`: lógica do desenho sem JSX: mapeamento do grafo do produto para as formas C4, layout automático (ELK ou dagre) e conversores de exportação (Mermaid, XML do draw.io, JSON, Structurizr DSL e C4-PlantUML).
- `views/`: telas da aplicação, uma subpasta por funcionalidade: produtos, componentes do catálogo, sistema do produto, integrações, dicionário, desenho C4 e busca. As views compõem componentes e coordenam o estado da tela.
- `services/`: acesso ao backend, com o cliente HTTP, um módulo por recurso da API (produtos, componentes, sistemas, integrações, dicionário, grafo e busca) e a transformação das respostas. A URL da API vem da variável de ambiente `VITE_API_URL`, documentada em `.env.example`.
- `hooks/`: hooks reutilizáveis que encapsulam carregamento, sucesso e erro das chamadas aos `services/`, como as sugestões do autocompletar, e lógica de estado compartilhada entre componentes e views.
- `types/`: tipos do frontend, um por arquivo, com nome igual ao conceito representado (`Product.ts`, `CatalogComponent.ts`, `ProductSystem.ts`, `Integration.ts`, `DictionaryTerm.ts`).
- `assets/`: imagens, ícones e fontes importados pelo código.
- `public/`: arquivos estáticos servidos sem processamento pelo bundler.
- `App.tsx`: registra as rotas, incluindo o link direto para o desenho de cada produto. `main.tsx` monta a aplicação, e `index.css` importa o Tailwind e define o tema.
- `*.test.ts` e `*.test.tsx`: testes unitários e de componentes ficam ao lado do código testado, dentro de `src/`, conforme [unit-tests-frontend.md](unit-tests-frontend.md).
- `test/`: somente suporte aos testes, como o setup do Vitest e fixtures compartilhadas; nenhum teste fica nela.

### Fluxo esperado

```text
view → components/hooks → services → backend
view do desenho → c4 → components/c4
```

Componentes e views não acessam o backend diretamente nem duplicam essa lógica; o acesso fica em `services/` e chega às telas por hooks. O frontend não reimplementa regras de domínio do backend: ele exibe os erros que a API devolve.

## Backend

```text
backend/
├── .mvn/
│   ├── wrapper/
│   │   └── maven-wrapper.properties
│   └── maven.config
├── app/
│   ├── pom.xml
│   └── src/
│       ├── docs/asciidoc/
│       ├── main/
│       │   ├── java/<pacote-base>/
│       │   └── resources/
│       └── test/
│           ├── java/<pacote-base>/
│           └── resources/
├── domain/
│   ├── pom.xml
│   └── src/
│       ├── main/java/<pacote-base>/
│       └── test/
│           ├── java/<pacote-base>/
│           └── resources/
├── compose.yaml
├── mvnw
├── mvnw.cmd
└── pom.xml
```

- `pom.xml`: POM agregador (`<packaging>pom</packaging>`), parent dos dois módulos. Herda do `spring-boot-starter-parent` e centraliza propriedades, `<dependencyManagement>` e `<pluginManagement>`, conforme [maven.md](maven.md).
- `app/pom.xml` e `domain/pom.xml`: POM de cada módulo, com o `artifactId` igual ao nome do diretório.
- `mvnw`, `mvnw.cmd` e `.mvn/wrapper/maven-wrapper.properties`: Maven Wrapper do tipo `only-script`, que não usa JAR. `.mvn/maven.config` guarda as opções de linha de comando compartilhadas.
- `compose.yaml`: MongoDB de desenvolvimento, com versão fixada, conforme o [`AGENTS.md`](../../AGENTS.md).
- `target/`: saída do build em cada módulo (classes, relatórios, snippets e documentação gerados); não é pasta de código-fonte nem vai para o controle de versão.

`<pacote-base>` é `com/nuclea/catalog`. Os dois módulos usam o mesmo pacote-base, com tipos distintos para evitar nomes totalmente qualificados duplicados.

### Módulo `domain`

```text
domain/src/main/java/<pacote-base>/
├── exception/
├── gateway/
├── model/
│   ├── component/
│   ├── dictionary/
│   ├── graph/
│   ├── integration/
│   ├── product/
│   ├── search/
│   └── system/
└── usecase/
    ├── component/
    ├── dictionary/
    ├── graph/
    ├── integration/
    ├── product/
    ├── search/
    ├── system/
    └── validations/
```

- `model/product/`: `Product`, com nome, segmentação e subsegmentação.
- `model/component/`: `CatalogComponent`, seus tipos (`application`, `database`, `messaging`, `external`) e subtipos, a linguagem e os itens de stack com versão fixa ou versões disponíveis.
- `model/system/`: `ProductSystem`, a composição de um produto: componentes, versão de cada um no produto e versões escolhidas da stack.
- `model/integration/`: `Integration`, com origem, destino, modo, protocolo, permissão e descrição.
- `model/dictionary/`: termo, categoria, chave, sinônimos e a política de normalização.
- `model/graph/`: grafo de um produto, com nós (componentes) e arestas (integrações), sem lógica de desenho.
- `model/search/`: filtros por produto, componente, tecnologia e versão e o resultado com a origem de cada versão (fixa no componente ou escolhida no produto).
- `usecase/<funcionalidade>/`: casos de uso de cada funcionalidade, com porta de entrada e implementação.
- `usecase/validations/`: validações compartilhadas, como o formato `^[a-z0-9-]+$` das chaves do dicionário.
- `gateway/`: portas de saída definidas pelo que cada caso de uso precisa, como `SaveProductGateway`, `FindComponentUsagesGateway` e `SearchCatalogGateway`.
- `exception/`: falhas de negócio, como nome de componente em uso, componente em uso impedindo a exclusão, versão fora das disponíveis, integração fora do produto e integração repetida.

As [regras de domínio](../../AGENTS.md#regras-de-domínio) e a normalização do dicionário ficam no `domain`: elas valem para qualquer entrada e são testadas sem MongoDB.

O tipo do componente se chama `CatalogComponent` e o do sistema, `ProductSystem`. Os nomes `Component` e `System` colidiriam com `org.springframework.stereotype.Component` e `java.lang.System`, o que obrigaria a usar nomes totalmente qualificados, proibidos em [java.md](java.md). Os nomes de pacote (`component`, `system`) seguem as coleções.

O módulo `domain` não depende de `app`, Spring, do driver do MongoDB nem de Jackson. Seus casos de uso recebem contratos de gateway.

### Camadas dentro do módulo `domain`

O módulo `domain` é o **núcleo** da aplicação e reúne duas camadas conceituais, separadas por pacote, conforme DDD (Domain ≠ Application) e Clean Architecture (Entities ≠ Use Cases):

| Camada | Pacotes | Conteúdo |
| --- | --- | --- |
| Domínio | `model/`, `exception/`, `gateway/`, `usecase/validations/` | Modelos, invariantes, políticas e validações de negócio e portas de saída. |
| Aplicação | `usecase/<funcionalidade>/` | Casos de uso: porta de entrada e implementação, coordenando regras e gateways. |

- A porta de entrada **e** a implementação de cada caso de uso ficam no `domain`. Somente as portas de saída (`gateway/`) são implementadas no `app`.
- Um caso de uso não chama outro caso de uso. Lógica compartilhada vira política ou validação do domínio.
- Garantias que mudam a semântica do contrato, como "não há integração repetida para o mesmo `product`, `origin_id` e `destination_id`", são regra da aplicação e ficam no `domain`; o mecanismo que as reforça, como um índice único, fica no adaptador.
- Proteções técnicas que não mudam a semântica, como timeouts, ficam no `app`. Critério: se a responsabilidade mudaria ao trocar o banco, ela é técnica e fica no `app`.
- O módulo `domain` não usa nomes ou formatos de headers, rotas e status HTTP.

### Módulo `app`

```text
app/src/main/java/<pacote-base>/
├── Application.java
├── config/
│   ├── mongo/
│   └── properties/
├── entrypoint/
│   ├── components/
│   ├── dictionary/
│   ├── graph/
│   ├── handlers/
│   ├── integrations/
│   ├── model/
│   ├── products/
│   ├── search/
│   └── systems/
└── gateway/
    └── mongo/
```

- `Application.java`: ponto de inicialização Spring Boot. *SEMPRE* use esse nome.
- `config/`: composição dos casos de uso e beans; `properties/` contém propriedades tipadas; `config/mongo/` contém a configuração do MongoDB e a criação dos índices, como o índice único de `systems.product`.
- `entrypoint/<recurso>/`: controllers de cada recurso da API. Cuidam do protocolo HTTP e delegam aos casos de uso.
- `entrypoint/handlers/`: tradução das exceções para `ProblemDetail`, com mensagens que dizem o que impediu a ação e como resolver.
- `entrypoint/model/`: DTOs de requisição e resposta, com `toDomain` e `fromDomain`, organizados em subpastas por recurso quando crescerem.
- `gateway/mongo/`: implementação das portas de saída com Spring Data MongoDB, com os documentos persistidos de cada coleção, campos em snake_case e as conversões de e para o domínio. Erros do driver, como chave duplicada, são traduzidos para as exceções do domínio.

### Dependências e fluxo

```text
Dependências Maven: app → domain

Fluxo de execução:
entrypoint → usecase → contrato de gateway (domain)
                          ↓ implementação injetada
                    gateway/mongo (app) → driver → MongoDB
```

As entradas cuidam do protocolo e delegam regras aos casos de uso. As implementações de gateway adaptam os contratos do domínio ao MongoDB. O domínio não importa controllers, documentos persistidos nem clientes de banco.

O build usa Maven, executado pelo Maven Wrapper (`./mvnw`). O reator resolve a dependência entre os módulos; não usar `mvn install` para que o `app` enxergue o `domain`.

Exemplo de módulos em `backend/pom.xml`:

```xml
<artifactId>catalog-nuclea</artifactId>
<packaging>pom</packaging>

<modules>
    <module>domain</module>
    <module>app</module>
</modules>
```

Exemplo de dependência em `backend/app/pom.xml`:

```xml
<dependency>
    <groupId>com.nuclea</groupId>
    <artifactId>domain</artifactId>
    <version>${project.version}</version>
</dependency>
```

`app` gera o executável Spring Boot, com o `spring-boot-maven-plugin`; `domain` gera uma biblioteca, sem esse plugin. A configuração efetiva dos plugins e das fases do ciclo de vida deve seguir as regras de [maven.md](maven.md) e as versões deste projeto.

### Recursos e testes

- As configurações de execução ficam em `app/src/main/resources/`, incluindo `application.yml` e perfis, quando necessários.
- Os testes ficam em `app/src/test/java/<pacote-base>/` e `domain/src/test/java/<pacote-base>/`, espelhando os pacotes do código testado, conforme [unit-tests.md](unit-tests.md).
- Os testes de casos de uso, modelos, regras de domínio e normalização do dicionário ficam em `domain`; os testes de entradas e do adaptador MongoDB ficam em `app`.
- Os testes E2E da API ficam em `app/src/test/java/<pacote-base>/e2e/`, conforme [e2e-tests.md](e2e-tests.md).
- Os testes de documentação da API (`<Controller>DocumentationTest`) ficam em `app/src/test/java/<pacote-base>/entrypoint/<recurso>/`, e os fontes Asciidoctor, em `app/src/docs/asciidoc/`, conforme [spring-rest-docs.md](spring-rest-docs.md).
- Fixtures e configurações de teste ficam em `src/test/resources/` do respectivo módulo; crie somente as subpastas que fizerem sentido.

## Testes E2E da interface

```text
e2e/
├── fixtures/
├── package.json
├── playwright.config.ts
└── *.spec.ts
```

Os testes E2E da interface usam Playwright e validam os fluxos críticos pela perspectiva do usuário, com frontend, backend e MongoDB em execução, como cadastrar produto, componente, sistema e integração, gerar o desenho C4 e buscar com filtros. Ficam fora de `frontend/` e `backend/` e têm suas próprias dependências, conforme [e2e-tests-frontend.md](e2e-tests-frontend.md). `fixtures/` contém as fixtures do Playwright que criam os dados pela API.

Os testes unitários e de componentes do frontend ficam em `frontend/src/`; os testes do backend, inclusive os E2E da API, ficam nos módulos do backend.

## Diretórios gerados

`node_modules/`, `dist/`, `coverage/`, `target/`, `out/`, `test-results/`, `playwright-report/` e `.idea/` são saídas ou arquivos locais de ferramentas; não servem como pastas de código-fonte.

## Convenções de organização

- Crie uma pasta nova somente quando ela representar uma responsabilidade clara e recorrente.
- Mantenha os arquivos de configuração na raiz do aplicativo ao qual pertencem.
- No frontend, não coloque regras de negócio em `components/` ou `views/` e não acesse o backend fora de `services/`.
- No backend, mantenha os nomes estruturais `app`, `domain`, `entrypoint`, `gateway`, `model` e `usecase` e organize as subpastas por funcionalidade.
- Mantenha cada arquivo Java no diretório correspondente ao seu pacote, com um tipo de nível superior por arquivo.
- No backend, não coloque testes junto aos arquivos de produção; use `src/test/java` e `src/test/resources` de cada módulo. No frontend, os testes unitários ficam ao lado do código testado.
- Ao mudar a estrutura física, mova também recursos e testes, atualize os `pom.xml`, `package.json`, caminhos de execução e `AGENTS.md` e verifique o build. Alterar este documento, por si só, não realiza essa mudança.
