# Regras para testes unitários em Kotlin

## Escopo

Aplicar ao criar, revisar ou alterar testes unitários Kotlin de modelos, funções, serviços e casos de uso. Seguir também `kotlin.md`, `gradle.md` e `folder-structure.md`.

Os exemplos são ilustrativos e usam o pacote deste projeto. Os tipos do primeiro exemplo são reutilizados nos testes seguintes; adaptar nomes e contratos ao código real.

## Organização e ferramentas

- Usar JUnit Jupiter para organizar e executar testes e `kotlin.test` para asserções, respeitando as versões gerenciadas pelo projeto.
- Manter testes em `src/test/kotlin`, espelhando o pacote de produção. Na estrutura modular definida em `folder-structure.md`, testar casos de uso e modelos em `domain` e componentes de aplicação em `app`.
- Enquanto o build continuar com um único módulo, usar `src/test/kotlin` na raiz; não criar módulos apenas para adicionar um teste.
- Nomear arquivos e classes como `<ClasseTestada>Test.kt` e `<ClasseTestada>Test`. Preservar nomes existentes quando a alteração não exigir padronização.
- Manter fixtures e provedores em código de teste; arquivos de apoio ficam em `src/test/resources` do respectivo módulo.
- Preferir as ferramentas já adotadas. MockK é uma opção adequada para Kotlin, mas não misturar bibliotecas de mocks no mesmo teste nem adicionar dependências sem necessidade.
- Não copiar versões antigas dos artigos. Conferir compatibilidade com Kotlin, JDK, Gradle e o gerenciamento de dependências do Spring Boot.

O build atual declara apenas `testImplementation(kotlin("test"))` e `useJUnitPlatform()`. Ainda não declara starters de teste Spring, `junit-jupiter-params`, MockK nem `kotlinx-coroutines-test`; exemplos que os utilizam exigem essas dependências.

Exemplo de configuração para um módulo que precise dessas tarefas e dependências, usando o gerenciamento de versões existente:

```kotlin
// build.gradle.kts do módulo que contém os testes.
dependencies {
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
```

Garantir também que o engine Jupiter esteja no runtime de teste. No `app`, os starters de teste Spring fornecem suporte; no `domain`, que não depende de Spring, verificar e declarar as dependências Jupiter necessárias. Testes parametrizados precisam de `junit-jupiter-params`. MockK e testes de coroutines devem ter versões explicitamente gerenciadas antes de serem usados.

## Limites do teste unitário

- Instanciar a classe testada diretamente pelo construtor. Usar dependências reais simples, fakes ou mocks locais para isolar fronteiras externas.
- Não carregar contexto Spring com `@SpringBootTest` nem usar `@Autowired` para montar um teste unitário.
- Banco de dados real (MongoDB, Cassandra, DynamoDB Local, PostgreSQL), servidor HTTP e Testcontainers pertencem a testes de integração. Os adaptadores de banco têm seu contrato comprovado em `app:integrationTest`, não por mocks do driver.
- `@WebMvcTest`, `@DataMongoTest` e `@JdbcTest` carregam partes do contexto e verificam integração com o framework; não classificá-los como testes unitários puros.
- Uma chamada direta a um controller não comprova roteamento HTTP, serialização, Bean Validation ou transações.
- Testes unitários não medem desempenho. Não usar tempo de execução de teste unitário como evidência de benchmark.

Um teste de carregamento de contexto (`contextLoads`) não substitui a cobertura unitária de comportamento.

## Cenários e legibilidade

- Nomear métodos em português entre backticks, descrevendo cenário e resultado, como `retorna pagamento quando o identificador existe`.
- Organizar cada teste em preparação, ação e verificação (Arrange, Act, Assert ou Given, When, Then). Usar linhas em branco; comentários só quando ajudarem a leitura.
- Manter um comportamento por teste. Várias asserções são adequadas quando descrevem o mesmo resultado.
- Verificar saída, estado observável ou efeito externo relevante. Não testar métodos privados por reflexão nem espelhar o algoritmo de produção no cálculo do resultado esperado.
- Cobrir caminho de sucesso, ausência de dados, entradas inválidas, limites e falhas de dependências quando fizerem parte do contrato.
- Priorizar no `domain` as regras que precisam ser idênticas entre bancos: `from` inclusivo e `to` exclusivo, fronteiras de mês no offset UTC-3, empate de `createdAt` pela chave normalizada de UUID, merge de buckets com resultados vazios ou desiguais, cursor incompatível, `limit` 1/100/101 e hash estável de bucket com valores de referência fixos.
- Testar `null` somente em contratos anuláveis; não introduzir coerções ou `!!` apenas para fabricar entradas impossíveis.
- Não criar testes que apenas comprovem getters, código gerado de `data class`, construtores triviais ou o próprio comportamento de um mock.
- Ao corrigir um defeito, adicionar um cenário que reproduza a regressão e diferencie o comportamento incorreto do esperado.

