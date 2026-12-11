# Clean Architecture

## Escopo e referências

Aplicar ao criar, alterar e revisar código dos módulos `app` e `domain`. Preservar o pacote-base `com.db.databasecompare`, a estrutura implementada e os requisitos da [especificação](../../docs/plano_benchmark_bancos.md), do PRD e da TechSpec.

Esta rule sintetiza princípios pesquisados nas fontes originais e define sua aplicação neste repositório. As decisões sobre pacotes, interfaces, conversões e testes seguem também [code-standards.md](code-standards.md), [folder-structure.md](folder-structure.md), [java.md](java.md), [unit-tests.md](unit-tests.md), [e2e-tests.md](e2e-tests.md) e [spring-rest-docs.md](spring-rest-docs.md). Para os caminhos atuais, consultar [AGENTS.md](../../AGENTS.md).

Os exemplos Java são ilustrativos, com tipos e operações do benchmark. Cada bloco representa um arquivo ou trecho da camada indicada; não exige criar novas classes na aplicação. Imports e membros sem relação com o exemplo podem estar omitidos.

Neste projeto, a arquitetura também protege a **comparabilidade** do benchmark: as regras de contrato (validação, período, ordenação, cursor, merge, bucket) vivem uma única vez no `domain`, e cada banco difere apenas no adaptador. Uma regra duplicada ou divergente entre adaptadores invalida a comparação.

## 1. Direcionar dependências para as regras de negócio

Dependências de código apontam para o núcleo: regras internas não conhecem mecanismos externos. O fluxo de execução pode sair do núcleo por interfaces implementadas na infraestrutura. Esse é o princípio central da [regra de dependência de Robert C. Martin](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html).

Neste projeto:

- Manter somente `app → domain` como dependência entre módulos.
- Não importar classes de `app`, Spring, drivers de MongoDB/Cassandra, SDK da AWS, JDBC, HTTP ou Jackson em `domain`.
- Não retornar tipos de infraestrutura (`Document`, `Row`, `AttributeValue`, `ResultSet`) em contratos do domínio.
- Manter a direção também dentro de `domain`: modelos e regras gerais não dependem de casos de uso específicos.
- Verificar imports, assinaturas e dependências declaradas no build (Gradle, conforme `gradle.md`, ou Maven, conforme `maven.md`); a localização de um arquivo, sozinha, não garante isolamento.

```text
Dependências de código:
controller (app) ─────────────────→ contrato de caso de uso (domain)
caso de uso (domain) ─────────────→ contrato de gateway (domain)
gateway Mongo/Cassandra/... (app) → contrato de gateway (domain)

Execução:
controller → caso de uso → gateway do banco injetado → driver → banco
```

Evitar no `domain`:

```java
import com.mongodb.client.MongoCollection;
import org.bson.Document;

public final class FindPaymentUseCase {
    private final MongoCollection<Document> collection;

    public FindPaymentUseCase(MongoCollection<Document> collection) {
        this.collection = collection;
    }
}
```

O caso de uso deve receber `FindPaymentGateway`, definido no próprio `domain`.

## 2. Separar responsabilidades das camadas

Clean Architecture distingue regras gerais, casos de uso, adaptação de interfaces e mecanismos externos. A [descrição original das camadas](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html) não exige quatro módulos físicos. A aplicação local é:

| Responsabilidade | Local neste projeto | Exemplo |
| --- | --- | --- |
| Modelos, invariantes e políticas de negócio | `domain/model`, `domain/exception` | `Payment`, `Period`, `PaymentSortKey`, `BucketPolicy` |
| Coordenação de uma operação do produto | `domain/usecase` | `SavePaymentUseCase`, `ListPaymentsUseCase` |
| Contratos de interação com o núcleo | `domain/usecase`, `domain/gateway` | `ListPayments`, `ListPaymentsGateway` |
| Tradução de HTTP e dados persistidos | `app/entrypoint`, `app/gateway/<banco>` | Controllers, `CassandraPaymentGateway`, registros de cada banco |
| Frameworks, clientes de banco e composição | `app/config` | Beans Spring, `CqlSession`, `DynamoDbClient`, `MongoClient`, `DataSource` |

Os caminhos Java da tabela são relativos a `src/main/java/com/db/databasecompare` do módulo indicado. Um adaptador pode usar o framework necessário à sua função; o isolamento obrigatório protege o `domain`.

Uma entidade de negócio não é um registro de persistência. `Payment` representa o conceito; o documento Mongo, a linha Cassandra, o item DynamoDB e a linha PostgreSQL são formas de armazená-lo.

