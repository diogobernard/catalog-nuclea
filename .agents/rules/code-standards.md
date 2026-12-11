# Padrões de codificação

## Escopo

Aplicar ao código Kotlin dos módulos `app` e `domain`, ao gerador de datasets e às simulações Gatling, em conjunto com [kotlin.md](kotlin.md), [folder-structure.md](folder-structure.md), [logs.md](logs.md) e as rules de testes. Para Gradle Kotlin DSL, seguir também [gradle.md](gradle.md). Para documentar a API HTTP, seguir [spring-rest-docs.md](spring-rest-docs.md); nunca usar anotações do Swagger/OpenAPI no código.

Preservar o pacote-base `com.db.databasecompare` e a dependência `app → domain`. Os exemplos são ilustrativos; cada trecho representa o arquivo e a camada indicados, sem exigir a criação dos recursos exemplificados.

## Não inserir comentários desnecessários

Escrever código que explique sua intenção com nomes expressivos, contratos claros e funções pequenas. Não inserir comentários que repitam o código. Comentários são permitidos somente quando absolutamente necessários para explicar uma restrição, uma expressão complexa ou uma decisão técnica que não possa ser expressa pelos nomes, como a escolha do algoritmo de hash do bucket ou o motivo de não usar `BETWEEN` no DynamoDB Local.

```kotlin
fun isValidLimit(limit: Int): Boolean = limit in 1..MAX_PAGE_LIMIT

fun hasSeller(sellerId: String): Boolean = sellerId.isNotBlank()
```

Documentação de contratos deve explicar comportamento, pré-condições e significado dos dados, sem narrar cada instrução do método.

## Limitar classes e arquivos Kotlin a 150 linhas e 200 para testes

Classes e arquivos `.kt` devem ter, no máximo, 150 linhas; para testes, até 200 linhas. Ao atingir o limite, extrair responsabilidades coesas para classes, funções ou arquivos próprios. O limite considera o arquivo completo, incluindo imports e linhas em branco; não se aplica a arquivos Markdown.

Não dividir uma responsabilidade arbitrariamente para satisfazer o número de linhas. Separar, por exemplo, o gateway de gravação do Cassandra, sua reconciliação, seus registros de persistência e a consulta com fan-out, respeitando as camadas do projeto.

Exemplo de caso de uso pequeno no `domain`, dependente de contratos:

```kotlin
interface FindPayment {
    fun execute(paymentId: PaymentId): Payment?
}

interface FindPaymentGateway {
    fun findById(paymentId: PaymentId): Payment?
}

class FindPaymentUseCase(
    private val payments: FindPaymentGateway,
) : FindPayment {
    override fun execute(paymentId: PaymentId): Payment? = payments.findById(paymentId)
}
```

Os três tipos do exemplo pertencem a arquivos próprios. Aplicar a organização ao código novo e às responsabilidades alteradas, mantendo o trabalho solicitado focado.

## Limitar métodos e funções a 30 linhas

Métodos e funções devem ter, no máximo, 30 linhas, incluindo a assinatura. Extrair comportamentos maiores em funções com uma responsabilidade clara. Não esconder um fluxo extenso em uma única expressão ou linha.

```kotlin
fun requireLimit(limit: Int): Int {
    require(limit in 1..MAX_PAGE_LIMIT) { "O limite deve estar entre 1 e $MAX_PAGE_LIMIT" }
    return limit
}
```

As funções extraídas também devem respeitar esse limite. Não criar helpers genéricos para reduzir a contagem de linhas.

## Formatação de código

Evitar:

```kotlin
val page =
            listPayments
                .execute(
                    ListPaymentsQuery(
                        sellerId = SellerId(sellerId),
                        period = Period(from, to),
                        limit = limit,
                    ),
                ).items
```

Preferir:

```kotlin
val page = listPayments.execute(
    ListPaymentsQuery(
        sellerId = SellerId(sellerId),
        period = Period(from, to),
        limit = limit,
    ),
).items
```

## Formatar código para linhas muito extensas

Evitar:

```kotlin
override fun save(payment: Payment): SaveResult {
    val bucket = bucketPolicy.bucketOf(payment.id)
    val bySeller = PaymentBySellerRow.fromDomain(payment, MonthKey.of(payment.createdAt), bucket, payment.sortKey())
    val reserved = reserveId(payment)
    if (!reserved.applied) return compareExisting(payment, reserved)
    writeProjection(bySeller, payment.id)
    return SaveResult.Created(payment)
}

Payment(
    id = PaymentId.parse(input.paymentId),sellerId = SellerId(input.sellerId),amount = Money(input.amountMinor, input.currency),
    status = PaymentStatus.valueOf(input.status),createdAt = ContractInstant.parse(input.createdAt),
)

@Bean
fun cassandraSession(properties: CassandraProperties): CqlSession = sessionBuilder(properties.contactPoint, properties.localDatacenter).build()
```