## Cobertura obrigatória

- Exigir **100% de cobertura de linhas e de ramificações (branches)** do código de produção mantido pelo projeto em `domain` e `app`. No `domain`, a cobertura vem de testes unitários; no `app`, considera testes unitários e de integração, pois os adaptadores de banco só são comprovados contra o banco real. Verificar cada módulo separadamente; a média entre módulos não substitui a meta individual.
- Cobrir todos os comportamentos e decisões com asserções significativas, incluindo sucesso, limites, validações, ausência de dados e falhas previstas no contrato. Executar uma linha sem verificar seu resultado não comprova a qualidade do teste.
- Excluir da medição apenas código gerado automaticamente, com exclusões explícitas e justificadas. Não excluir código de produção escrito manualmente nem reduzir a meta para alcançar o percentual.
- Usar relatórios de cobertura para identificar linhas e ramificações sem proteção. Não criar testes artificiais, testar detalhes privados ou fabricar estados impossíveis apenas para atingir 100%.
- Comprovar a meta por relatório da ferramenta de cobertura configurada no build, registrando os percentuais de linhas e ramificações por módulo. Uma suíte passando, um teste de contexto ou a contagem de testes não comprova 100% de cobertura.

O build atual ainda não configura uma ferramenta de cobertura; a opção prevista é o Kover (`koverVerify`), como no projeto de referência. A exigência de 100% permanece; enquanto não houver medição, registrar essa limitação e não declarar a meta atingida. Configurar a ferramenta exige verificar compatibilidade com as versões do projeto e validar as alterações de build.

## Exemplo sem mocks: caso de uso e fake

Código de produção ilustrativo. Distribuir os tipos entre `domain/model`, `domain/gateway`, `domain/exception` e `domain/usecase`, mantendo seus pacotes e imports correspondentes.

```kotlin
package com.db.databasecompare.usecase.payment

data class Payment(val id: String, val sellerId: String, val amountMinor: Long)

interface SavePaymentGateway {
    fun findById(id: String): Payment?
    fun insert(payment: Payment)
}

class PaymentConflictException(val id: String) :
    RuntimeException("O pagamento $id já existe com conteúdo diferente")

class SavePaymentUseCase(private val gateway: SavePaymentGateway) {
    fun execute(payment: Payment): Boolean {
        val existing = gateway.findById(payment.id) ?: return insert(payment)
        if (existing != payment) throw PaymentConflictException(payment.id)
        return false
    }

    private fun insert(payment: Payment): Boolean {
        gateway.insert(payment)
        return true
    }
}
```

O exemplo é sequencial para ilustrar o teste; o caso de uso real delega a atomicidade ao gateway (`saveOnce`), conforme [clean-architecture.md](clean-architecture.md).

Teste com fake em memória. Comparar o pagamento inteiro verifica seu contrato de valor; testar a exceção verifica o conflito de `paymentId`.

```kotlin
package com.db.databasecompare.usecase.payment

import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import org.junit.jupiter.api.Test

private class SavePaymentGatewayFake(
    private val payments: MutableMap<String, Payment> = mutableMapOf(),
) : SavePaymentGateway {
    override fun findById(id: String): Payment? = payments[id]

    override fun insert(payment: Payment) {
        payments[payment.id] = payment
    }
}

class SavePaymentUseCaseTest {
    @Test
    fun `nao grava novamente pagamento identico`() {
        val existente = aPayment()
        val useCase = SavePaymentUseCase(SavePaymentGatewayFake(mutableMapOf(existente.id to existente)))

        val criado = useCase.execute(aPayment())

        assertFalse(criado)
    }

    @Test
    fun `informa conflito quando o mesmo identificador tem outro conteudo`() {
        val existente = aPayment()
        val useCase = SavePaymentUseCase(SavePaymentGatewayFake(mutableMapOf(existente.id to existente)))

        val erro = assertFailsWith<PaymentConflictException> {
            useCase.execute(aPayment(amountMinor = 999L))
        }

        assertEquals(existente.id, erro.id)
    }
}
```

## Asserções, fixtures e ciclo de vida

