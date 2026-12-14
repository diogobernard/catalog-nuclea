# Regras para documentação de API com Spring REST Docs

## Escopo

Aplicar ao criar, revisar ou alterar a documentação dos contratos HTTP do módulo `app`, os controllers em `app/entrypoint`, os testes que geram snippets e a configuração de build da documentação. Seguir também [java.md](java.md), [maven.md](maven.md), [code-standards.md](code-standards.md), [logs.md](logs.md), [unit-tests.md](unit-tests.md) e [e2e-tests.md](e2e-tests.md).

Os exemplos são ilustrativos, em Java, e adaptados da [documentação oficial do Spring REST Docs](https://docs.spring.io/spring-restdocs/index.html) ao catálogo. Rotas, campos, status e headers devem seguir o modelo de dados e as regras do [AGENTS.md](../../AGENTS.md), o [PRD](../../tasks/prd-catalogo-app-init/prd.md) e a TechSpec; não inventar respostas ou regras de negócio para documentar.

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
@Operation(summary = "Consulta um componente do catálogo")
@ApiResponses({
    @ApiResponse(responseCode = "200", description = "Componente encontrado"),
    @ApiResponse(responseCode = "404", description = "Componente não encontrado")
})
@GetMapping("/{name}")
public ResponseEntity<ComponentResponse> findByName(
        @Parameter(description = "Nome do componente") @PathVariable String name) { ... }
```

Preferir:

```java
@GetMapping("/{name}")
public ResponseEntity<ComponentResponse> findByName(@PathVariable String name) { ... }
```

A descrição de `name`, dos status e do corpo passa a viver no teste que exercita a rota.

## Princípios do Spring REST Docs

- A documentação combina **texto escrito à mão em Asciidoctor** com **snippets gerados por testes** de Spring MVC Test (`MockMvc`) ou `WebTestClient`.
- Um snippet só é gerado quando o teste passa. Se a documentação ficar errada, o teste falha: a documentação acompanha o contrato real.
- Documentar a **API**, não a implementação. Descrever recursos, campos, parâmetros, headers e status observáveis; não expor nomes de classes, pacotes ou coleções internas que não façam parte do contrato.
- Neste projeto, usar `MockMvc`, pois o `app` usa Spring MVC (`spring-boot-starter-webmvc`).

## Versões e dependências

- A versão estável consultada é a 4.0.2, que exige Java 17+ e Spring Framework 7. O projeto compila com Java 25 (`java.version` no POM raiz) e usa Spring Boot 4.1.2; confirmar a compatibilidade dessa combinação ao configurar o build.
- Preferir a versão gerenciada pelo Spring Boot. Declarar versão explícita no `<dependencyManagement>` do POM raiz somente se o BOM não a fornecer, conforme [maven.md](maven.md).
- Declarar `spring-restdocs-mockmvc` no `app/pom.xml` com escopo `test`, e `spring-restdocs-asciidoctor` como dependência do `asciidoctor-maven-plugin`, dentro do `<plugin>`, nunca como dependência do projeto. A extensão Asciidoctor exige AsciidoctorJ 3.0.
- Não adicionar `springdoc-openapi-starter-webmvc-ui` nem configuração OpenAPI ao `app`. Se o PRD ou a TechSpec exigir Swagger UI, registrar a decisão na TechSpec antes; mesmo assim, **nenhuma anotação Swagger entra no código**.
- A documentação não altera a aplicação em execução: nada de filtros, interceptadores ou dependências de runtime adicionados apenas para documentar. REST Docs é dependência de teste.

## Configuração Maven

Configurar no `app/pom.xml`, conforme [maven.md](maven.md). O `<dependencyManagement>` não alcança as dependências de plugins; por isso a extensão recebe a versão pela propriedade `spring-restdocs.version` do parent do Spring Boot, a mesma do BOM:

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.restdocs</groupId>
        <artifactId>spring-restdocs-mockmvc</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>

<build>
    <plugins>
        <plugin>
            <groupId>org.asciidoctor</groupId>
            <artifactId>asciidoctor-maven-plugin</artifactId>
            <executions>
                <execution>
                    <id>gerar-documentacao-api</id>
                    <phase>verify</phase>
                    <goals>
                        <goal>process-asciidoc</goal>
                    </goals>
                    <configuration>
                        <sourceDirectory>src/docs/asciidoc</sourceDirectory>
                        <backend>html</backend>
                        <doctype>book</doctype>
                    </configuration>
                </execution>
            </executions>
            <dependencies>
                <dependency>
                    <groupId>org.springframework.restdocs</groupId>
                    <artifactId>spring-restdocs-asciidoctor</artifactId>
                    <version>${spring-restdocs.version}</version>
                </dependency>
            </dependencies>
        </plugin>
    </plugins>
</build>
```

- Fixar a versão do `asciidoctor-maven-plugin` no `<pluginManagement>` do POM raiz, quando o parent do Spring Boot não a gerenciar, com uma versão compatível com AsciidoctorJ 3.0 e Java 25. Conferir o resultado com `help:effective-pom`.
- Os snippets ficam em `app/target/generated-snippets`; os fontes Asciidoctor, em `app/src/docs/asciidoc/`; o HTML gerado, em `app/target/generated-docs/`. A extensão `spring-restdocs-asciidoctor` aponta o atributo `snippets` para `target/generated-snippets`.
- Declarar o `sourceDirectory` explicitamente: a documentação oficial do REST Docs indica `src/main/asciidoc` para Maven, e o projeto usa `src/docs/asciidoc`, conforme [folder-structure.md](folder-structure.md).
- Os testes de documentação têm a tag `integration` e geram os snippets no Failsafe, na fase `integration-test`, conforme [unit-tests.md](unit-tests.md). Por isso o `process-asciidoc` fica na fase `verify`. O exemplo oficial usa `prepare-package`, que neste projeto processaria os documentos antes de existirem os snippets. Não executar os testes de documentação duas vezes nem chamar o goal isoladamente para validar a documentação.
- O HTML não entra no jar: ele é gerado depois da fase `package`. Servir a documentação pela aplicação exige registrar a decisão na TechSpec e reorganizar as fases, sem gerar o jar duas vezes.
- Validar o POM com `./mvnw validate`, sem avisos, e a documentação com `./mvnw -pl app -am verify -Dit.groups=integration -Djacoco.haltOnFailure=false` após alterar o build.

## Testes de documentação

- Colocar os testes em `app/src/test/java/com/nuclea/catalog/entrypoint/<recurso>/`, nomeados `<Controller>DocumentationTest`, conforme [folder-structure.md](folder-structure.md).
- Usar `@WebMvcTest` com o controller testado e dublês dos casos de uso, ou `MockMvc` com contexto completo quando a jornada exigir. Testes com contexto Spring são de integração, conforme [unit-tests.md](unit-tests.md): marcá-los com `@Tag("integration")`, para que rodem no Failsafe, e não classificá-los como unitários.
- Configurar `MockMvc` com `documentationConfiguration(restDocumentation)` e `RestDocumentationExtension`, ou com `@AutoConfigureRestDocs` do Spring Boot.
- Usar `RestDocumentationRequestBuilders` para montar as requisições, permitindo documentar parâmetros de caminho.
- Cada chamada a `document("identificador")` gera, por padrão, `curl-request`, `http-request`, `http-response`, `httpie-request`, `request-body` e `response-body` em `generated-snippets/identificador/`.
- Nomear identificadores em kebab-case por recurso e cenário, como `products/criar`, `components/consultar`, `components/consultar-inexistente`, `components/excluir-em-uso`, `systems/criar-versao-indisponivel` e `search/filtrar-por-tecnologia`.
- Documentar todos os endpoints da API: CRUD de produtos, componentes, sistemas e integrações; dicionário, incluindo as sugestões; grafo do produto; e busca com filtros. Reutilizar descritores comuns, como os campos de um componente e do `ProblemDetail`, em vez de repeti-los em cada teste.
- Health checks e endpoints administrativos, se existirem, ficam em seção separada.
- Documentar sucesso e respostas de erro do contrato: `201` com `Location` na criação, `404` para recurso inexistente e as recusas das regras de domínio, com o corpo `ProblemDetail`. As recusas incluem nome de componente em uso, exclusão de componente em uso (com os produtos e integrações que o usam), segundo sistema do produto, componente inexistente, versão fora das disponíveis, versão escolhida ausente e integração fora do produto ou repetida. Os status seguem a TechSpec.
- Nos componentes, documentar as duas formas de item de stack (`version` ou `available_versions`) e os campos de `info` de cada `type`. Nos sistemas, documentar a versão escolhida de cada tecnologia por produto.
- No grafo, documentar os nós (com `type` e `info.kind`) e as arestas (com `description`, `mode` e `protocol`). Na busca, documentar os filtros (produto, componente, tecnologia e versão), como eles se combinam e o campo que indica a origem da versão: fixa no componente ou escolhida no produto. Nas sugestões do dicionário, documentar a categoria e o prefixo digitado.
- Seguir nomes de métodos em português, em `snake_case`, e Arrange/Act/Assert, conforme [unit-tests.md](unit-tests.md). Verificar o status e os campos com asserções além de documentar.

Exemplo, com rota e campos ilustrativos:

```java
@Tag("integration")
@WebMvcTest(ComponentController.class)
@AutoConfigureRestDocs
class ComponentControllerDocumentationTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FindComponent findComponent;

    @Test
    void documenta_consulta_de_componente_pelo_nome() throws Exception {
        when(findComponent.execute("connector-cd-plugin")).thenReturn(Optional.of(anApplication()));

        var result = mockMvc.perform(get("/components/{name}", "connector-cd-plugin"));

        result
            .andExpect(status().isOk())
            .andDo(document(
                "components/consultar",
                pathParameters(parameterWithName("name").description("Nome do componente, que é o seu identificador")),
                responseFields(applicationFields())));
    }
}
```

Os imports estáticos vêm de `MockMvcRestDocumentation`, `RestDocumentationRequestBuilders`, `RequestDocumentation`, `HeaderDocumentation`, `PayloadDocumentation`, `MockMvcResultMatchers` e `Mockito`. Extrair descritores reutilizados para métodos de fixture no código de teste, respeitando o limite de 30 linhas por método.

## Campos, parâmetros e headers

- Preferir o modo estrito: `requestFields` e `responseFields` falham quando um campo do payload não é documentado ou quando um campo documentado está ausente. Isso protege o contrato contra mudanças acidentais.
- Usar `relaxedRequestFields`/`relaxedResponseFields` apenas para documentar um subconjunto com justificativa no próprio teste. Não usar o modo relaxado para esconder campos não documentados.
- Marcar com `.optional()` somente campos cuja ausência faz parte do contrato, como `version` e `stack` de um item de sistema e `permission` de uma integração; usar `.ignored()` apenas para campos que não pertencem à documentação pública.
- Declarar `.type(JsonFieldType.X)` quando o tipo não puder ser inferido, como em campos opcionais ou nulos.
- Usar `subsectionWithPath` para objetos opacos e `beneathPath` para documentar partes de um payload. Reutilizar descritores com `andWithPrefix("components[].", ...)` e `andWithPrefix("info.stack[].", ...)` em listas.
- Documentar parâmetros de caminho com `pathParameters`, query string com `queryParameters` e headers com `requestHeaders`/`responseHeaders` (incluindo `Location` no `201` da criação). Parâmetros não documentados falham o teste.
- Escrever descrições curtas, em português, com significado, formato, limites e valores possíveis. Por exemplo: `type` com `application`, `database`, `messaging` ou `external`; `info.kind` conforme o tipo; `available_versions` como as versões escolhidas por produto; `mode` com `sync` ou `async`; `permission` com `read` ou `write` em integrações com banco; e a chave do dicionário no formato `^[a-z0-9-]+$`.

## Pré-processamento e dados sensíveis

- Configurar pré-processadores padrão com `operationPreprocessors().withRequestDefaults(...)` e `withResponseDefaults(...)`, aplicando `prettyPrint()` em requisição e resposta.
- Remover dos snippets, com `modifyHeaders().remove(...)`, headers sem valor documental ou sensíveis, como `Authorization`, `Cookie` e `Set-Cookie`.
- Usar `replacePattern` ou `modifyUris` somente para tornar a saída estável (por exemplo, host público), sem alterar a semântica do exemplo.
- **Snippets são documentação versionável e publicada.** Usar apenas dados sintéticos e determinísticos do domínio, como o produto `pcr`, os componentes `connector-cd-plugin` e `db-firp-core` e as tecnologias `atlante` e `jboss`. Nunca usar credenciais, a URI do MongoDB ou endpoints internos reais, conforme [logs.md](logs.md).
- Usar relógio e geradores de identificadores controlados para que os snippets sejam determinísticos entre execuções.

## Documentos Asciidoctor

- Manter um índice em `app/src/docs/asciidoc/index.adoc` e, quando crescer, um arquivo por recurso incluído pelo índice.
- Incluir snippets com `include::{snippets}/components/consultar/http-request.adoc[]`; o atributo `snippets` é definido pela extensão `spring-restdocs-asciidoctor`.
- O texto escrito à mão explica o nome do componente como identificador, as duas formas de item de stack, a escolha de versões por produto, as regras de integridade e suas recusas, a normalização do dicionário, o grafo do produto e os filtros da busca. Os exemplos e tabelas vêm sempre dos snippets gerados, nunca de JSON copiado à mão.

```asciidoc
= API do Catálogo de aplicações
:toc: left
:sectanchors:

== Consultar componente

include::{snippets}/components/consultar/path-parameters.adoc[]
include::{snippets}/components/consultar/http-request.adoc[]
include::{snippets}/components/consultar/response-fields.adoc[]
include::{snippets}/components/consultar/http-response.adoc[]
```

## Verificação

- Confirmar que nenhum arquivo de `src/main` importa `io.swagger`: `grep -rn "io.swagger" app/src/main domain/src/main` deve retornar vazio.
- Executar os testes de documentação com `./mvnw -pl app -am verify -Dit.groups=integration -Djacoco.haltOnFailure=false`, dentro de `backend/`, que também processa os fontes Asciidoctor. Conferir que os snippets esperados foram gerados em `app/target/generated-snippets` e que o HTML em `app/target/generated-docs/` inclui as seções alteradas.
- Uma suíte que descobre zero testes ou um snippet ausente não valida a documentação.
- Manter a verificação de cobertura (goal `check` do `jacoco-maven-plugin`, conforme [unit-tests.md](unit-tests.md)) e os limites de [code-standards.md](code-standards.md). A execução parcial não comprova a cobertura; antes de concluir, executar o `./mvnw verify` completo.
- Informar comandos executados, resultados e limitações de ambiente.

## Referências

- [Spring REST Docs — visão geral](https://docs.spring.io/spring-restdocs/index.html).
- [Primeiros passos](https://docs.spring.io/spring-restdocs/tutorial/getting-started/index.html).
- [Payloads de requisição e resposta](https://docs.spring.io/spring-restdocs/reference/documenting-your-api/request-response-payloads.html).
- [Parâmetros de caminho](https://docs.spring.io/spring-restdocs/reference/documenting-your-api/path-parameters.html).
- [Headers HTTP](https://docs.spring.io/spring-restdocs/reference/documenting-your-api/http-headers.html).
- [Customização de requisições e respostas](https://docs.spring.io/spring-restdocs/reference/customizing-requests-and-responses.html).
- [Requisitos do sistema](https://docs.spring.io/spring-restdocs/system-requirements.html).
- [Asciidoctor Maven Plugin](https://docs.asciidoctor.org/maven-tools/latest/).