O módulo `domain` é o núcleo e contém duas camadas: a de **domínio** (`model`, `exception`, `gateway`, `usecase/validations`) e a de **aplicação** (`usecase/<funcionalidade>`), conforme [folder-structure.md](folder-structure.md).

## 3. Manter invariantes no domínio e coordenação nos casos de uso

A arquitetura deve comunicar e sustentar as operações do produto, conforme [Screaming Architecture](https://blog.cleancoder.com/uncle-bob/2011/09/30/Screaming-Architecture.html).

- Validar invariantes no modelo responsável, para protegê-las em qualquer entrada: `amountMinor` inteiro positivo, `currency` ISO, `createdAt` no offset fixo UTC-3 com milissegundos, período com `from < to`, `limit` entre 1 e 100.
- Manter no domínio as regras que precisam ser idênticas entre bancos: decomposição do período em meses no offset UTC-3, `bucket = hash_estavel(paymentId) mod N`, chave normalizada de UUID, ordem `createdAt DESC, paymentId DESC`, merge ordenado de páginas parciais e conteúdo lógico do cursor.
- Usar casos de uso para coordenar gateways e regras; não concentrar regras em controllers ou gateways.
- O gateway executa a consulta de cada partição/bucket e devolve resultados parciais já ordenados; o merge e o corte em `limit` são feitos pela política do domínio.

Exemplo de objeto do domínio com invariantes, em `domain/model/listing`:

```java
public record Period(Instant from, Instant to) {
    public Period {
        Objects.requireNonNull(from, "O início do período é obrigatório");
        Objects.requireNonNull(to, "O fim do período é obrigatório");
        if (!from.isBefore(to)) {
            throw new IllegalArgumentException("O início do período deve ser anterior ao fim");
        }
    }

    public boolean contains(Instant instant) {
        return !instant.isBefore(from) && instant.isBefore(to);
    }
}
```

Esse modelo continua válido quando criado por um teste, um controller ou o gerador de datasets. Uma anotação de validação HTTP não deve ser sua única proteção.

## 4. Definir portas pelo que o caso de uso precisa

Uma porta descreve uma interação da aplicação; adaptadores realizam essa interação para uma tecnologia. Esse princípio vem de [Ports & Adapters, de Alistair Cockburn](https://alistair.cockburn.us/hexagonal-architecture).

Neste projeto, definir contratos de entrada em `domain/usecase` e contratos de saída em `domain/gateway`. Receber dependências de comportamento por interface, conforme `code-standards.md`.

Exemplo de porta de entrada, em `domain/usecase/payment/FindPayment.java`:

```java
public interface FindPayment {
    Optional<Payment> execute(PaymentId paymentId);
}
```

Exemplo de porta de saída, em `domain/gateway/FindPaymentGateway.java`:

```java
public interface FindPaymentGateway {
    Optional<Payment> findById(PaymentId paymentId);
}
```

Exemplo de coordenação, em `domain/usecase/payment/FindPaymentUseCase.java`:

```java
public final class FindPaymentUseCase implements FindPayment {
    private final FindPaymentGateway payments;

    public FindPaymentUseCase(FindPaymentGateway payments) {
        this.payments = payments;
    }

    @Override
    public Optional<Payment> execute(PaymentId paymentId) {
        return payments.findById(paymentId);
    }
}
```

Expressar operações e garantias necessárias, como `saveOnce` (grava se ausente; informa se já existe idêntico ou em conflito), em vez de copiar a API de um driver. Não expor `MongoCollection`, `CqlSession`, `QueryRequest`, SQL ou caminhos HTTP nas portas do domínio. Não criar gateways genéricos com `Object` ou métodos `<T>` para os quatro bancos.

Os quatro gateways implementam **as mesmas portas** com o mesmo contrato: mesma distinção entre ausência, conflito e falha, mesmo resultado para a mesma consulta. Proteger isso com testes de contrato compartilhados, conforme o princípio de Liskov em [code-standards.md](code-standards.md).

Manter a porta de entrada e a implementação do caso de uso no `domain`; implementar no `app` somente as portas de saída. Um caso de uso não chama outro caso de uso.

Responsabilidades transversais que alteram a semântica do contrato, como a regra de repetição de `paymentId` (`200` idêntico, `409` diferente), ficam em `domain/usecase`. Proteções técnicas, como timeouts e concorrência limitada do fan-out de Cassandra e DynamoDB Local, ficam em `app/config` e no adaptador. Não adicionar cache, retry ou outros decoradores ao caminho medido: a especificação os exclui do benchmark principal.

## 5. Converter dados nas fronteiras

Controllers traduzem entradas do protocolo para dados simples e devolvem respostas a partir do resultado do caso de uso. Essa separação é descrita em [Clean Architecture, de Robert C. Martin](https://blog.cleancoder.com/uncle-bob/2011/11/22/Clean-Architecture.html).

Neste repositório, colocar `toDomain` e `fromDomain` no próprio tipo de borda, conforme `code-standards.md`. O domínio não fornece métodos que importam DTOs HTTP ou registros de persistência.

Exemplo de resposta em `app/entrypoint/model/PaymentResponse.java`:

```java
public record PaymentResponse(
        String paymentId,
        String sellerId,
        long amountMinor,
        String currency,
        String status,
        String createdAt) {

    public static PaymentResponse fromDomain(Payment payment) {
        return new PaymentResponse(
            payment.id().value(),
            payment.sellerId().value(),
            payment.amount().minor(),
            payment.amount().currency(),
            payment.status().name(),
            payment.createdAt().toContractString());
    }
}
```

Exemplo de conversão na leitura persistida, como trecho do gateway do MongoDB. `first()` retorna `null` quando não há documento:

```java
@Override
public Optional<Payment> findById(PaymentId paymentId) {
    return Optional.ofNullable(collection.find(eq("_id", paymentId.value())).first())
        .map(document -> MongoPaymentDocument.fromBson(document).toDomain());
}
```

O gateway retorna `Optional<Payment>`, sem deixar tipos do driver escaparem para o domínio. Conversões preservam identidade, precisão (centavos, milissegundos), nulabilidade e significado; não fazem consultas adicionais nem leituras implícitas do relógio.

## 6. Manter controllers restritos ao protocolo

No `app/entrypoint`, validar formato de parâmetros e corpo HTTP; delegar a operação ao contrato do caso de uso e converter o resultado. Não executar consultas, calcular buckets ou fazer merge no controller.

Exemplo de trecho do GET por ID; `findPayment` é uma dependência do tipo `FindPayment` composta com o gateway do MongoDB:

```java
@GetMapping("/{paymentId}")
public ResponseEntity<PaymentResponse> findById(@PathVariable String paymentId) {
    return findPayment.execute(PaymentId.parse(paymentId))
        .map(PaymentResponse::fromDomain)
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.notFound().build());
}
```

Os controllers dos quatro bancos são equivalentes e diferem somente na implementação composta; mudanças de protocolo se aplicam aos quatro.

Controllers e DTOs não recebem anotações do Swagger/OpenAPI. A documentação do contrato HTTP é gerada por testes com Spring REST Docs, conforme [spring-rest-docs.md](spring-rest-docs.md).

Definir respostas de sucesso no controller e traduzir falhas para status HTTP em `app/entrypoint/handlers`, com o mesmo handler para todos os bancos. Exceções do domínio expressam o motivo da falha sem depender de `HttpStatus`. Falhas de banco preservam a causa e são registradas conforme [logs.md](logs.md); nunca são convertidas em `404` ou lista vazia.

## 7. Compor dependências na borda da aplicação

Separar configuração de serviços de seu uso e receber dependências pelo construtor. A fundamentação está em [Dependency Injection, de Martin Fowler](https://martinfowler.com/articles/injection.html).

Configurar beans, clientes de banco, pools, timeouts e consistência em `app/config`. Instanciar o caso de uso nessa borda, uma vez por banco, expondo seu contrato:

```java
@Configuration
class MongoPaymentsConfiguration {
    @Bean
    FindPayment mongoFindPayment(MongoPaymentGateway payments) {
        return new FindPaymentUseCase(payments);
    }
}
```

Não usar `ApplicationContext`, busca global de serviços ou criação de clientes de banco dentro dos casos de uso ou por requisição. Quando uma regra depender da hora, receber `Clock` pela composição; `createdAt` vem sempre do dataset e nunca do relógio do servidor.

## 8. Isolar mecanismos e preservar garantias do produto

Manter Spring, drivers, SDK, JDBC, Jackson e scripts de schema no `app` e em `infra/`. Mudanças neles devem ficar no escopo solicitado e registradas, pois alteram a configuração comparada.

Definir a garantia de negócio no contrato e implementá-la no adaptador responsável:

| Garantia do contrato | Responsabilidade do domínio | Mecanismo no `app` |
| --- | --- | --- |
| Um pagamento por `paymentId`, mesmo sob concorrência | Solicitar gravação atômica por `saveOnce` e comparar conteúdo | `_id` no MongoDB, LWT no Cassandra, `attribute_not_exists` no DynamoDB Local, PK/locator na transação do PostgreSQL |
| `201` só após as gravações exigidas | Tratar o resultado do gateway como confirmação | LWT na tabela principal `payments` do Cassandra (projeção de listagem fora do POST), locator do PostgreSQL |
| Listagem ordenada e paginada idêntica | Período, ordem, merge, cursor | Consultas por partição/bucket/partição mensal com limite |
| Erros compreensíveis | Expressar motivos do negócio | Sanitização, logs e tradução HTTP |

Não trocar a gravação atômica por uma sequência de consulta e inserção sem proteção no banco. Não usar batch entre partições do Cassandra como transação geral. Não mover controle transacional para o `domain`; manter o mecanismo no adaptador, com uma operação de gateway que cumpra a garantia.

## 9. Testar regras sem depender da infraestrutura

A substituição de adaptadores permite testar a aplicação isoladamente, conforme [Ports & Adapters](https://alistair.cockburn.us/hexagonal-architecture). Aplicar as suítes:

- `domain`: modelos, período, cursor, merge, hash de bucket e casos de uso com gateways simulados, sem Spring nem Docker.
- `app:test`: conversões e comportamentos locais dos adaptadores.
- `app:integrationTest`: contrato de cada gateway contra o banco real por Testcontainers, incluindo unicidade, concorrência, falha parcial e reconciliação.
- `app:e2eTest`: jornadas HTTP dos 12 endpoints, conforme [e2e-tests.md](e2e-tests.md).

Exemplo de teste de limite de uma regra real em `domain/src/test/java/com/db/databasecompare/model/listing`:

```java
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class PeriodTest {
    private final Period period = new Period(
        Instant.parse("2026-10-01T00:00:00.000-03:00"),
        Instant.parse("2026-11-01T00:00:00.000-03:00"));

    @Test
    void inclui_o_instante_inicial() {
        assertTrue(period.contains(Instant.parse("2026-10-01T00:00:00.000-03:00")));
    }

    @Test
    void exclui_o_instante_final() {
        assertFalse(period.contains(Instant.parse("2026-11-01T00:00:00.000-03:00")));
    }
}
```

Proteger também empates de `createdAt`, fronteiras de mês, cursor incompatível, repetição idêntica e conflitante de `paymentId` e resultados parciais vazios de alguns buckets nas camadas adequadas. Conferir os comandos atuais em [AGENTS.md](../../AGENTS.md).

## 10. Organizar pelo negócio e manter abstrações específicas

Usar nomes como `payment` e `listing` para explicar as capacidades, seguindo [Screaming Architecture](https://blog.cleancoder.com/uncle-bob/2011/09/30/Screaming-Architecture.html), e `gateway/<banco>` para os adaptadores. Criar subpacotes em minúsculas, sem underscores.

Cada interface deve expressar uma responsabilidade e seu comportamento. Conforme as regras locais, usar interfaces para dependências de comportamento; modelos, DTOs e tipos de valor continuam concretos.

Não criar um módulo para cada círculo, classes `BaseGateway<T>`, gateways abstratos com "hooks" por banco ou componentes Mapper para copiar o desenho arquitetural. A semelhança entre os quatro adaptadores é garantida pelas portas comuns e pelos testes de contrato, não por herança.

Ao revisar uma alteração, verificar a direção das dependências, os tipos que cruzam fronteiras, a localização das regras, a equivalência entre os quatro adaptadores e os testes do comportamento afetado.

## Fontes primárias consultadas

Os textos abaixo fundamentam os princípios; exemplos e decisões locais foram adaptados ao projeto.

- Robert C. Martin — [The Clean Architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html), 13/08/2012: regra de dependência e responsabilidades das camadas.
- Robert C. Martin — [Clean Architecture](https://blog.cleancoder.com/uncle-bob/2011/11/22/Clean-Architecture.html), 22/11/2011: separação entre protocolo e regras de negócio.
- Robert C. Martin — [Screaming Architecture](https://blog.cleancoder.com/uncle-bob/2011/09/30/Screaming-Architecture.html), 30/09/2011: arquitetura orientada às capacidades e aos casos de uso.
- Alistair Cockburn — [Hexagonal Architecture / Ports & Adapters](https://alistair.cockburn.us/hexagonal-architecture), artigo original de 2005: portas, adaptadores e execução isolada.
- Martin Fowler — [Inversion of Control Containers and the Dependency Injection pattern](https://martinfowler.com/articles/injection.html), 23/01/2004: injeção e separação entre configuração e uso.