- Usar `assertEquals(esperado, resultado)` na ordem correta. Preferir asserções específicas como `assertNull`, `assertNotNull`, `assertTrue` e `assertFailsWith<T>` a verificações genéricas que dificultem o diagnóstico.
- Comparar objetos por igualdade quando essa igualdade representar o contrato; comparar campos específicos quando a identidade ou outros campos não fizerem parte do cenário.
- Verificar tipo e dados relevantes de exceções. Exigir o texto exato da mensagem somente quando ele fizer parte do contrato.
- Usar funções de fixture com argumentos padrão para objetos complexos, destacando no teste apenas valores relevantes. Cada chamada deve criar objetos mutáveis novos, quando houver mutabilidade.
- Preservar o ciclo padrão `PER_METHOD` do JUnit: cada teste recebe uma nova instância. Inicializar dependências simples em propriedades `val` ou dentro do método.
- Usar `@BeforeEach` quando existir preparação comum que precise ser refeita. Evitar fixtures extensas que escondam o cenário.
- Usar `@Nested` com `inner class` quando houver grupos de comportamentos que facilitem navegação e relatórios.
- Não alterar globalmente o ciclo para `PER_CLASS` apenas por conveniência. Quando esse ciclo for necessário, garantir a limpeza do estado e o isolamento entre métodos, considerando execução paralela.

Exemplo de fixture, reutilizando o tipo `Payment` definido acima. Valores fixos e sintéticos mantêm os testes determinísticos:

```kotlin
private const val PAYMENT_ID = "018f58e4-7c61-7a7d-9f71-6f0661023e5b"

private fun aPayment(
    id: String = PAYMENT_ID,
    sellerId: String = "seller-0001",
    amountMinor: Long = 10_590L,
): Payment = Payment(id = id, sellerId = sellerId, amountMinor = amountMinor)
```

## Testes parametrizados

- Parametrizar cenários com o mesmo comportamento e diferentes entradas; manter cenários com preparação distinta em testes separados.
- Usar `@ValueSource`, `@CsvSource` ou `@MethodSource` conforme a complexidade dos dados. Para contratos anuláveis, avaliar `@NullSource` e `@NullAndEmptySource`.
- Em `@MethodSource`, usar fábrica estática via `companion object` e `@JvmStatic` com o ciclo padrão, ou uma configuração local de ciclo de vida devidamente justificada.
- Informar casos que expliquem a regra e seus limites; não gerar massas grandes de valores equivalentes apenas para aumentar a contagem de testes.

Exemplo, que requer `junit-jupiter-params` no classpath de teste. `PageLimit` é ilustrativo: aceita de 1 a 100.

```kotlin
package com.db.databasecompare.model.listing

import kotlin.test.assertFailsWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class PageLimitTest {
    @ParameterizedTest(name = "rejeita limite {0}")
    @ValueSource(ints = [0, -1, 101])
    fun `rejeita limites fora da faixa do contrato`(limit: Int) {
        assertFailsWith<IllegalArgumentException> {
            PageLimit(limit)
        }
    }
}
```

## Mocks e verificação de efeitos

- Mockar fronteiras ou colaboradores quando isso tornar o cenário mais claro. Manter a classe testada real; modelos e coleções simples normalmente não precisam de mocks.
- Preferir injeção explícita pelo construtor à montagem automática que esconda as dependências.
- Com MockK, usar `mockk`, `every` e `verify` para funções comuns; usar variantes `coEvery` e `coVerify` para funções suspensas.
- Definir apenas stubs necessários e preferir argumentos concretos quando forem relevantes. Usar `any()` quando o valor não importar ao cenário.
- Evitar `relaxed = true` como padrão, pois respostas automáticas podem esconder preparação ausente.
- Verificar quantidade, ordem ou ausência de chamadas somente quando fizerem parte do comportamento, como impedir persistência após validação inválida.
- Não exigir `confirmVerified` ou verificar todas as chamadas por rotina; isso pode acoplar o teste a detalhes internos.
- Evitar mocks globais, estáticos e spies sem necessidade. Se forem indispensáveis, restaurar o estado após o teste e avaliar interferência em execução paralela.

Exemplo com MockK, opcional até a biblioteca ser configurada. A ausência de chamada representa a regra de não gravar quando o conteúdo conflita; a propagação representa a regra de não transformar falha de banco em sucesso:

```kotlin
package com.db.databasecompare.usecase.payment

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.assertFailsWith
import kotlin.test.assertSame
import org.junit.jupiter.api.Test

class SavePaymentInteractionsTest {
    private val gateway = mockk<SavePaymentGateway>()
    private val useCase = SavePaymentUseCase(gateway)

    @Test
    fun `nao grava quando o identificador existe com outro conteudo`() {
        every { gateway.findById(PAYMENT_ID) } returns aPayment(amountMinor = 1L)

        assertFailsWith<PaymentConflictException> {
            useCase.execute(aPayment())
        }

        verify(exactly = 0) { gateway.insert(any()) }
    }

    @Test
    fun `propaga falha do banco sem tratar como pagamento novo`() {
        val falha = IllegalStateException("Banco indisponível")
        every { gateway.findById(PAYMENT_ID) } throws falha

        val erro = assertFailsWith<IllegalStateException> {
            useCase.execute(aPayment())
        }

        assertSame(falha, erro)
    }
}
```

## Determinismo e código assíncrono

- Não depender de rede, banco, horário real, ordem de execução ou variáveis de ambiente para um teste unitário. `createdAt` vem de fixtures fixas, como no dataset determinístico.
- Injetar `Clock` para decisões de tempo e usar `Clock.fixed` nos testes. Injetar geradores de identificadores ou aleatoriedade quando afetarem a regra; o gerador de datasets recebe a seed explicitamente e é testado pela reprodutibilidade do manifesto e do hash.
- Evitar `Thread.sleep` e esperas arbitrárias. Se o filesystem fizer parte da unidade, usar diretórios temporários isolados, como `@TempDir`.
- Para coroutines, usar `runTest` de `kotlinx-coroutines-test`; controlar dispatchers e compartilhar o scheduler de teste quando houver execução concorrente.
- Não supor que `runTest` controla dispatchers reais como `Dispatchers.IO`; injetar dispatchers apropriados no código que inicia trabalho assíncrono.
- Não introduzir coroutines ou Reactor apenas para testar código síncrono. Bibliotecas adicionais só se aplicam ao código que já usa esses modelos.

Exemplo independente de função suspensa com `runTest`, que requer `kotlinx-coroutines-test`:

```kotlin
import kotlin.test.assertEquals
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

private class PrepararMensagem {
    suspend fun executar(nome: String): String {
        delay(1_000)
        return "Olá, $nome"
    }
}

class PrepararMensagemTest {
    @Test
    fun `prepara mensagem apos espera simulada`() = runTest {
        val servico = PrepararMensagem()

        val resultado = servico.executar("Ana")

        assertEquals("Olá, Ana", resultado)
    }
}
```

O `delay` deste exemplo usa tempo virtual; o teste não precisa esperar um segundo real.

## Execução e revisão

- Executar os testes afetados pelo Wrapper. Após alterações que alcancem vários componentes, executar a suíte correspondente.
- Conferir a existência dos módulos antes de usar caminhos de tarefas. No build atual, o comando é `./gradlew test`; depois da modularização, usar `:domain:test` ou `:app:test`.
- Se houver seleção por tags para separar testes unitários e de integração, garantir que os comandos e o CI executem ambos os grupos adequadamente.
- Verificar a meta obrigatória de 100% de cobertura de linhas e ramificações conforme a seção “Cobertura obrigatória”; registrar lacunas e limitações de medição.
- Informar comandos executados, resultados e limitações. Não considerar ausência de testes descobertos como evidência de que a alteração foi validada.

```sh
# Build atual com um módulo: selecionar um teste que realmente exista.
./gradlew test --tests 'com.db.databasecompare.usecase.payment.SavePaymentUseCaseTest'

# Após os módulos app e domain existirem no build:
./gradlew :domain:test
./gradlew :app:test
```

Os testes ilustrados neste documento não são adicionados automaticamente ao projeto. Substituir o filtro pelo nome da classe efetivamente criada.

## Referências

Documentação oficial usada para validar as APIs e seu comportamento:

- [Kotlin e JUnit](https://kotlinlang.org/docs/jvm-test-using-junit.html).
- [JUnit: ciclo de vida](https://docs.junit.org/current/writing-tests/test-instance-lifecycle.html).
- [JUnit: testes parametrizados](https://docs.junit.org/current/writing-tests/parameterized-classes-and-tests.html).
- [MockK](https://mockk.io/).
- [Testes de coroutines](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-test/).
- [Testes de aplicações Spring Boot](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html).

Leituras complementares indicadas pelo usuário:

- [Kotlin Brasil: testes unitários](https://kotlin.dev.br/tutoriais/kotlin-testes-unitarios/).
- [Philipp Hauer: boas práticas de testes Kotlin](https://phauer.com/2018/best-practices-unit-testing-kotlin/). As recomendações de reutilizar instâncias e alterar globalmente o ciclo de vida não são adotadas como padrão neste projeto.
- [Smita Kothari: testes unitários em Spring Boot](https://medium.com/@smita.s.kothari/unit-testing-in-spring-boot-best-practices-with-sample-code-e483eaa4cc19).