Preferir:

```kotlin
override fun save(payment: Payment): SaveResult {
    val bucket = bucketPolicy.bucketOf(payment.id)
    val bySeller = PaymentBySellerRow.fromDomain(
        payment,
        MonthKey.of(payment.createdAt),
        bucket,
    )
    val reserved = reserveId(payment)
    if (!reserved.applied) return compareExisting(payment, reserved)
    writeProjection(bySeller, payment.id)
    return SaveResult.Created(payment)
}

Payment(
    id = PaymentId.parse(input.paymentId),
    sellerId = SellerId(input.sellerId),
    amount = Money(input.amountMinor, input.currency),
    status = PaymentStatus.valueOf(input.status),
    createdAt = ContractInstant.parse(input.createdAt),
)

@Bean
fun cassandraSession(properties: CassandraProperties): CqlSession =
    sessionBuilder(properties.contactPoint, properties.localDatacenter).build()
```

## Preferir cláusulas de guarda

Não aninhar mais de três níveis de `if`/`else`. Usar `require`, cláusulas de guarda e retornos antecipados para encerrar casos inválidos ou ausentes antes do fluxo principal. Capturar somente exceções esperadas e preservar suas causas.

Evitar:

```kotlin
fun decodeCursor(raw: String?): Cursor? {
    if (raw != null) {
        if (raw.isNotBlank()) {
            return Cursor.decode(raw)
        }
    }
    return null
}
```

Preferir:

```kotlin
fun decodeCursor(raw: String?): Cursor? {
    if (raw.isNullOrBlank()) return null
    return Cursor.decode(raw)
}
```

Não usar um retorno antecipado para transformar falhas de banco em sucesso, `404` ou lista vazia, nem para tratar uma escrita com resultado desconhecido como confirmada.

## Limitar parâmetros a três

Evitar métodos e funções com mais de três parâmetros. Agrupar informações do mesmo contexto em um objeto nomeado, sem reunir dados sem relação apenas para esconder a assinatura. Em construtores de serviços, muitas dependências indicam uma possível mistura de responsabilidades.

```kotlin
data class ListPaymentsQuery(
    val sellerId: SellerId,
    val period: Period,
    val limit: Int,
    val cursor: Cursor?,
)

interface ListPayments {
    fun execute(query: ListPaymentsQuery): PaymentPage
}
```

Campos de um `data class` que representa um contrato HTTP, um modelo ou um registro persistido seguem a estrutura real desse contrato; não criar agrupamentos artificiais para limitar seu construtor a três campos.

## Evitar linhas em branco dentro de funções

Organizar métodos de produção pela extração de responsabilidades e por nomes claros, evitando linhas em branco dentro do corpo. Manter linhas em branco entre membros de classes e entre funções de um arquivo.

```kotlin
fun mergePages(pages: List<List<Payment>>, limit: Int): List<Payment> {
    val merged = pages.flatten().sortedWith(PAYMENT_ORDER)
    val distinct = merged.distinctBy(Payment::id)
    return distinct.take(limit)
}
```

Em testes, manter a separação entre preparação, ação e verificação com linhas em branco, conforme [unit-tests.md](unit-tests.md) e [e2e-tests.md](e2e-tests.md).

## Extrair números e strings mágicos

Extrair regras de contrato, limites, códigos, nomes de tabelas, índices e chaves para constantes com nomes que expliquem seu significado. Usar o escopo mais próximo da responsabilidade: `const val` para constantes de compilação e `val` para objetos imutáveis como formatadores.

```kotlin
private const val DEFAULT_PAGE_LIMIT = 50
private const val MAX_PAGE_LIMIT = 100
private const val GSI_PAYMENTS_BY_SELLER = "PaymentsBySeller"
private val CONTRACT_INSTANT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX").withZone(ZoneOffset.ofHours(-3))
```

Usar enums e constantes de bibliotecas quando já representarem o conceito, como `HttpStatus.NOT_FOUND`. Valores que variam por execução do benchmark (`N` de buckets, tamanho de pool, timeouts, consistência, variante PostgreSQL) são propriedades tipadas, registradas no relatório, não constantes.

## Declarar variáveis perto do uso

Declarar variáveis no menor escopo possível e próximas da operação que as utiliza. Preferir `val`; usar `var` somente quando a mudança de estado for necessária. Evitar preparar dados que uma cláusula de guarda pode tornar dispensáveis.

```kotlin
class FindPaymentUseCase(private val payments: FindPaymentGateway) : FindPayment {
    override fun execute(paymentId: PaymentId): Payment? {
        val payment = payments.findById(paymentId) ?: return null
        return payment
    }
}
```

## Aplicar SOLID

