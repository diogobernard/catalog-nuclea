# Estrutura de pastas

Este documento define a organização de pastas para Java, Spring Boot e Gradle neste repositório. A estrutura alvo usa três módulos na raiz, `app`, `domain` e `benchmark`, e diretórios auxiliares para infraestrutura local, datasets, relatórios e scripts do benchmark, conforme a [especificação](../../docs/plano_benchmark_bancos.md).

## Visão geral

```text
database-compare/
├── .agents/
│   ├── rules/
│   └── skills/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── docs/
│       │   └── asciidoc/
│       ├── gatling/
│       │   ├── java/<pacote-base>/load/
│       │   └── resources/
│       ├── main/
│       │   ├── java/<pacote-base>/
│       │   └── resources/
│       └── test/
│           ├── java/<pacote-base>/
│           └── resources/
├── domain/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   └── java/<pacote-base>/
│       └── test/
│           ├── java/<pacote-base>/
│           └── resources/
├── benchmark/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/java/<pacote-base>/benchmark/
│       └── test/java/<pacote-base>/benchmark/
├── datasets/
├── docs/
├── gradle/wrapper/
├── infra/
│   ├── docker-compose.yml
│   └── <banco>/
├── reports/
├── scripts/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── AGENTS.md
└── CLAUDE.md -> AGENTS.md
```

`<pacote-base>` é `com/db/databasecompare`. O código dos três módulos usa o mesmo pacote-base, com tipos distintos para evitar nomes totalmente qualificados duplicados.

O repositório começou com o esqueleto Gradle de módulo único (`src/`). A árvore descreve a organização alvo; criar diretórios quando houver conteúdo e migrar `src/` para os módulos ao introduzir o código da aplicação.

## Módulo `domain`

```text
domain/src/main/java/<pacote-base>/
├── exception/
├── gateway/
├── model/
│   ├── payment/
│   └── listing/
└── usecase/
    ├── payment/
    └── validations/
```

- `model/payment/`: `Payment`, `PaymentId`, `SellerId`, `Money` (centavos e moeda), status e chave de ordenação normalizada do UUID.
- `model/listing/`: período `[from, to)`, limite, cursor opaco e seu conteúdo lógico, página de resultado e o merge ordenado de resultados parciais por mês e bucket.
- `usecase/payment/`: casos de uso de gravar, buscar por ID e listar por seller e período, com porta de entrada e implementação.
- `usecase/validations/`: validações compartilhadas, como formato de UUID, limites de `limit` e período.
- `gateway/`: portas de saída implementadas por cada banco, como `SavePaymentGateway`, `FindPaymentGateway` e `ListPaymentsGateway`.
- `exception/`: falhas de negócio, como pagamento em conflito, cursor incompatível e período inválido.

O hash estável que define o bucket e a decomposição do período em meses no offset UTC-3 são regras do domínio, pois precisam ser idênticas em todos os adaptadores e no gerador de datasets.

O módulo `domain` não depende de `app`, Spring, drivers de banco, SDK da AWS nem Jackson. Seus casos de uso recebem contratos de gateway.

## Módulo `benchmark`

```text
benchmark/src/main/java/<pacote-base>/benchmark/
├── cli/
├── dataset/
├── report/
└── run/
```

- `dataset/`: cenários, geração determinística, manifesto e hashes.
- `run/`: preflight, orquestração do Compose, execução Gatling e validação de integridade.
- `report/`: classificação, resumos, ranking e renderização HTML.
- `cli/`: comandos `benchmark dataset gerar`, `benchmark rodada`, `benchmark comparativo` e cenários separados.

O módulo depende de `domain` para reutilizar regras de período, ordenação e bucket. Não depende de `app` nem cria uma dependência da CLI no processo da API medida.

### Camadas dentro do módulo `domain`

O módulo `domain` é o **núcleo** da aplicação e reúne duas camadas conceituais, separadas por pacote, conforme DDD (Domain ≠ Application) e Clean Architecture (Entities ≠ Use Cases):

| Camada | Pacotes | Conteúdo |
| --- | --- | --- |
| Domínio | `model/`, `exception/`, `gateway/`, `usecase/validations/` | Modelos, invariantes, políticas e validações de negócio e portas de saída. |
| Aplicação | `usecase/<funcionalidade>/` | Casos de uso: porta de entrada e implementação, coordenando regras e gateways. |

- A porta de entrada **e** a implementação de cada caso de uso ficam no `domain`. Somente as portas de saída (`gateway/`) são implementadas no `app`.
- Um caso de uso não chama outro caso de uso. Lógica compartilhada vira política ou validação do domínio.
- Garantias que mudam a semântica do contrato, como "mesmo `paymentId` com conteúdo diferente é conflito", são regra da aplicação e ficam no `domain`; o mecanismo que as implementa (PK, LWT, `attribute_not_exists`, `_id` único) fica no adaptador.
- Proteções técnicas que não mudam a semântica, como timeouts e limites de concorrência do fan-out, ficam no `app`. Critério: se a responsabilidade mudaria ao trocar o banco, ela é técnica e fica no `app`.
- O módulo `domain` não usa nomes ou formatos de headers, rotas e status HTTP.

## Módulo `app`

```text
app/src/main/java/<pacote-base>/
├── Application.java
├── config/
│   ├── properties/
│   └── <banco>/
├── entrypoint/
│   ├── handlers/
│   ├── model/
│   └── payments/
├── exception/
├── gateway/
│   ├── cassandra/
│   ├── dynamodb/
│   ├── mongo/
│   └── postgres/
└── model/
```

