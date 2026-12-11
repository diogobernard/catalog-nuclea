# Regras para Java

## Escopo

Aplicar ao criar, revisar ou alterar arquivos `*.java` de produção e testes. Para scripts de build, consultar também `gradle.md` (Gradle Kotlin DSL) ou `maven.md` (Maven), conforme a ferramenta do módulo.

Os exemplos são ilustrativos e usam o domínio de pagamentos do benchmark. Adaptar nomes e contratos ao código real; cada bloco pode representar um arquivo ou trecho independente.

## Versão da linguagem

- O alvo é o **Java SE 25 (LTS)**, definido pela toolchain do Gradle, conforme `gradle.md`, ou por `release` no Maven, conforme `maven.md`. A referência é a [documentação do JDK 25](https://docs.oracle.com/en/java/javase/25/).
- Usar somente recursos permanentes da linguagem e da API. Não habilitar `--enable-preview` nem usar recursos em preview ou módulos incubadores; no JDK 25, por exemplo, Structured Concurrency, Stable Values e tipos primitivos em padrões ainda são preview. Conferir o status em [Java Language Changes by Release](https://docs.oracle.com/en/java/javase/25/language/java-language-changes-release.html).
- Preferir os recursos modernos já permanentes quando melhorarem a leitura: `record`, classes e interfaces `sealed`, expressões `switch`, pattern matching em `instanceof` e `switch`, record patterns, variáveis sem nome (`_`), text blocks, `var` e coleções sequenciadas.
- Não usar arquivos-fonte compactos nem métodos `main` de instância (JEP 512) em código de produção; eles se destinam a programas pequenos e scripts. O ponto de entrada da aplicação continua sendo a classe `Application`.

## Estilo e nomenclatura

- Usar `PascalCase` para classes, interfaces, records e enums, `camelCase` para métodos, campos, parâmetros e variáveis e `SCREAMING_SNAKE_CASE` para constantes `static final`, conforme as [convenções de nomes da JLS](https://docs.oracle.com/javase/specs/jls/se25/html/jls-6.html#jls-6.1).
- Usar nomes descritivos e manter o vocabulário já adotado pelo projeto e pela [especificação](../../docs/plano_benchmark_bancos.md): `Payment`, `PaymentId`, `SellerId`, `amountMinor`, `createdAt`, `bucket`, `cursor`, `runId`, `datasetId`.
- Nomear em inglês pacotes, classes, interfaces, records, métodos, campos, parâmetros e variáveis (`Payment`, `ListPaymentsQuery`, `execute`, `findById`, `sortKey`).
- O contrato externo também é em inglês e deve ser fixado explicitamente na borda quando o nome Java puder divergir: `@JsonProperty("paymentId")` nos DTOs, nomes de colunas e tabelas (`payment_id`, `payments_by_seller_period`), atributos e índices do DynamoDB Local (`Payments`, `PaymentsBySeller`), campos do MongoDB (`_id`, `sellerId`), valores de enum (`APPROVED`) e nomes de métricas e relatórios. Não renomear esses contratos por refatoração incidental: isso invalida datasets e relatórios já gerados.
- Exceções em português: os nomes de métodos de teste em `snake_case`, conforme [unit-tests.md](unit-tests.md), e as mensagens exibidas ao cliente, como o `detail` de um `ProblemDetail`.
- Nomear pacotes com letras minúsculas, sem underscores, a partir de `com.db.databasecompare`. Preservar os pacotes existentes; não renomeá-los incidentalmente.
- Seguir a formatação configurada no repositório (`.editorconfig` ou formatador do build, quando existirem). Na ausência de configuração, adotar quatro espaços, sem tabs, chave de abertura na mesma linha da declaração e chaves em todo `if`, `else`, `for`, `while` e `do`, mesmo com uma única instrução. Evitar reformatar arquivos sem relação com a tarefa.
- Manter um tipo de nível superior por arquivo `.java`, com o mesmo nome do tipo.
- Usar `var` somente quando o tipo for evidente na própria expressão, como em `new`, em fábricas que nomeiam o tipo ou em literais. Declarar o tipo quando ele não estiver visível na linha.
- Usar a menor visibilidade possível: detalhes de implementação ficam `private` ou no pacote. Declarar `final` as classes que não foram projetadas para herança, exceto as que o Spring precisa estender por proxy, como classes `@Configuration` e beans com `@Transactional` ou outros aspectos.
- Escrever métodos pequenos, com responsabilidades claras. Comentários e Javadoc devem explicar decisões ou restrições relevantes.

Exemplo de nomenclatura, constante e record:

```java
package com.db.databasecompare.model.payment;

public record PageRequest(int limit) {
    public static final int MAX_PAGE_LIMIT = 100;

    public boolean isWithinPageLimit() {
        return limit >= 1 && limit <= MAX_PAGE_LIMIT;
    }
}
```

## Estado, coleções e nulabilidade

- Preferir estado imutável: campos `private final`, records para valores e parâmetros nunca reatribuídos. Usar variáveis mutáveis apenas quando a reatribuição fizer parte do comportamento esperado.
- Expor coleções por interfaces de leitura (`List`, `Set`, `Map`). Retornar coleções não modificáveis com `List.copyOf`, `List.of` ou `Stream.toList()`. Uma referência `final` e uma coleção não modificável não garantem imutabilidade profunda; controlar referências mutáveis compartilhadas.
- Records são imutáveis apenas na superfície: copiar componentes de coleção no construtor compacto (`items = List.copyOf(items);`) e não usar arrays como componentes, pois `equals` compara arrays por referência.
- Usar `Optional<T>` somente como tipo de retorno quando a ausência fizer parte do contrato, como um pagamento não encontrado. Não usar `Optional` em campos, componentes de record, parâmetros ou elementos de coleção, conforme a [API Note de `Optional`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/Optional.html).
- Nunca retornar `null` em métodos que devolvem `Optional` ou coleções; usar `Optional.empty()` e `List.of()`.
- Quando um dado anulável fizer parte do contrato, como o `cursor` da primeira página, documentar a nulabilidade e tratá-la explicitamente na borda. Se o build adotar anotações de nulabilidade, como JSpecify, aplicá-las de forma consistente.
- Não chamar `Optional.get()` ou `orElseThrow()` sem garantir a presença do valor. Preferir `map`, `orElse`, `orElseGet`, `ifPresentOrElse` ou `orElseThrow(Supplier)` com a exceção do contrato.
- Validar pré-condições com `Objects.requireNonNull` e `IllegalArgumentException`, e invariantes violadas com `IllegalStateException`, sempre com mensagem clara.
- Usar tipos primitivos (`long`, `int`, `boolean`) para valores obrigatórios e wrappers (`Long`, `Integer`) somente quando a ausência for possível. Comparar wrappers com `equals`, nunca com `==`, e evitar o desempacotamento automático de um valor que pode ser `null`.
- Ao consumir os drivers de MongoDB e Cassandra, o SDK do DynamoDB e o JDBC, verificar contratos de nulabilidade na borda: `first()` do MongoDB pode retornar `null`, e `ResultSet.getLong` retorna `0` para `NULL` (usar `getObject(coluna, Long.class)` quando a coluna for anulável).

Exemplo de nulabilidade: evitar o desempacotamento de um valor ausente quando existe um valor padrão no contrato.

```java
final class PageLimits {
    private static final int DEFAULT_PAGE_LIMIT = 50;

    private PageLimits() {
    }

    // Evitar: lança NullPointerException quando o limite está ausente.
    static int pageLimitUnsafe(Integer limit) {
        return limit;
    }

    // Preferir: a ausência tem tratamento explícito e definido pelo contrato.
    static int pageLimit(Integer limit) {
        return Objects.requireNonNullElse(limit, DEFAULT_PAGE_LIMIT);
    }

    // Quando a ausência viola uma pré-condição, falhar com mensagem clara.
    static long requireAmount(Long amountMinor) {
        long amount = Objects.requireNonNull(amountMinor, "O valor é obrigatório");
        if (amount <= 0) {
            throw new IllegalArgumentException("O valor deve ser positivo");
        }
        return amount;
    }
}
```

Exemplo de coleção: retornar uma cópia não modificável para não expor a lista interna. Os elementos deste exemplo também são valores imutáveis.

```java
final class InternalQueryLog {
    private final List<String> queries = new ArrayList<>();

    void register(String query) {
        queries.add(query);
    }

    List<String> list() {
        return List.copyOf(queries);
    }
}
```

## Código idiomático e modelagem

- Preferir expressões `switch` com `->` para produzir valores a partir de múltiplas alternativas. Não usar a forma com `:` e `break`, sujeita a fall-through.
- Modelar alternativas fechadas com `sealed interface` e records, e conjuntos fixos de constantes com `enum`. Manter `switch` exaustivo sem `default`, para que o compilador aponte um novo caso não tratado. Exemplos: resultado de gravação (`Created`, `AlreadyExists`, `Conflict`), banco (`MONGO`, `CASSANDRA`, `DYNAMODB`, `POSTGRES`) e estado de uma execução (`VALID`, `INVALID`, `INCONCLUSIVE`).
- Usar `record` para objetos com semântica de valor, como DTOs, identificadores e consultas. Validar invariantes no construtor compacto e avaliar quais componentes participam de `equals`, `hashCode` e `toString`, que são gerados a partir de todos eles.
- Java não tem argumentos nomeados nem valores padrão. Usar fábricas estáticas com nomes expressivos (`ListOptions.firstPage(100)`), objetos de valor para parâmetros do mesmo tipo (`Period(from, to)` em vez de dois `Instant`) e `enum` ou métodos distintos em vez de parâmetros `boolean`. Evitar cadeias de sobrecargas telescópicas.
- Java 25 não possui string templates. Usar concatenação para textos simples, `formatted` para modelos com vários valores e text blocks para textos de várias linhas, como CQL, SQL e JSON de teste.
- Usar `Locale.ROOT` em `toLowerCase`, `toUpperCase` e `formatted` aplicados a dados de contrato, para não depender da localidade da máquina.
- Colocar comportamentos pequenos e específicos no próprio tipo de valor (`SellerId.normalized()`), em vez de classes utilitárias genéricas.
- Escolher entre streams e laços pela clareza. Streams são preguiçosos e úteis em pipelines, como o merge de resultados de vários buckets; não usar efeitos colaterais dentro das operações nem `parallelStream()`, cuja concorrência não é controlada pelo adaptador.
- Não usar `Optional.ofNullable(...).ifPresent(...)` ou encadeamentos de lambdas apenas para evitar um `if`; preferir cláusulas de guarda.
- Capturar exceções específicas e preservar sua causa (`new MinhaException("mensagem", causa)`); não transformar falhas inesperadas em resultados de sucesso nem em lista vazia. Fechar recursos com `try-with-resources`.

Exemplo de DTO, alternativas fechadas e `switch` exaustivo:

```java
public record PaymentResponse(String paymentId, String sellerId) {
}

public sealed interface SaveResult {
    record Created(PaymentResponse payment) implements SaveResult {
    }

    record AlreadyExists(PaymentResponse payment) implements SaveResult {
    }

    record Conflict() implements SaveResult {
    }
}

static int httpStatusOf(SaveResult result) {
    return switch (result) {
        case SaveResult.Created _ -> 201;
        case SaveResult.AlreadyExists _ -> 200;
        case SaveResult.Conflict _ -> 409;
    };
}
```

O exemplo usa números apenas para mostrar o `switch`; no código real, usar `HttpStatus`, conforme [code-standards.md](code-standards.md).

Exemplo de fábrica estática no lugar de valores padrão e de comportamento no próprio tipo de valor:

```java
public record ListOptions(int limit, String cursor) {
    private static final int DEFAULT_LIMIT = 50;

    public static ListOptions firstPage() {
        return firstPage(DEFAULT_LIMIT);
    }

    public static ListOptions firstPage(int limit) {
        return new ListOptions(limit, null);
    }
}

public record SellerId(String value) {
    public SellerId normalized() {
        return new SellerId(value.strip().toLowerCase(Locale.ROOT));
    }
}

ListOptions options = ListOptions.firstPage(100);
SellerId sellerId = new SellerId("  Seller-0001 ").normalized();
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
var page = listPayments.execute(query);
var problem = problem(error, request);
var rows = session.execute(statement);
```

Preferir

```java
PaymentPage page = listPayments.execute(query);
ResponseEntity<ProblemDetail> problem = problem(error, request);
var payments = new ArrayList<Payment>();
var entity = PaymentEntity.fromDomain(payment, sortKey);
```

**NUNCA** usar o nome totalmente qualificado de um tipo no código; importar o tipo. Java não tem alias de import, e homônimos são comuns neste projeto, pois os drivers expõem tipos com nomes iguais (`Document`, `Row`, `Filter`, `Query`). Manter cada conversão no tipo de borda do respectivo banco, para que cada arquivo importe apenas um dos homônimos.

Evitar

```java
private Payment fromCassandra(com.datastax.oss.driver.api.core.cql.Row row) { ... }

private org.bson.Document toDocument(com.db.databasecompare.model.payment.Payment payment) { ... }
```

Preferir

```java
// app/gateway/cassandra/CassandraPaymentRow.java
import com.datastax.oss.driver.api.core.cql.Row;

static CassandraPaymentRow fromRow(Row row) { ... }

// app/gateway/mongo/MongoPaymentDocument.java
import org.bson.Document;

Document toBson() { ... }
```

- Não usar imports curinga (`import pacote.*`) nem declarações `import module` (JEP 511) em código de produção; elas escondem a origem dos tipos.
- Restringir imports estáticos a asserções, matchers e builders de testes e de documentação, constantes amplamente usadas e fábricas de DSL das bibliotecas, como `Filters.eq` do MongoDB.

## Aplicação neste projeto

- Em componentes Spring, usar injeção por construtor com dependências em campos `private final`. Com um único construtor, não anotar `@Autowired`. Não usar injeção por campo em código de produção.
- Clientes de banco (`MongoClient`, `CqlSession`, `DynamoDbClient`, `DataSource`) são beans únicos, criados em `app/config` e reutilizados; nunca criar cliente por requisição.
- Não aplicar `record` automaticamente a entidades de persistência mapeadas por framework. Records são `final` e imutáveis; considerar construtor sem argumentos, identidade persistente, proxies, associações e efeitos de `equals`, `hashCode` e `toString`.
- Usar `long` para `amountMinor` e `Instant` com precisão de milissegundos para `createdAt`; nunca `double`/`float` para dinheiro nem `LocalDateTime` sem fuso.
- Em DTOs de entrada, usar wrappers (`Long`, `Integer`) e Bean Validation para detectar campos obrigatórios ausentes. Com tipos primitivos, um campo ausente no JSON vira `0` silenciosamente.
- O `toString` gerado de um record inclui todos os componentes. Não colocar credenciais em records, como propriedades de configuração, sem sobrescrever `toString`, conforme [logs.md](logs.md).
- Preservar o argumento `-parameters` do compilador, configurado pelo plugin Spring Boot, do qual o Spring depende para resolver nomes de parâmetros como `@PathVariable` sem nome explícito.
- O modelo de concorrência dos adaptadores (pool de threads de plataforma, threads virtuais ou `CompletableFuture`) faz parte da configuração comparada: aplicá-lo igualmente aos quatro bancos e registrá-lo na execução.

Exemplo de injeção por construtor. `PaymentResponse` é o DTO definido no exemplo de modelagem; uma implementação do gateway deve ser registrada como bean Spring.

```java
import java.util.Optional;
import org.springframework.stereotype.Service;

public interface FindPaymentGateway {
    Optional<PaymentResponse> findById(String paymentId);
}

@Service
public class FindPayment {
    private final FindPaymentGateway gateway;

    public FindPayment(FindPaymentGateway gateway) {
        this.gateway = gateway;
    }

    public Optional<PaymentResponse> execute(String paymentId) {
        if (paymentId == null || paymentId.isBlank()) {
            throw new IllegalArgumentException("O identificador do pagamento é obrigatório");
        }
        return gateway.findById(paymentId);
    }
}
```

Neste projeto, o caso de uso real fica no `domain` sem `@Service` e é composto em `app/config`, conforme [clean-architecture.md](clean-architecture.md); o exemplo mostra apenas a injeção por construtor.

## Verificação

- Cobrir mudanças de comportamento com testes focados, incluindo limites e ausência de valores quando relevantes, como `from` inclusivo, `to` exclusivo e empates de `createdAt`.
- Executar os testes afetados pelo Wrapper, por exemplo `./gradlew test --tests 'com.db.databasecompare.ClasseDeTeste'` ou, em Maven, `./mvnw test -Dtest=ClasseDeTeste`.
- Compilar sem introduzir novos avisos do `javac`.
- Executar Checkstyle, PMD, SpotBugs, Error Prone ou Spotless quando estiverem configurados. Conferir as tarefas disponíveis antes de invocá-las; este projeto ainda não declara esses plugins.

Exemplo de teste unitário para o contrato de `pageLimit`, sem carregar o contexto Spring:

```java
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PageLimitsTest {
    @Test
    void usa_limite_padrao_quando_o_limite_esta_ausente() {
        assertEquals(50, PageLimits.pageLimit(null));
    }

    @Test
    void preserva_o_limite_informado() {
        assertEquals(100, PageLimits.pageLimit(100));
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