Aplicar os cinco princípios a responsabilidades e contratos concretos do projeto. Não criar hierarquias, classes base ou abstrações sem um comportamento que as justifique.

| Princípio | Diretriz | Exemplo no projeto |
| --- | --- | --- |
| **S — responsabilidade única** | Cada classe tem uma responsabilidade e um motivo principal para mudar. | Controller cuida do protocolo; caso de uso coordena regras; gateway acessa um banco; reconciliador repara projeções do Cassandra. |
| **O — aberto para extensão** | Acrescentar comportamentos por novos contratos ou implementações, sem espalhar condicionais por consumidores. | Uma variante PostgreSQL particionada implementa as mesmas portas que a baseline, selecionada na composição. |
| **L — substituição de Liskov** | Implementações da mesma interface preservam pré-condições, resultados, ausência e falhas do contrato. | Os gateways dos quatro bancos devolvem a mesma página para a mesma consulta e distinguem igualmente ausência, conflito e falha. |
| **I — segregação de interfaces** | Expor contratos pequenos para as operações de que cada consumidor precisa. | `FindPaymentGateway` não carrega métodos de gravação ou listagem que o caso de uso de busca não utiliza. |
| **D — inversão de dependências** | Casos de uso dependem de abstrações do domínio; detalhes de infraestrutura implementam essas abstrações no `app`. | O gateway DynamoDB Local é fornecido ao caso de uso por composição, sem importar o SDK no `domain`. |

Para o princípio aberto/fechado, selecionar a implementação pela composição da aplicação. Para substituição, proteger o comportamento comum com testes de contrato executados contra os quatro gateways. Não implementar uma interface lançando `UnsupportedOperationException` porque um banco não suporta a operação.

## Sempre usar interfaces nas assinaturas e na injeção de dependências

**Sempre usar interfaces para dependências de comportamento recebidas ou expostas por funções, serviços, casos de uso, gateways e construtores.** Não exigir a implementação concreta quando o consumidor precisa apenas de seu contrato.

Expor também coleções pelas interfaces `List`, `Set`, `Map` ou `Collection`, sem exigir `ArrayList`, `HashSet` ou `HashMap` nas assinaturas. Instanciar implementações concretas somente onde elas são construídas e configuradas.

Evitar:

```kotlin
class FindPaymentUseCase(
    private val payments: CassandraPaymentGateway,
)

interface MergePages {
    fun merge(pages: ArrayList<ArrayList<Payment>>): ArrayList<Payment>
}
```

Preferir:

```kotlin
class FindPaymentUseCase(
    private val payments: FindPaymentGateway,
) : FindPayment {
    override fun execute(paymentId: PaymentId): Payment? = payments.findById(paymentId)
}

fun sortForContract(payments: List<Payment>): List<Payment> =
    payments.sortedWith(
        compareByDescending<Payment> { it.createdAt }.thenByDescending { it.sortKey },
    )
```

Essa regra trata contratos de comportamento e coleções. Tipos de valor e dados, como `Long`, `String`, `Instant`, modelos, DTOs e registros persistidos, continuam sendo tipos concretos nas assinaturas; não criar interfaces para cada campo de um `data class`. Fábricas e configuração podem construir classes concretas e devem expor o contrato disponível da biblioteca, como `CqlSession`, `MongoClient` e `DynamoDbClient`, que já são interfaces.

## Usar generics somente quando extremamente necessário

**SOMENTE QUANDO FOR EXTREMAMENTE NECESSÁRIO** criar funções, classes ou interfaces próprias com parâmetros de tipo (`<T>`, `<R>` etc.). Preferir contratos específicos, com entradas e saídas que expressem a operação real.

Não criar um gateway, repositório, conversor ou adaptador base genérico para reutilizar código entre os quatro bancos. Evitar `Any`, casts não verificados, `Class<T>`, `reified`, múltiplos parâmetros de tipo e abstrações que transfiram ao consumidor a escolha do tipo de resposta.

Evitar:

```kotlin
interface DatabaseGateway<R> {
    fun <T> query(statement: String, mapper: (R) -> T): List<T>
}
```

Preferir:

```kotlin
interface ListPaymentsGateway {
    fun listPartition(partition: ListingPartition, limit: Int): List<Payment>
}
```

O uso de tipos parametrizados exigidos por coleções e bibliotecas, como `List<Payment>` ou `MongoCollection<Document>`, é permitido. Isso não autoriza criar novas abstrações genéricas.

## Converter com toDomain e fromDomain no próprio tipo de borda

**Não criar classes ou componentes Mapper.** Colocar as conversões nas `data class` que representam requests, responses e registros de persistência de cada banco.

- `fun toDomain()`: método de instância que converte o objeto de borda para o domínio.
- `fun fromDomain(...)`: fábrica dentro de `companion object` que constrói o objeto de borda a partir do domínio.
- Implementar somente as direções necessárias; um request não precisa de uma fábrica de response artificial.
- Passar explicitamente o contexto necessário, como `bucket` ou `month`; não consultar banco ou relógio dentro da conversão.
- Conversões de objetos aninhados usam os métodos desses próprios tipos.

