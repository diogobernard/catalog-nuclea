# Regras para documentação de API com Spring REST Docs

## Escopo

Aplicar ao criar, revisar ou alterar a documentação dos contratos HTTP do módulo `app`, os controllers em `app/entrypoint`, os testes que geram snippets e a configuração de build da documentação. Seguir também [java.md](java.md), [gradle.md](gradle.md) ou [maven.md](maven.md), conforme a ferramenta de build, [code-standards.md](code-standards.md), [logs.md](logs.md), [unit-tests.md](unit-tests.md) e [e2e-tests.md](e2e-tests.md).

Os exemplos são ilustrativos, em Java, e adaptados da [documentação oficial do Spring REST Docs](https://docs.spring.io/spring-restdocs/index.html) ao contrato deste projeto. Rotas, campos e headers devem seguir o contrato real da [especificação](../../docs/plano_benchmark_bancos.md), do PRD e da TechSpec; não inventar respostas ou regras de negócio para documentar.

## Regra obrigatória: nunca usar anotações do Swagger/OpenAPI no código

> **NUNCA USE ANOTAÇÕES DO SWAGGER/OPENAPI NO CÓDIGO.** A documentação da API é produzida pelos testes com Spring REST Docs, não por metadados espalhados em controllers, DTOs e configurações.

- Não importar nem usar nada de `io.swagger.v3.oas.annotations`, incluindo `@Operation`, `@Parameter`, `@Parameters`, `@ApiResponse`, `@ApiResponses`, `@Schema`, `@ArraySchema`, `@Content`, `@ExampleObject`, `@RequestBody` do Swagger, `@Tag`, `@OpenAPIDefinition`, `@Info`, `@Contact`, `@License`, `@SecurityScheme` e `@Hidden`.
- Não usar as anotações legadas `io.swagger.annotations` (`@Api`, `@ApiOperation`, `@ApiModel`, `@ApiModelProperty`, `@ApiParam`).
- Não substituir anotações por classes de "exemplos OpenAPI" ou constantes de payload em `src/main` cuja única finalidade seja alimentar a documentação.
- Motivo: essas anotações poluem a legibilidade, multiplicam linhas nos controllers (violando os limites de [code-standards.md](code-standards.md)), misturam documentação com protocolo e **não são verificadas**: um exemplo ou schema anotado pode divergir do comportamento real sem que nenhum teste falhe.
- Controllers contêm apenas o mapeamento HTTP (`@RestController`, `@RequestMapping`, `@GetMapping`, `@PathVariable`, `@RequestHeader`, `@RequestBody` do Spring etc.) e a delegação ao caso de uso, conforme [clean-architecture.md](clean-architecture.md).
- Ao alterar um controller ou DTO que ainda contenha essas anotações, removê-las e cobrir o contrato correspondente com um teste de documentação. Não acrescentar novas anotações "por consistência" com código legado.

Evitar:

```java
@Operation(summary = "Consulta um pagamento no MongoDB")
@ApiResponses({
    @ApiResponse(responseCode = "200", description = "Pagamento encontrado"),
    @ApiResponse(responseCode = "404", description = "Pagamento não encontrado")
})
@GetMapping("/{paymentId}")
public ResponseEntity<PaymentResponse> findById(
        @Parameter(description = "Identificador do pagamento") @PathVariable String paymentId) { ... }
```

Preferir:

```java
@GetMapping("/{paymentId}")
public ResponseEntity<PaymentResponse> findById(@PathVariable String paymentId) { ... }
```

A descrição de `paymentId`, dos status e do corpo passa a viver no teste que exercita a rota.

## Princípios do Spring REST Docs

- A documentação combina **texto escrito à mão em Asciidoctor** com **snippets gerados por testes** de Spring MVC Test (`MockMvc`) ou `WebTestClient`.
- Um snippet só é gerado quando o teste passa. Se a documentação ficar errada, o teste falha: a documentação acompanha o contrato real.
- Documentar a **API**, não a implementação. Descrever recursos, campos, parâmetros, headers e status observáveis; não expor nomes de classes, pacotes ou tabelas internas.
- Neste projeto, usar `MockMvc`, pois o `app` usa Spring MVC (`spring-boot-starter-webmvc`).

## Versões e dependências

- A versão estável consultada é a 4.0.2, que exige Java 17+ e Spring Framework 7. O projeto usa toolchain 26 e prevê Spring Boot 4; confirmar a compatibilidade dessa combinação ao configurar o build.
- Preferir a versão gerenciada pelo Spring Boot. Declarar versão explícita no catálogo `gradle/libs.versions.toml` somente se o BOM não a fornecer, conforme [gradle.md](gradle.md).
- Declarar `spring-restdocs-mockmvc` em `testImplementation` e `spring-restdocs-asciidoctor` em uma configuração dedicada ao Asciidoctor. A extensão Asciidoctor exige AsciidoctorJ 3.0.
- Não adicionar `springdoc-openapi-starter-webmvc-ui` nem configuração OpenAPI ao `app`. Se o PRD/TechSpec exigir Swagger UI, registrar a decisão na TechSpec antes; mesmo assim, **nenhuma anotação Swagger entra no código**.
- A documentação não pode alterar o caminho medido: nada de filtros, interceptadores ou dependências de runtime adicionados apenas para documentar. REST Docs é dependência de teste.

Exemplo de catálogo:

```toml
[versions]
asciidoctor = "4.0.5"

[libraries]
spring-restdocs-mockmvc = { module = "org.springframework.restdocs:spring-restdocs-mockmvc" }
spring-restdocs-asciidoctor = { module = "org.springframework.restdocs:spring-restdocs-asciidoctor" }

[plugins]
asciidoctor = { id = "org.asciidoctor.jvm.convert", version.ref = "asciidoctor" }
```

## Configuração Gradle

Configurar em `app/build.gradle.kts` com Kotlin DSL e APIs preguiçosas (`tasks.named`, providers), declarando entradas e saídas para preservar o build incremental:

```kotlin
plugins {
    id("org.springframework.boot")
    alias(libs.plugins.asciidoctor)
}

val asciidoctorExt: Configuration by configurations.creating

val snippetsDir = layout.buildDirectory.dir("generated-snippets")

dependencies {
    asciidoctorExt(libs.spring.restdocs.asciidoctor)
    testImplementation(libs.spring.restdocs.mockmvc)
}

tasks.named<Test>("test") {
    outputs.dir(snippetsDir)
}

tasks.named<org.asciidoctor.gradle.jvm.AsciidoctorTask>("asciidoctor") {
    inputs.dir(snippetsDir)
    configurations(asciidoctorExt.name)
    dependsOn(tasks.named("test"))
}
```

- Os snippets ficam em `app/build/generated-snippets`; os fontes Asciidoctor, em `app/src/docs/asciidoc/`; o HTML gerado, em `app/build/docs/asciidoc/`.
- Gerar os snippets na tarefa que executa os testes de documentação. Se eles forem marcados com uma tag de integração, conectar o `asciidoctor` à tarefa correspondente, sem duplicar execuções.
- Para servir a documentação pela aplicação, copiar a saída do `asciidoctor` para `static/docs` no `bootJar`, dependendo do provider da tarefa, sem `afterEvaluate`.
- Validar com `./gradlew help --warning-mode=all` e `./gradlew :app:asciidoctor` após alterar o build.

## Testes de documentação

- Colocar os testes em `app/src/test/java/com/db/databasecompare/entrypoint/payments/`, nomeados `<Controller>DocumentationTest`.
- Usar `@WebMvcTest` com o controller testado e dublês dos casos de uso, ou `MockMvc` com contexto completo quando a jornada exigir. Testes com contexto Spring são de integração, conforme [unit-tests.md](unit-tests.md); não classificá-los como unitários.
- Configurar `MockMvc` com `documentationConfiguration(restDocumentation)` e `RestDocumentationExtension`, ou com `@AutoConfigureRestDocs` do Spring Boot.
- Usar `RestDocumentationRequestBuilders` para montar as requisições, permitindo documentar parâmetros de caminho.
- Cada chamada a `document("identificador")` gera, por padrão, `curl-request`, `http-request`, `http-response`, `httpie-request`, `request-body` e `response-body` em `generated-snippets/identificador/`.
- Nomear identificadores em kebab-case por recurso, banco e cenário, como `payments/mongo/gravar`, `payments/mongo/buscar-por-id`, `payments/mongo/buscar-por-id-nao-encontrado` e `payments/cassandra/listar`.
- Documentar os 12 endpoints funcionais (gravar, buscar por ID e listar para `mongo`, `cassandra`, `dynamodb` e `postgres`). Como o contrato é idêntico entre bancos, reutilizar os mesmos descritores de campos e parâmetros para os quatro; uma divergência de documentação entre bancos indica divergência de contrato e deve falhar o teste.
- Health checks e endpoints administrativos não fazem parte dos 12 endpoints; documentá-los, se existirem, em seção separada.
- Documentar sucesso e respostas de erro do contrato: `201` com `Location` e `200` para repetição idêntica no POST, `409` para mesmo `paymentId` com conteúdo diferente, `404` no GET por ID e `400` para datas inválidas, `from >= to`, `limit` fora de 1 a 100 e cursor incompatível, incluindo o corpo `ProblemDetail` quando existir.
- Na listagem, documentar `sellerId`, `from` (inclusivo), `to` (exclusivo), `limit` (padrão 50, máximo 100), `cursor` (opaco), a ordenação `createdAt DESC, paymentId DESC` e o cursor de próxima página na resposta.
- Seguir nomes de métodos em português, em `snake_case`, e Arrange/Act/Assert, conforme [unit-tests.md](unit-tests.md). Verificar o status e os campos com asserções além de documentar.

Exemplo, com rota e campos ilustrativos:

```java
@WebMvcTest(MongoPaymentController.class)
@AutoConfigureRestDocs
class MongoPaymentControllerDocumentationTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FindPayment findPayment;

    @Test
    void documenta_consulta_de_pagamento_por_identificador() throws Exception {
        when(findPayment.execute(any())).thenReturn(Optional.of(aPayment()));

        var result = mockMvc.perform(get("/payments/mongo/{paymentId}", PAYMENT_ID_FICTICIO));

        result
            .andExpect(status().isOk())
            .andDo(document(
                "payments/mongo/buscar-por-id",
                pathParameters(parameterWithName("paymentId").description("UUID do pagamento")),
                responseFields(paymentFields())));
    }
}
```

Os imports estáticos vêm de `MockMvcRestDocumentation`, `RestDocumentationRequestBuilders`, `RequestDocumentation`, `HeaderDocumentation`, `PayloadDocumentation`, `MockMvcResultMatchers` e `Mockito`. Extrair descritores reutilizados para métodos de fixture no código de teste, respeitando o limite de 30 linhas por método.

## Campos, parâmetros e headers

- Preferir o modo estrito: `requestFields` e `responseFields` falham quando um campo do payload não é documentado ou quando um campo documentado está ausente. Isso protege o contrato contra mudanças acidentais.
- Usar `relaxedRequestFields`/`relaxedResponseFields` apenas para documentar um subconjunto com justificativa no próprio teste. Não usar o modo relaxado para esconder campos não documentados.
- Marcar com `.optional()` somente campos cuja ausência faz parte do contrato; usar `.ignored()` apenas para campos que não pertencem à documentação pública.
- Declarar `.type(JsonFieldType.X)` quando o tipo não puder ser inferido, como em campos opcionais ou nulos.
- Usar `subsectionWithPath` para objetos opacos e `beneathPath` para documentar partes de um payload. Reutilizar descritores com `andWithPrefix("itens[].", ...)` em listas.
- Documentar parâmetros de caminho com `pathParameters`, query string com `queryParameters` e headers com `requestHeaders`/`responseHeaders` (incluindo `Location` no `201` do POST). Parâmetros não documentados falham o teste.
- Escrever descrições curtas, em português, com significado, unidade, formato, limites e valores possíveis (por exemplo, `amountMinor` em centavos, `createdAt` no offset fixo UTC-3 (`-03:00`) com milissegundos, `currency` ISO 4217 e os valores de `status`).

## Pré-processamento e dados sensíveis

- Configurar pré-processadores padrão com `operationPreprocessors().withRequestDefaults(...)` e `withResponseDefaults(...)`, aplicando `prettyPrint()` em requisição e resposta.
- Remover dos snippets, com `modifyHeaders().remove(...)`, headers sem valor documental ou sensíveis, como `Authorization`, `Cookie` e `Set-Cookie`.
- Usar `replacePattern` ou `modifyUris` somente para tornar a saída estável (por exemplo, host público e datas fixas), sem alterar a semântica do exemplo.
- **Snippets são documentação versionável e publicada.** Usar apenas dados sintéticos e determinísticos, como os do gerador de datasets: `paymentId` fixo, `sellerId` como `seller-0001`, `currency` `BRL` e `createdAt` fixo. Nunca usar credenciais, strings de conexão ou endpoints locais reais, conforme [logs.md](logs.md).
- Usar relógio e geradores de identificadores controlados para que os snippets sejam determinísticos entre execuções.

## Documentos Asciidoctor

- Manter um índice em `app/src/docs/asciidoc/index.adoc` e, quando crescer, um arquivo por recurso incluído pelo índice.
- Incluir snippets com `include::{snippets}/payments/mongo/buscar-por-id/http-request.adoc[]`; o atributo `snippets` é definido pela extensão `spring-restdocs-asciidoctor`.
- O texto escrito à mão explica o contrato comum aos quatro bancos, o intervalo `[from, to)`, a ordenação, a paginação por cursor, a repetição de `paymentId`, os códigos de erro e as limitações do DynamoDB Local; os exemplos e tabelas vêm sempre dos snippets gerados, nunca de JSON copiado à mão.

```asciidoc
= API do benchmark de pagamentos
:toc: left
:sectanchors:

== Buscar pagamento por ID no MongoDB

include::{snippets}/payments/mongo/buscar-por-id/path-parameters.adoc[]
include::{snippets}/payments/mongo/buscar-por-id/http-request.adoc[]
include::{snippets}/payments/mongo/buscar-por-id/response-fields.adoc[]
include::{snippets}/payments/mongo/buscar-por-id/http-response.adoc[]
```

## Verificação

- Confirmar que nenhum arquivo de `src/main` importa `io.swagger`: `grep -rn "io.swagger" app/src/main domain/src/main` deve retornar vazio.
- Executar os testes de documentação afetados e `./gradlew :app:asciidoctor`; conferir que os snippets esperados foram gerados e que o HTML inclui as seções alteradas.
- Uma suíte que descobre zero testes ou um snippet ausente não valida a documentação.
- Manter a verificação de cobertura (`jacocoTestCoverageVerification`, conforme [unit-tests.md](unit-tests.md)) e os limites de [code-standards.md](code-standards.md) após a migração.
- Informar comandos executados, resultados e limitações de ambiente.

## Referências

- [Spring REST Docs — visão geral](https://docs.spring.io/spring-restdocs/index.html).
- [Primeiros passos](https://docs.spring.io/spring-restdocs/tutorial/getting-started/index.html).
- [Payloads de requisição e resposta](https://docs.spring.io/spring-restdocs/reference/documenting-your-api/request-response-payloads.html).
- [Parâmetros de caminho](https://docs.spring.io/spring-restdocs/reference/documenting-your-api/path-parameters.html).
- [Headers HTTP](https://docs.spring.io/spring-restdocs/reference/documenting-your-api/http-headers.html).
- [Customização de requisições e respostas](https://docs.spring.io/spring-restdocs/reference/customizing-requests-and-responses.html).
- [Requisitos do sistema](https://docs.spring.io/spring-restdocs/system-requirements.html).
