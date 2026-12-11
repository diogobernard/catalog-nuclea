# Regras para Kotlin

## Escopo

Aplicar ao criar, revisar ou alterar arquivos `*.kt` de produção e testes. Para scripts de build, consultar também `gradle.md`.

Os exemplos são ilustrativos e usam o domínio de pagamentos do benchmark. Adaptar nomes e contratos ao código real; cada bloco pode representar um arquivo ou trecho independente.

## Estilo e nomenclatura

- Usar `PascalCase` para classes e interfaces, `camelCase` para funções e propriedades e `SCREAMING_SNAKE_CASE` para constantes.
- Usar nomes descritivos e manter o vocabulário já adotado pelo projeto e pela [especificação](../../docs/plano_benchmark_bancos.md): `Payment`, `PaymentId`, `SellerId`, `amountMinor`, `createdAt`, `bucket`, `cursor`, `runId`, `datasetId`.
- Nomear em inglês pacotes, classes, interfaces, funções, métodos, propriedades, parâmetros e variáveis (`Payment`, `ListPaymentsQuery`, `execute`, `findById`, `sortKey`).
- O contrato externo também é em inglês e deve ser fixado explicitamente na borda quando o nome Kotlin puder divergir: `@JsonProperty("paymentId")` nos DTOs, nomes de colunas e tabelas (`payment_id`, `payments_by_seller_period`), atributos e índices do DynamoDB Local (`Payments`, `PaymentsBySeller`), campos do MongoDB (`_id`, `sellerId`), valores de enum (`APPROVED`) e nomes de métricas e relatórios. Não renomear esses contratos por refatoração incidental: isso invalida datasets e relatórios já gerados.
- Exceções em português: os nomes de testes entre crases, conforme [unit-tests.md](unit-tests.md), e as mensagens exibidas ao cliente, como o `detail` de um `ProblemDetail`.
- Nomear pacotes com letras minúsculas, sem underscores, a partir de `com.db.databasecompare`. Preservar os pacotes existentes; não renomeá-los incidentalmente.
- Seguir a formatação configurada no repositório (`kotlin.code.style=official`). Na ausência de configuração, adotar quatro espaços, sem tabs, para código novo; evitar reformatar arquivos sem relação com a tarefa.
- Preferir inferência de tipos quando o significado for claro; explicitar tipos de retorno em APIs públicas e quando facilitar a leitura.
- Escrever funções pequenas, com responsabilidades claras. Comentários devem explicar decisões ou restrições relevantes.

Exemplo de nomenclatura, constante e retorno explícito:

```kotlin
package com.db.databasecompare.model.payment

const val MAX_PAGE_LIMIT = 100

data class PageRequest(val limit: Int)

fun isWithinPageLimit(request: PageRequest): Boolean =
    request.limit in 1..MAX_PAGE_LIMIT
```

## Estado, coleções e nulabilidade

- Preferir `val`; usar `var` apenas quando a reatribuição fizer parte do comportamento esperado.
- Expor coleções por interfaces de leitura (`List`, `Set`, `Map`). Uma referência `val` e uma interface de leitura não garantem imutabilidade profunda; controlar referências mutáveis compartilhadas.
- Usar tipos anuláveis somente quando a ausência de valor fizer parte do contrato, como o `cursor` da primeira página ou um pagamento não encontrado.
- Tratar valores ausentes com verificações explícitas, chamadas seguras (`?.`) e Elvis (`?:`), conforme o significado do domínio.
- Evitar `!!`. Validar pré-condições com `require`/`requireNotNull` e invariantes com `check`/`checkNotNull` quando uma falha explícita for apropriada.
- Ao consumir APIs Java, como os drivers de MongoDB e Cassandra, o SDK do DynamoDB e o JDBC, verificar contratos de nulabilidade e tratar tipos de plataforma nas fronteiras.

Exemplo de nulabilidade: evitar uma afirmação forçada quando existe um valor padrão no contrato.

```kotlin
private const val DEFAULT_PAGE_LIMIT = 50

// Evitar: falha quando o limite está ausente.
fun pageLimitUnsafe(limit: Int?): Int = limit!!

// Preferir: a ausência tem tratamento explícito e definido pelo contrato.
fun pageLimit(limit: Int?): Int = limit ?: DEFAULT_PAGE_LIMIT

// Quando a ausência viola uma pré-condição, falhar com mensagem clara.
fun requireAmount(amountMinor: Long?): Long {
    val amount = requireNotNull(amountMinor) { "O valor é obrigatório" }
    require(amount > 0) { "O valor deve ser positivo" }
    return amount
}
```

