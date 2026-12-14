# Regras para Java

## Escopo

Aplicar ao criar, revisar ou alterar arquivos `*.java` de produção e testes do backend. Para scripts de build, consultar também `gradle.md` (Gradle Kotlin DSL) ou `maven.md` (Maven), conforme a ferramenta do módulo.

Os exemplos são ilustrativos e usam o domínio do catálogo: produtos, componentes, sistemas, integrações e dicionário. Adaptar nomes e contratos ao código real; cada bloco pode representar um arquivo ou trecho independente.

## Versão da linguagem

- O alvo é o **Java SE 25 (LTS)**, definido pela toolchain do Gradle, conforme `gradle.md`, ou por `release` no Maven, conforme `maven.md`. A referência é a [documentação do JDK 25](https://docs.oracle.com/en/java/javase/25/).
- Usar somente recursos permanentes da linguagem e da API. Não habilitar `--enable-preview` nem usar recursos em preview ou módulos incubadores; no JDK 25, por exemplo, Structured Concurrency, Stable Values e tipos primitivos em padrões ainda são preview. Conferir o status em [Java Language Changes by Release](https://docs.oracle.com/en/java/javase/25/language/java-language-changes-release.html).
- Preferir os recursos modernos já permanentes quando melhorarem a leitura: `record`, classes e interfaces `sealed`, expressões `switch`, pattern matching em `instanceof` e `switch`, record patterns, variáveis sem nome (`_`), text blocks, `var` e coleções sequenciadas.
- Não usar arquivos-fonte compactos nem métodos `main` de instância (JEP 512) em código de produção; eles se destinam a programas pequenos e scripts. O ponto de entrada da aplicação continua sendo a classe `Application`.

## Estilo e nomenclatura

- Usar `PascalCase` para classes, interfaces, records e enums, `camelCase` para métodos, campos, parâmetros e variáveis e `SCREAMING_SNAKE_CASE` para constantes `static final`, conforme as [convenções de nomes da JLS](https://docs.oracle.com/javase/specs/jls/se25/html/jls-6.html#jls-6.1).
- Usar nomes descritivos e manter o vocabulário do [AGENTS.md](../../AGENTS.md), do [PRD](../../tasks/prd-catalogo-app-init/prd.md) e de [folder-structure.md](folder-structure.md): `Product`, `CatalogComponent`, `ProductSystem`, `Integration`, `DictionaryTerm`, `StackItem`, `availableVersions`, `originId`, `destinationId`, `segmentation`. Usar "aplicação" (`application`), nunca "microsserviço".
- Nomear em inglês pacotes, classes, interfaces, records, métodos, campos, parâmetros e variáveis (`CatalogComponent`, `SaveIntegrationUseCase`, `execute`, `findByName`, `availableVersions`).
- O contrato externo usa **snake_case**, conforme o AGENTS.md, e deve ser fixado explicitamente na borda quando o nome Java divergir: `@JsonProperty("origin_id")` nos DTOs e `@Field("available_versions")` nos documentos do Spring Data MongoDB. Também são contrato os nomes das coleções (`products`, `components`, `systems`, `integrations`, `dictionary`), o `_id` do componente exposto como `name`, os valores de `type` e `info.kind` (`application`, `non-relational`) e os identificadores do dicionário (`framework:spring-boot`). Não renomear esses contratos por refatoração incidental: isso quebra os documentos já gravados e o frontend.
- Exceções em português: os nomes de métodos de teste em `snake_case`, conforme [unit-tests.md](unit-tests.md), e as mensagens exibidas ao cliente, como o `detail` de um `ProblemDetail`.
- Nomear pacotes com letras minúsculas, sem underscores, a partir de `com.nuclea.catalog`. Preservar os pacotes existentes; não renomeá-los incidentalmente.
- Seguir a formatação configurada no repositório (`.editorconfig` ou formatador do build, quando existirem). Na ausência de configuração, adotar quatro espaços, sem tabs, chave de abertura na mesma linha da declaração e chaves em todo `if`, `else`, `for`, `while` e `do`, mesmo com uma única instrução. Evitar reformatar arquivos sem relação com a tarefa.
- Manter um tipo de nível superior por arquivo `.java`, com o mesmo nome do tipo.
- Usar `var` somente quando o tipo for evidente na própria expressão, como em `new`, em fábricas que nomeiam o tipo ou em literais. Declarar o tipo quando ele não estiver visível na linha.
- Usar a menor visibilidade possível: detalhes de implementação ficam `private` ou no pacote. Declarar `final` as classes que não foram projetadas para herança, exceto as que o Spring precisa estender por proxy, como classes `@Configuration` e beans com `@Transactional` ou outros aspectos.
- Escrever métodos pequenos, com responsabilidades claras. Comentários e Javadoc devem explicar decisões ou restrições relevantes.

Exemplo de nomenclatura e constante, em `domain/usecase/validations`:

```java
package com.nuclea.catalog.usecase.validations;

import java.util.regex.Pattern;

public final class DictionaryKeyFormat {
    private static final Pattern KEY_FORMAT = Pattern.compile("^[a-z0-9-]+$");

    private DictionaryKeyFormat() {
    }

    public static boolean isValid(String key) {
        return KEY_FORMAT.matcher(key).matches();
    }
}
```

## Estado, coleções e nulabilidade

- Preferir estado imutável: campos `private final`, records para valores e parâmetros nunca reatribuídos. Usar variáveis mutáveis apenas quando a reatribuição fizer parte do comportamento esperado.
- Expor coleções por interfaces de leitura (`List`, `Set`, `Map`). Retornar coleções não modificáveis com `List.copyOf`, `List.of` ou `Stream.toList()`. Uma referência `final` e uma coleção não modificável não garantem imutabilidade profunda; controlar referências mutáveis compartilhadas.
- Records são imutáveis apenas na superfície: copiar componentes de coleção no construtor compacto (`versions = List.copyOf(versions);`) e não usar arrays como componentes, pois `equals` compara arrays por referência.
- Usar `Optional<T>` somente como tipo de retorno quando a ausência fizer parte do contrato, como um componente não encontrado. Não usar `Optional` em campos, componentes de record, parâmetros ou elementos de coleção, conforme a [API Note de `Optional`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/Optional.html).
- Nunca retornar `null` em métodos que devolvem `Optional` ou coleções; usar `Optional.empty()` e `List.of()`.
- Quando um dado anulável fizer parte do contrato, documentar a nulabilidade e tratá-la explicitamente na borda. No modelo de dados, por exemplo, um item de `systems` pode não ter `version` nem `stack` (`{ component: "atl.client.batch.01" }`). Se o build adotar anotações de nulabilidade, como JSpecify, aplicá-las de forma consistente.
- Não chamar `Optional.get()` ou `orElseThrow()` sem garantir a presença do valor. Preferir `map`, `orElse`, `orElseGet`, `ifPresentOrElse` ou `orElseThrow(Supplier)` com a exceção do contrato.
- Validar pré-condições com `Objects.requireNonNull` e `IllegalArgumentException`, e invariantes violadas com `IllegalStateException`, sempre com mensagem clara.
- Usar tipos primitivos (`long`, `int`, `boolean`) para valores obrigatórios e wrappers (`Long`, `Integer`, `Boolean`) somente quando a ausência for possível. Comparar wrappers com `equals`, nunca com `==`, e evitar o desempacotamento automático de um valor que pode ser `null`.
- Ao consumir o Spring Data MongoDB, verificar contratos de nulabilidade na borda: `MongoOperations.findById` e `findOne` retornam `null` quando não há documento, e um campo ausente no documento chega como `null` no objeto mapeado, como `version` e `stack` de um item de `systems`.

Exemplo de nulabilidade: o item do sistema trata a ausência de `stack` com o valor padrão do contrato e recusa a ausência do componente.

```java
package com.nuclea.catalog.model.system;

public record SystemComponent(String component, String version, List<ChosenVersion> stack) {
    public SystemComponent {
        Objects.requireNonNull(component, "O componente é obrigatório");
        if (component.isBlank()) {
            throw new IllegalArgumentException("O nome do componente não pode ficar em branco");
        }
        stack = List.copyOf(Objects.requireNonNullElse(stack, List.of()));
    }
}
```

Evitar, fora do construtor, consumir o valor ausente sem tratamento:

```java
static boolean choosesVersions(SystemComponentDocument document) {
    return !document.stack().isEmpty();
}
```

O método acima lança `NullPointerException` para um item gravado sem `stack`. A conversão para `SystemComponent` resolve a ausência uma única vez, na borda.

Exemplo de coleção: retornar uma cópia não modificável para não expor a lista interna. Os elementos deste exemplo também são valores imutáveis.

```java
final class RecognizedVariations {
    private final List<String> variations = new ArrayList<>();

    void register(String variation) {
        variations.add(variation);
    }

    List<String> list() {
        return List.copyOf(variations);
    }
}
```

## Código idiomático e modelagem

- Preferir expressões `switch` com `->` para produzir valores a partir de múltiplas alternativas. Não usar a forma com `:` e `break`, sujeita a fall-through.
- Modelar alternativas fechadas com `sealed interface` e records, e conjuntos fixos de constantes com `enum`. Manter `switch` exaustivo sem `default`, para que o compilador aponte um novo caso não tratado. Exemplos: forma de um item de stack (`FixedVersion`, `AvailableVersions`), tipo do componente (`APPLICATION`, `DATABASE`, `MESSAGING`, `EXTERNAL`), modo da integração (`SYNC`, `ASYNC`) e origem da versão na busca (`FIXED_IN_COMPONENT`, `CHOSEN_IN_PRODUCT`).
- Usar `record` para objetos com semântica de valor, como DTOs, identificadores, filtros e itens de stack. Validar invariantes no construtor compacto e avaliar quais componentes participam de `equals`, `hashCode` e `toString`, que são gerados a partir de todos eles.
- Java não tem argumentos nomeados nem valores padrão. Usar fábricas estáticas com nomes expressivos (`DictionaryTerm.newTerm(...)`), objetos de valor para parâmetros do mesmo tipo (`ChosenVersion(name, version)` em vez de duas `String`) e `enum` ou métodos distintos em vez de parâmetros `boolean`. Evitar cadeias de sobrecargas telescópicas.
- Java 25 não possui string templates. Usar concatenação para textos simples, `formatted` para modelos com vários valores, como a mensagem com as versões disponíveis, e text blocks para textos de várias linhas, como consultas JSON do MongoDB e JSON de teste.
- Usar `Locale.ROOT` em `toLowerCase`, `toUpperCase` e `formatted` aplicados a dados de contrato, como na normalização do dicionário, para não depender da localidade da máquina.
- Colocar comportamentos pequenos e específicos no próprio tipo de valor (`AvailableVersions.requireAvailable(version)`), em vez de classes utilitárias genéricas.
- Escolher entre streams e laços pela clareza. Streams são preguiçosos e úteis em pipelines, como a combinação das versões fixas dos componentes com as escolhidas nos sistemas; não usar efeitos colaterais dentro das operações nem `parallelStream()`.
- Não usar `Optional.ofNullable(...).ifPresent(...)` ou encadeamentos de lambdas apenas para evitar um `if`; preferir cláusulas de guarda.
- Capturar exceções específicas e preservar sua causa (`new MinhaException("mensagem", causa)`); não transformar falhas inesperadas em resultados de sucesso nem em lista vazia. Fechar recursos com `try-with-resources`.

Exemplo de alternativas fechadas e `switch` exaustivo. Cada item de stack tem `version` **ou** `available_versions`, conforme o AGENTS.md:

```java
public sealed interface StackItem {
    String name();

    record FixedVersion(String name, String version) implements StackItem {
    }

    record AvailableVersions(String name, List<String> versions) implements StackItem {
        public AvailableVersions {
            versions = List.copyOf(versions);
        }
    }
}

static VersionSource versionSourceOf(StackItem item) {
    return switch (item) {
        case StackItem.FixedVersion _ -> VersionSource.FIXED_IN_COMPONENT;
        case StackItem.AvailableVersions _ -> VersionSource.CHOSEN_IN_PRODUCT;
    };
}
```

Sem `default`, uma nova forma de item de stack faz o compilador apontar cada `switch` que precisa tratá-la.

Exemplo de fábrica estática no lugar de valores padrão e de comportamento no próprio tipo de valor:

```java
public record DictionaryTerm(String category, String key, String label, List<String> synonyms, boolean active) {
    public DictionaryTerm {
        synonyms = List.copyOf(synonyms);
    }

    public static DictionaryTerm newTerm(String category, String key, String label) {
        return new DictionaryTerm(category, key, label, List.of(), true);
    }

    public String id() {
        return category + ":" + key;
    }
}

DictionaryTerm term = DictionaryTerm.newTerm("framework", "spring-boot", "Spring Boot");
String id = term.id();
```

Exemplo de cláusula de guarda e fábrica imutável, sem estado intermediário:

```java
static Map<String, String> responseHeaders(String location) {
    if (location == null || location.isBlank()) {
        return Map.of("Content-Type", "application/json");
    }
    return Map.of("Content-Type", "application/json", "Location", location.strip());
}
```

Exemplo de `var`: para melhorar a legibilidade do código, sempre declarar o tipo, a menos que ele seja explícito na própria expressão.

Evitar

```java
var result = searchCatalog.execute(filters);
var problem = problem(error, request);
var documents = mongo.find(query, SystemDocument.class);
```

Preferir

```java
SearchResult result = searchCatalog.execute(filters);
ResponseEntity<ProblemDetail> problem = problem(error, request);
var components = new ArrayList<CatalogComponent>();
var document = ComponentDocument.fromDomain(component);
```

**NUNCA** usar o nome totalmente qualificado de um tipo no código; importar o tipo. Java não tem alias de import, e homônimos são comuns neste projeto: o Spring Data e o driver expõem `Document` (a anotação `org.springframework.data.mongodb.core.mapping.Document` e a classe `org.bson.Document`) e `Query`, e os nomes `Component` e `System` colidiriam com `org.springframework.stereotype.Component` e `java.lang.System`, por isso o domínio usa `CatalogComponent` e `ProductSystem`. Manter cada conversão no tipo de borda correspondente, para que cada arquivo importe apenas um dos homônimos.

Evitar

```java
@org.springframework.data.mongodb.core.mapping.Document("components")
record ComponentDocument(@Id String name, String type) { ... }

private SearchResultItem fromBson(org.bson.Document row) { ... }
```

Preferir

```java
// app/gateway/mongo/ComponentDocument.java
import org.springframework.data.mongodb.core.mapping.Document;

@Document("components")
record ComponentDocument(@Id String name, String type) { ... }

// app/gateway/mongo/SearchResultRow.java
import org.bson.Document;

static SearchResultRow fromBson(Document row) { ... }
```

- Não usar imports curinga (`import pacote.*`) nem declarações `import module` (JEP 511) em código de produção; elas escondem a origem dos tipos.
- Restringir imports estáticos a asserções, matchers e builders de testes e de documentação, constantes amplamente usadas e fábricas de DSL das bibliotecas, como `Criteria.where` do Spring Data MongoDB.

## Aplicação neste projeto

- Em componentes Spring, usar injeção por construtor com dependências em campos `private final`. Com um único construtor, não anotar `@Autowired`. Não usar injeção por campo em código de produção.
- O cliente do MongoDB (`MongoClient`) e o `MongoTemplate` são beans únicos, configurados pelo Spring Boot e ajustados em `app/config/mongo`; nunca criar cliente por requisição. Os adaptadores dependem da interface `MongoOperations`, implementada pelo `MongoTemplate`.
- Records podem representar documentos do Spring Data MongoDB, que os instancia pelo construtor canônico. Anotar o componente que guarda o `_id` com `@Id` (no componente, `name`), fixar com `@Field` os nomes em snake_case e avaliar os efeitos de `equals`, `hashCode` e `toString` gerados.
- Versões são texto, como no modelo de dados do AGENTS.md (`"8"`, `"16"`, `["1", "2", "3"]`). Não convertê-las para número nem ordená-las sem uma regra explícita: `"8"` e `"8.0"` são versões diferentes. Comparar a versão escolhida com as disponíveis por igualdade de texto.
- Em DTOs de entrada, usar Bean Validation (`@NotBlank`, `@NotNull`, `@Valid` em objetos aninhados) para detectar campos obrigatórios ausentes, e wrappers para números e booleanos opcionais. Com `boolean`, um `active` ausente no JSON vira `false` silenciosamente.
- O `toString` gerado de um record inclui todos os componentes. Não colocar credenciais em records, como propriedades de configuração com a URI do MongoDB, sem sobrescrever `toString`, conforme [logs.md](logs.md).
- Preservar o argumento `-parameters` do compilador, configurado pelo plugin Spring Boot, do qual o Spring depende para resolver nomes de parâmetros como `@PathVariable` sem nome explícito.
- Regras de unicidade (um sistema por produto, integração não repetida, nome de componente em uso) são verificadas no caso de uso, para devolver uma mensagem clara, e reforçadas por índice único no MongoDB, pois a verificação prévia não basta sob concorrência. O adaptador traduz `DuplicateKeyException` para a exceção do domínio, conforme [clean-architecture.md](clean-architecture.md).

Exemplo de injeção por construtor. `CatalogComponent` é o modelo do domínio; uma implementação do gateway deve ser registrada como bean Spring.

```java
import java.util.Optional;
import org.springframework.stereotype.Service;

public interface FindComponentGateway {
    Optional<CatalogComponent> findByName(String name);
}

@Service
public class FindComponent {
    private final FindComponentGateway gateway;

    public FindComponent(FindComponentGateway gateway) {
        this.gateway = gateway;
    }

    public Optional<CatalogComponent> execute(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome do componente é obrigatório");
        }
        return gateway.findByName(name);
    }
}
```

Neste projeto, o caso de uso real fica no `domain` sem `@Service` e é composto em `app/config`, conforme [clean-architecture.md](clean-architecture.md); o exemplo mostra apenas a injeção por construtor.

## Verificação

- Cobrir mudanças de comportamento com testes focados, incluindo limites e ausência de valores quando relevantes, como versão fora das disponíveis, item de stack sem versão escolhida, item de sistema sem `stack` e termos com números (`db2`, `log4j`).
- Executar os testes afetados pelo Wrapper, por exemplo `./gradlew :domain:test --tests 'com.nuclea.catalog.usecase.validations.DictionaryKeyFormatTest'` ou, em Maven, `./mvnw test -Dtest=DictionaryKeyFormatTest`.
- Compilar sem introduzir novos avisos do `javac`.
- Executar Checkstyle, PMD, SpotBugs, Error Prone ou Spotless quando estiverem configurados. Conferir as tarefas disponíveis antes de invocá-las; este projeto ainda não declara esses plugins.

Exemplo de teste unitário para o formato das chaves do dicionário, sem carregar o contexto Spring:

```java
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DictionaryKeyFormatTest {
    @Test
    void aceita_chave_com_letras_minusculas_numeros_e_hifen() {
        assertTrue(DictionaryKeyFormat.isValid("spring-boot-3"));
    }

    @Test
    void recusa_chave_com_letra_maiuscula() {
        assertFalse(DictionaryKeyFormat.isValid("Postgres"));
    }
}
```

## Referências

- [Documentação do JDK 25](https://docs.oracle.com/en/java/javase/25/).
- [Java Language Changes by Release](https://docs.oracle.com/en/java/javase/25/language/java-language-changes-release.html).
- [Record Classes](https://docs.oracle.com/en/java/javase/25/language/records.html).
- [Sealed Classes](https://docs.oracle.com/en/java/javase/25/language/sealed-classes-interfaces.html).
- [Switch Expressions and Statements](https://docs.oracle.com/en/java/javase/25/language/switch-expressions-statements.html).
- [Pattern Matching](https://docs.oracle.com/en/java/javase/25/language/pattern-matching.html) e [Record Patterns](https://docs.oracle.com/en/java/javase/25/language/record-patterns.html).
- [Unnamed Variables and Patterns](https://docs.oracle.com/en/java/javase/25/language/unnamed-variables-patterns.html).
- [Text Blocks](https://docs.oracle.com/en/java/javase/25/language/text-blocks.html).
- [Local Variable Type Inference (`var`)](https://docs.oracle.com/en/java/javase/25/language/local-variable-type-inference.html).
- [Creating Unmodifiable Lists, Sets, and Maps](https://docs.oracle.com/en/java/javase/25/core/creating-immutable-lists-sets-and-maps.html).
- [API: `Optional`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/Optional.html) e [API: `Objects`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/Objects.html).
- [Java Language Specification SE 25 — Nomes e convenções](https://docs.oracle.com/javase/specs/jls/se25/html/jls-6.html).