- `Application.java`: ponto de inicialização Spring Boot. *SEMPRE* use esse nome.
- `config/`: composição dos casos de uso e beans; `properties/` contém propriedades tipadas (pool, timeouts, consistência, `N` de buckets, variante PostgreSQL); `config/<banco>/` cria o cliente único de cada banco.
- `entrypoint/payments/`: controllers dos 12 endpoints. O contrato é o mesmo para os quatro bancos; o banco é escolhido pelo caminho e a implementação do gateway é escolhida pela composição, sem `switch` por banco espalhado nos controllers.
- `entrypoint/handlers/`: tradução de exceções para `ProblemDetail`, igual para todos os bancos.
- `entrypoint/model/`: DTOs de requisição e resposta, com `toDomain` e `fromDomain`.
- `gateway/<banco>/`: implementação das portas de saída para cada banco, com seus registros de persistência e conversões. Cassandra inclui a projeção de listagem executada fora do POST; PostgreSQL inclui baseline e variante particionada com `payment_locator`.
- `model/`: modelos específicos de infraestrutura que não pertencem a um único banco, como métricas de consultas internas e tempo de merge.
- `exception/`: falhas específicas da aplicação e da infraestrutura, como resultado de escrita desconhecido.

Simulações Gatling ficam em `app/src/gatling/java/<pacote-base>/load/`, uma por operação medida (gravar, buscar por ID, listar), parametrizadas por banco, variante, dataset e taxa oferecida.

## Diretórios auxiliares

- `docs/`: especificação do benchmark e documentação de execução e metodologia.
- `infra/`: `docker-compose.yml` com um perfil por banco, imagens com versões fixadas, limites de CPU/RAM e scripts de schema, índices, partições e GSI em `infra/<banco>/`.
- `datasets/`: gerador determinístico, manifestos (`datasetId`, seed, contagens, faixa de datas, distribuição, hash) e listas pré-geradas de IDs para GET e de consultas de listagem. Datasets grandes gerados não são versionados; o manifesto e a seed sim.
- `reports/`: relatórios por `runId` (JSON/CSV e legível) e o comparativo final. Resultados brutos de execuções locais só são versionados por decisão explícita.
- `scripts/`: preparar o ambiente, executar a sequência por banco (escrita → validação → GET por ID → listagem), coletar recursos dos containers e limpar.
- `gradle/wrapper`: arquivos do Gradle Wrapper compartilhado pelos módulos.
- `build/`, `out/`, `.gradle` e `.idea/` são saídas ou arquivos locais de ferramentas; não servem como pastas de código-fonte.

## Dependências e fluxo

```text
Dependências Gradle: app → domain; benchmark → domain

Fluxo de execução:
entrypoint → usecase → contrato de gateway (domain)
                          ↓ implementação injetada
                    gateway/<banco> (app) → driver → banco
```

As entradas cuidam do protocolo e delegam regras aos casos de uso. Implementações de gateway adaptam os contratos do domínio a cada banco. O domínio não importa controllers, registros de persistência ou clientes de banco.

Os scripts de build usam Gradle Kotlin DSL (`*.gradle.kts`), DSL padrão do Gradle, independentemente de o código da aplicação ser Java; por isso os exemplos abaixo estão em Kotlin.

Exemplo de módulos em `settings.gradle.kts`:

```kotlin
rootProject.name = "database-compare"
include("app", "domain", "benchmark")
```

Exemplo de dependência em `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":domain"))
}
```

`app` gera o executável Spring Boot; `domain` gera uma biblioteca. A configuração efetiva dos plugins e tarefas deve seguir as regras de `gradle.md` (ou de `maven.md`, em builds Maven) e as versões deste projeto.

## Recursos e testes

- Configurações de execução ficam em `app/src/main/resources/`, incluindo `application.yml` e perfis quando necessários.
- Testes ficam em `app/src/test/java/<pacote-base>/` e `domain/src/test/java/<pacote-base>/`, espelhando os pacotes do código testado.
- Testes de casos de uso, modelos, cursor, merge e hash de bucket ficam em `domain`; testes de entradas e adaptadores de banco ficam em `app`.
- Testes E2E ficam em `app/src/test/java/<pacote-base>/e2e/`.
- Testes de documentação da API (`<Controller>DocumentationTest`) ficam em `app/src/test/java/<pacote-base>/entrypoint/payments/`, e os fontes Asciidoctor em `app/src/docs/asciidoc/`, conforme [spring-rest-docs.md](spring-rest-docs.md).
- Fixtures e configurações de teste ficam em `src/test/resources/` do respectivo módulo; criar somente as subpastas que fizerem sentido.

## Convenções de organização

- Manter os nomes estruturais `app`, `domain`, `entrypoint`, `gateway`, `model` e `usecase`.
- Organizar subpastas por responsabilidade ou banco, preservando o sentido de cada módulo.
- Manter cada arquivo Java no diretório correspondente ao seu pacote, com um tipo de nível superior por arquivo.
- Não colocar testes junto aos arquivos de produção; usar os source sets de teste de cada módulo.
- Ao migrar a estrutura física, mover também recursos e testes, atualizar Gradle, caminhos de execução e `AGENTS.md` e verificar o build. Alterar este documento, por si só, não realiza essa migração.