Exemplo de coleção: retornar uma cópia da estrutura para não expor a lista interna. Os elementos deste exemplo também são valores imutáveis.

```kotlin
class InternalQueryLog {
    private val queries = mutableListOf<String>()

    fun register(query: String) {
        queries.add(query)
    }

    fun list(): List<String> = queries.toList()
}
```

## Código idiomático e modelagem

- Preferir expressões `if` e `when` para produzir valores. Usar `when` para múltiplas alternativas quando melhorar a leitura.
- Modelar alternativas fechadas com `sealed class` ou `sealed interface` e manter o tratamento exaustivo de `when` sem `else` desnecessário. Exemplos: resultado de gravação (`Created`, `AlreadyExists`, `Conflict`), banco (`MONGO`, `CASSANDRA`, `DYNAMODB`, `POSTGRES`) e estado de uma execução (`VALID`, `INVALID`, `INCONCLUSIVE`).
- Usar `data class` para objetos com semântica de valor, como DTOs. Avaliar quais propriedades participam de igualdade, cópia e representação textual.
- Usar parâmetros padrão e argumentos nomeados quando esclarecerem chamadas, principalmente com booleanos ou parâmetros do mesmo tipo, como `from` e `to`.
- Preferir templates de string e funções de extensão pequenas e específicas.
- Usar `let`, `run`, `with`, `apply` e `also` conforme seu receptor e retorno; evitar encadeamentos que escondam o fluxo ou tornem `this` e `it` ambíguos.
- Escolher operações de coleção pela clareza; usar `Sequence` quando houver benefício concreto, como no merge de resultados de vários buckets, considerando tamanho dos dados e operações intermediárias.
- Capturar exceções específicas e preservar sua causa; não transformar falhas inesperadas em resultados de sucesso nem em lista vazia.

Exemplo de DTO, alternativas fechadas e `when` exaustivo:

```kotlin
data class PaymentResponse(val paymentId: String, val sellerId: String)

sealed interface SaveResult {
    data class Created(val payment: PaymentResponse) : SaveResult
    data class AlreadyExists(val payment: PaymentResponse) : SaveResult
    data object Conflict : SaveResult
}

fun httpStatusOf(result: SaveResult): Int = when (result) {
    is SaveResult.Created -> 201
    is SaveResult.AlreadyExists -> 200
    SaveResult.Conflict -> 409
}
```

O exemplo usa números apenas para mostrar o `when`; no código real, usar `HttpStatus`, conforme [code-standards.md](code-standards.md).

Exemplo de parâmetros padrão, argumentos nomeados e função de extensão:

```kotlin
data class ListOptions(
    val limit: Int = 50,
    val cursor: String? = null,
)

fun String.normalizedSellerId(): String = trim().lowercase()

val options = ListOptions(limit = 100, cursor = null)
val sellerId = "  Seller-0001 ".normalizedSellerId()
```

Exemplo de função de escopo: usar `apply` para configurar um objeto mutável e retornar esse objeto, sem escopos aninhados.

```kotlin
fun responseHeaders(location: String?): Map<String, String> {
    val validLocation = location?.trim()?.takeIf { it.isNotEmpty() }
    return mutableMapOf("Content-Type" to "application/json").apply {
        if (validLocation != null) {
            put("Location", validLocation)
        }
    }.toMap()
}
```

Exemplo de função com retorno: para melhorar a legibilidade do código, sempre declarar o tipo de retorno, a menos que ele seja explícito na própria expressão.

Evitar

```kotlin
fun problem(error: ResponseStatusException, request: HttpServletRequest) =
    when (error.statusCode.value()) {
        HttpStatus.NOT_FOUND.value() -> {
            response(
                HttpStatus.NOT_FOUND,
                "Pagamento não encontrado",
                "Não existe pagamento com o identificador informado.",
                request,
            )
        }

        else -> {
            response(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                "Revise os parâmetros enviados.",
                request,
                listOf(ViolationResponse("limit", "limit_invalido", "Informe um valor entre 1 e 100.")),
            )
        }
    }

fun fromDomain(
    payment: Payment,
    sortKey: String,
): PaymentEntity =
    PaymentEntity()
```

Preferir