Usar `toDomain` e `fromDomain` em camelCase, sem criar interfaces genéricas `ToDomain<T>` ou `FromDomain<T>`.

Exemplo de request HTTP em `app/entrypoint/model`:

```kotlin
package com.db.databasecompare.entrypoint.model

data class CreatePaymentRequest(
    val paymentId: String,
    val sellerId: String,
    val amountMinor: Long,
    val currency: String,
    val status: String,
    val createdAt: String,
) {
    fun toDomain(): Payment = Payment(
        id = PaymentId.parse(paymentId),
        sellerId = SellerId(sellerId),
        amount = Money(amountMinor, currency),
        status = PaymentStatus.valueOf(status),
        createdAt = ContractInstant.parse(createdAt),
    )
}
```

Exemplo de item do DynamoDB Local em `app/gateway/dynamodb`:

```kotlin
package com.db.databasecompare.gateway.dynamodb

data class PaymentItem(
    val paymentId: String,
    val sellerBucket: String,
    val createdAtPaymentId: String,
    val amountMinor: Long,
) {
    companion object {
        fun fromDomain(payment: Payment, bucket: Int): PaymentItem = PaymentItem(
            paymentId = payment.id.value,
            sellerBucket = "${payment.sellerId.value}#$bucket",
            createdAtPaymentId = "${payment.createdAt.toContractString()}#${payment.sortKey}",
            amountMinor = payment.amount.minor,
        )
    }
}
```

O domínio nunca importa DTOs HTTP, registros de persistência, Jackson ou clientes do `app`. Conversões preservam precisão (centavos, milissegundos no offset UTC-3), nulabilidade e significado. Não truncar, preencher lacunas com zero ou descartar dados sem uma regra explícita.

## Criar gateways específicos por banco e operação

Criar adaptadores por banco e responsabilidade. Os métodos expressam operações específicas, como `saveOnce`, `findById` e `listPartition`, recebendo tipos do domínio e retornando tipos do domínio.

**Não expor um método genérico `execute(statement: String): List<Map<String, Any>>` nem um método com `<T>` e `Class<T>`.** O consumidor não escolhe consultas arbitrárias, consistência ou tipos de resposta; essas decisões ficam no adaptador e na configuração.

- Preparar statements e requisições reutilizáveis uma vez (prepared statements do Cassandra e do JDBC), não a cada chamada.
- Configurar pool, timeouts, consistência e retries do driver em `app/config`, de forma explícita e registrada. Não depender de padrões implícitos do driver.
- Limitar a concorrência do fan-out de Cassandra e DynamoDB Local e o número de itens por partição; nunca carregar todo o histórico de um seller em memória.
- Expor ao relatório o número de consultas internas, páginas e o tempo de merge, sem alterar o resultado da operação.
- Traduzir os erros conforme o contrato: condição não aplicada (LWT, `ConditionalCheckFailedException`, chave duplicada) não é o mesmo que falha de banco ou timeout com resultado desconhecido.

## Manter dados sensíveis fora do código

Nunca colocar senhas, chaves ou credenciais em código, exemplos, arquivos versionados, logs, respostas HTTP, relatórios ou evidências. Usar variáveis de ambiente e propriedades tipadas no `app`, mantendo `.env` fora do Git e do contexto de build.

Exemplo para `.env.example`, somente com placeholders:

```env
POSTGRES_PASSWORD=<DB_PASSWORD_FICTICIA>
MONGO_PASSWORD=<DB_PASSWORD_FICTICIA>
```

Validar a configuração sem revelar seu valor:

```kotlin
fun requireConfiguredPassword(password: String) {
    require(password.isNotBlank()) { "POSTGRES_PASSWORD não configurada" }
}
```

Seguir integralmente [logs.md](logs.md), incluindo sanitização de mensagens dos drivers, exclusão de health checks e registro de falhas.

## Verificação

Ao implementar esses padrões, verificar os limites de tamanho, a coesão das responsabilidades, os contratos por interface, a necessidade de generics, as conversões locais, a equivalência entre os quatro adaptadores e a ausência de diferenças de configuração não registradas. Mudanças de comportamento exigem testes significativos na camada adequada, conforme o `AGENTS.md`.

Para alterações somente nesta documentação, conferir exemplos, conteúdo, caminhos, links e `git diff --check`. Não afirmar que trechos ilustrativos foram compilados quando a validação foi apenas documental.

## Referências

- [Kotlin: interfaces](https://kotlinlang.org/docs/interfaces.html).
- [Kotlin: data classes e membros gerados](https://kotlinlang.org/docs/data-classes.html).