```kotlin
fun problem(error: ResponseStatusException, request: HttpServletRequest): ResponseEntity<ProblemDetail> =
    when (error.statusCode.value()) {
        HttpStatus.NOT_FOUND.value() -> {
            response(
                HttpStatus.NOT_FOUND,
                "Pagamento não encontrado",
                "Não existe pagamento com o identificador informado.",
                request,
            )
        }

        else -> {
            response(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                "Revise os parâmetros enviados.",
                request,
                listOf(ViolationResponse("limit", "limit_invalido", "Informe um valor entre 1 e 100.")),
            )
        }
    }

fun fromDomain(
    payment: Payment,
    sortKey: String,
) = PaymentEntity()
```

**NUNCA** usar o caminho completo da dependência. Em casos de homônimos, usar o `as`. Isso é comum neste projeto, pois os drivers expõem tipos com nomes iguais (`Document`, `Row`, `Filter`, `Query`).

Evitar

```kotlin
private fun fromCassandra(
    row: com.datastax.oss.driver.api.core.cql.Row,
): com.db.databasecompare.model.payment.Payment {}

private fun toDocument(payment: com.db.databasecompare.model.payment.Payment): org.bson.Document {}
```

Preferir

```kotlin
import com.datastax.oss.driver.api.core.cql.Row as CqlRow
import com.db.databasecompare.model.payment.Payment
import org.bson.Document as BsonDocument

private fun fromCassandra(row: CqlRow): Payment {}

private fun toDocument(payment: Payment): BsonDocument {}
```

## Aplicação neste projeto

- Em componentes Spring, preferir injeção por construtor e dependências em propriedades `val`.
- Clientes de banco (`MongoClient`, `CqlSession`, `DynamoDbClient`, `DataSource`) são beans únicos, criados em `app/config` e reutilizados; nunca criar cliente por requisição.
- Não aplicar `data class` automaticamente a entidades de persistência mapeadas por framework. Considerar identidade persistente, proxies, associações e efeitos de `equals`, `hashCode` e `toString`.
- Usar `Long` para `amountMinor` e `Instant` com precisão de milissegundos para `createdAt`; nunca `Double`/`Float` para dinheiro nem `LocalDateTime` sem fuso.
- Preservar a integração dos plugins Kotlin com Spring e as opções de nulabilidade configuradas no build.

Exemplo de injeção por construtor. `PaymentResponse` é o DTO definido no exemplo de modelagem; uma implementação do gateway deve ser registrada como bean Spring.

```kotlin
import org.springframework.stereotype.Service

interface FindPaymentGateway {
    fun findById(paymentId: String): PaymentResponse?
}

@Service
class FindPayment(private val gateway: FindPaymentGateway) {
    fun execute(paymentId: String): PaymentResponse? {
        require(paymentId.isNotBlank()) { "O identificador do pagamento é obrigatório" }
        return gateway.findById(paymentId)
    }
}
```

Neste projeto, o caso de uso real fica no `domain` sem `@Service` e é composto em `app/config`, conforme [clean-architecture.md](clean-architecture.md); o exemplo mostra apenas a injeção por construtor.

## Verificação

- Cobrir mudanças de comportamento com testes focados, incluindo limites e ausência de valores quando relevantes, como `from` inclusivo, `to` exclusivo e empates de `createdAt`.
- Executar os testes afetados pelo Wrapper, por exemplo `./gradlew test --tests 'com.db.databasecompare.ClasseDeTeste'`.
- Executar ktlint e detekt quando estiverem configurados. Conferir as tarefas disponíveis antes de invocá-las; este projeto ainda não declara esses plugins.

Exemplo de teste unitário para o contrato de `pageLimit`, sem carregar o contexto Spring:

```kotlin
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class PageLimitTest {
    @Test
    fun `usa limite padrao quando o limite esta ausente`() {
        assertEquals(50, pageLimit(null))
    }

    @Test
    fun `preserva o limite informado`() {
        assertEquals(100, pageLimit(100))
    }
}
```

## Referências

- [Boas práticas em Kotlin — Kotlin Brasil (referência temática)](https://kotlin.dev.br/tutoriais/boas-praticas-kotlin/).
- [Convenções oficiais de Kotlin](https://kotlinlang.org/docs/coding-conventions.html).
- [Coleções e interfaces de leitura](https://kotlinlang.org/docs/collections-overview.html).
- [Segurança contra valores nulos](https://kotlinlang.org/docs/null-safety.html).
- [Funções de escopo](https://kotlinlang.org/docs/scope-functions.html).
