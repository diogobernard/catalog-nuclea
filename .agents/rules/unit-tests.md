# Regras para testes unitários em Java

## Escopo

Aplicar ao criar, revisar ou alterar testes unitários Java de modelos, métodos, serviços e casos de uso. Seguir também `java.md`, `gradle.md` ou `maven.md` (conforme a ferramenta de build) e `folder-structure.md`.

Os exemplos são ilustrativos e usam o pacote deste projeto. Os tipos do primeiro exemplo e as fixtures são reutilizados nos testes seguintes; adaptar nomes e contratos ao código real.

## Organização e ferramentas

- Usar JUnit Jupiter para organizar e executar testes e suas asserções (`org.junit.jupiter.api.Assertions`), respeitando as versões gerenciadas pelo projeto.
- Manter testes em `src/test/java`, espelhando o pacote de produção. Na estrutura modular definida em `folder-structure.md`, testar casos de uso e modelos em `domain` e componentes de aplicação em `app`.
- Enquanto o build continuar com um único módulo, usar `src/test/java` na raiz; não criar módulos apenas para adicionar um teste.
- Nomear arquivos e classes como `<ClasseTestada>Test.java` e `<ClasseTestada>Test`. Preservar nomes existentes quando a alteração não exigir padronização.
- Declarar classes e métodos de teste sem modificador de acesso (visibilidade de pacote), como permite o JUnit Jupiter.
- Manter fixtures e provedores em código de teste; arquivos de apoio ficam em `src/test/resources` do respectivo módulo.
- Preferir as ferramentas já adotadas. Mockito é a biblioteca de mocks deste projeto; não misturar bibliotecas de mocks no mesmo teste nem adicionar dependências sem necessidade.
- Não copiar versões antigas dos artigos. Conferir compatibilidade com o JDK 25, o Gradle e o gerenciamento de dependências do Spring Boot; Mockito e JaCoCo precisam suportar class files do Java 25.

Conferir o que o build de cada módulo declara antes de usar uma biblioteca: JUnit Jupiter (o artefato `junit-jupiter` já inclui `junit-jupiter-params`), Mockito e os starters de teste Spring precisam estar declarados no módulo que contém os testes.

Exemplo de configuração para um módulo sem Spring, como o `domain`, que precisa importar o BOM do JUnit. No `app`, o BOM do Spring Boot e `spring-boot-starter-test` já fornecem JUnit Jupiter, Mockito e AssertJ:

```kotlin
// build.gradle.kts do módulo que contém os testes.
dependencies {
    testImplementation(platform("org.junit:junit-bom:<versao-validada>"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
```

No Java 25, o Mockito precisa ser configurado como agente Java na tarefa de teste, conforme a [documentação do Mockito](https://site.mockito.org/), em vez de depender do carregamento dinâmico de agentes, que o JDK sinaliza com avisos.

Para exibir nomes de testes como frases nos relatórios, configurar em `src/test/resources/junit-platform.properties` de cada módulo:

```properties
junit.jupiter.displayname.generator.default = \
    org.junit.jupiter.api.DisplayNameGenerator$ReplaceUnderscores
```

## Limites do teste unitário

- Instanciar a classe testada diretamente pelo construtor. Usar dependências reais simples, fakes ou mocks locais para isolar fronteiras externas.
- Não carregar contexto Spring com `@SpringBootTest` nem usar `@Autowired` para montar um teste unitário.
- Banco de dados real (MongoDB, Cassandra, DynamoDB Local, PostgreSQL), servidor HTTP e Testcontainers pertencem a testes de integração. Os adaptadores de banco têm seu contrato comprovado em `app:integrationTest`, não por mocks do driver.
- `@WebMvcTest`, `@DataMongoTest` e `@JdbcTest` carregam partes do contexto e verificam integração com o framework; não classificá-los como testes unitários puros.
- Uma chamada direta a um controller não comprova roteamento HTTP, serialização, Bean Validation ou transações.
- Testes unitários não medem desempenho. Não usar tempo de execução de teste unitário como evidência de benchmark.

Um teste de carregamento de contexto (`contextLoads`) não substitui a cobertura unitária de comportamento.

## Cenários e legibilidade

- Nomear métodos em português, em `snake_case` e sem acentos, descrevendo cenário e resultado, como `retorna_pagamento_quando_o_identificador_existe`. O gerador `ReplaceUnderscores` exibe esse nome como frase nos relatórios; não duplicar a descrição em `@DisplayName`.
- Organizar cada teste em preparação, ação e verificação (Arrange, Act, Assert ou Given, When, Then). Usar linhas em branco; comentários só quando ajudarem a leitura.
- Manter um comportamento por teste. Várias asserções são adequadas quando descrevem o mesmo resultado.
- Verificar saída, estado observável ou efeito externo relevante. Não testar métodos privados por reflexão nem espelhar o algoritmo de produção no cálculo do resultado esperado.
- Cobrir caminho de sucesso, ausência de dados, entradas inválidas, limites e falhas de dependências quando fizerem parte do contrato.
- Priorizar no `domain` as regras que precisam ser idênticas entre bancos: `from` inclusivo e `to` exclusivo, fronteiras de mês no offset UTC-3, empate de `createdAt` pela chave normalizada de UUID, merge de buckets com resultados vazios ou desiguais, cursor incompatível, `limit` 1/100/101 e hash estável de bucket com valores de referência fixos.
- Testar `null` somente em contratos anuláveis; não fabricar entradas impossíveis apenas para exercitar uma linha.
- Não criar testes que apenas comprovem acessores, métodos gerados de `record` (`equals`, `hashCode`, `toString`), construtores triviais ou o próprio comportamento de um mock.
- Ao corrigir um defeito, adicionar um cenário que reproduza a regressão e diferencie o comportamento incorreto do esperado.

## Cobertura obrigatória

- Exigir **100% de cobertura de linhas e de ramificações (branches)** do código de produção mantido pelo projeto em `domain` e `app`. No `domain`, a cobertura vem de testes unitários; no `app`, considera testes unitários e de integração, pois os adaptadores de banco só são comprovados contra o banco real. Verificar cada módulo separadamente; a média entre módulos não substitui a meta individual.
- Cobrir todos os comportamentos e decisões com asserções significativas, incluindo sucesso, limites, validações, ausência de dados e falhas previstas no contrato. Executar uma linha sem verificar seu resultado não comprova a qualidade do teste.
- Excluir da medição apenas código gerado automaticamente, com exclusões explícitas e justificadas. Não excluir código de produção escrito manualmente nem reduzir a meta para alcançar o percentual.
- Usar relatórios de cobertura para identificar linhas e ramificações sem proteção. Não criar testes artificiais, testar detalhes privados ou fabricar estados impossíveis apenas para atingir 100%.
- Comprovar a meta por relatório da ferramenta de cobertura configurada no build, registrando os percentuais de linhas e ramificações por módulo. Uma suíte passando, um teste de contexto ou a contagem de testes não comprova 100% de cobertura.

O build atual ainda não configura uma ferramenta de cobertura; a opção prevista é o [plugin JaCoCo do Gradle](https://docs.gradle.org/current/userguide/jacoco_plugin.html) (`jacocoTestReport` e `jacocoTestCoverageVerification`). A exigência de 100% permanece; enquanto não houver medição, registrar essa limitação e não declarar a meta atingida. Configurar a ferramenta exige verificar compatibilidade com as versões do projeto e validar as alterações de build.

## Exemplo sem mocks: caso de uso e fake

Código de produção ilustrativo. Distribuir os tipos entre `domain/model`, `domain/gateway`, `domain/exception` e `domain/usecase`, um tipo público por arquivo, mantendo seus pacotes e imports correspondentes.

```java
package com.db.databasecompare.usecase.payment;

public record Payment(String id, String sellerId, long amountMinor) {
}

public interface SavePaymentGateway {
    Optional<Payment> findById(String id);

    void insert(Payment payment);
}

public class PaymentConflictException extends RuntimeException {
    private final String id;

    public PaymentConflictException(String id) {
        super("O pagamento " + id + " já existe com conteúdo diferente");
        this.id = id;
    }

    public String id() {
        return id;
    }
}

public final class SavePaymentUseCase {
    private final SavePaymentGateway gateway;

    public SavePaymentUseCase(SavePaymentGateway gateway) {
        this.gateway = gateway;
    }

    public boolean execute(Payment payment) {
        Optional<Payment> existing = gateway.findById(payment.id());
        if (existing.isEmpty()) {
            gateway.insert(payment);
            return true;
        }
        if (!existing.get().equals(payment)) {
            throw new PaymentConflictException(payment.id());
        }
        return false;
    }
}
```

O exemplo é sequencial para ilustrar o teste; o caso de uso real delega a atomicidade ao gateway (`saveOnce`), conforme [clean-architecture.md](clean-architecture.md).

Teste com fake em memória. Comparar o pagamento inteiro verifica seu contrato de valor; testar a exceção verifica o conflito de `paymentId`.

```java
package com.db.databasecompare.usecase.payment;

import static com.db.databasecompare.usecase.payment.PaymentFixtures.aPayment;
import static com.db.databasecompare.usecase.payment.PaymentFixtures.aPaymentWithAmount;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SavePaymentUseCaseTest {
    @Test
    void nao_grava_novamente_pagamento_identico() {
        Payment existente = aPayment();
        var useCase = new SavePaymentUseCase(new SavePaymentGatewayFake(existente));

        boolean criado = useCase.execute(aPayment());

        assertFalse(criado);
    }

    @Test
    void informa_conflito_quando_o_mesmo_identificador_tem_outro_conteudo() {
        Payment existente = aPayment();
        var useCase = new SavePaymentUseCase(new SavePaymentGatewayFake(existente));

        var erro = assertThrows(
            PaymentConflictException.class,
            () -> useCase.execute(aPaymentWithAmount(999L)));

        assertEquals(existente.id(), erro.id());
    }

    private static final class SavePaymentGatewayFake implements SavePaymentGateway {
        private final Map<String, Payment> payments = new HashMap<>();

        SavePaymentGatewayFake(Payment existente) {
            payments.put(existente.id(), existente);
        }

        @Override
        public Optional<Payment> findById(String id) {
            return Optional.ofNullable(payments.get(id));
        }

        @Override
        public void insert(Payment payment) {
            payments.put(payment.id(), payment);
        }
    }
}
```

## Asserções, fixtures e ciclo de vida

- Usar `assertEquals(esperado, resultado)` na ordem correta. Preferir asserções específicas como `assertNull`, `assertNotNull`, `assertTrue` e `assertThrows(Tipo.class, ...)` a verificações genéricas que dificultem o diagnóstico. Usar `assertAll` para agrupar verificações do mesmo resultado.
- Comparar objetos por igualdade quando essa igualdade representar o contrato; comparar campos específicos quando a identidade ou outros campos não fizerem parte do cenário.
- Verificar tipo e dados relevantes de exceções. Exigir o texto exato da mensagem somente quando ele fizer parte do contrato.
- Usar métodos de fixture para objetos complexos, com variações nomeadas (`aPaymentWithAmount`) ou um builder de teste, destacando no teste apenas valores relevantes. Cada chamada deve criar objetos mutáveis novos, quando houver mutabilidade. Não adicionar ao código de produção métodos usados apenas por testes.
- Preservar o ciclo padrão `PER_METHOD` do JUnit: cada teste recebe uma nova instância. Inicializar dependências simples em campos `private final` ou dentro do método.
- Usar `@BeforeEach` quando existir preparação comum que precise ser refeita. Evitar fixtures extensas que escondam o cenário.
- Usar `@Nested` em classes internas não estáticas quando houver grupos de comportamentos que facilitem navegação e relatórios.
- Não alterar globalmente o ciclo para `PER_CLASS` apenas por conveniência. Quando esse ciclo for necessário, garantir a limpeza do estado e o isolamento entre métodos, considerando execução paralela.

Exemplo de fixture, reutilizando o tipo `Payment` definido acima. Valores fixos e sintéticos mantêm os testes determinísticos:

```java
package com.db.databasecompare.usecase.payment;

final class PaymentFixtures {
    static final String PAYMENT_ID = "018f58e4-7c61-7a7d-9f71-6f0661023e5b";

    private PaymentFixtures() {
    }

    static Payment aPayment() {
        return aPaymentWithAmount(10_590L);
    }

    static Payment aPaymentWithAmount(long amountMinor) {
        return new Payment(PAYMENT_ID, "seller-0001", amountMinor);
    }
}
```

## Testes parametrizados

- Parametrizar cenários com o mesmo comportamento e diferentes entradas; manter cenários com preparação distinta em testes separados.
- Usar `@ValueSource`, `@CsvSource` ou `@MethodSource` conforme a complexidade dos dados. Para contratos anuláveis, avaliar `@NullSource` e `@NullAndEmptySource`.
- Em `@MethodSource`, usar um método `static` que retorne `Stream<Arguments>` (ou outro fluxo de valores) com o ciclo padrão, ou uma configuração local de ciclo de vida devidamente justificada.
- Informar casos que expliquem a regra e seus limites; não gerar massas grandes de valores equivalentes apenas para aumentar a contagem de testes.

Exemplo, que requer `junit-jupiter-params` no classpath de teste. `PageLimit` é ilustrativo: aceita de 1 a 100.

```java
package com.db.databasecompare.model.listing;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PageLimitTest {
    @ParameterizedTest(name = "rejeita limite {0}")
    @ValueSource(ints = {0, -1, 101})
    void rejeita_limites_fora_da_faixa_do_contrato(int limit) {
        assertThrows(IllegalArgumentException.class, () -> new PageLimit(limit));
    }
}
```

## Mocks e verificação de efeitos

- Mockar fronteiras ou colaboradores quando isso tornar o cenário mais claro. Manter a classe testada real; modelos e coleções simples normalmente não precisam de mocks.
- Preferir injeção explícita pelo construtor à montagem automática que esconda as dependências. Não usar `@InjectMocks`; instanciar a classe testada com `new`.
- Com Mockito, usar `@ExtendWith(MockitoExtension.class)` e `@Mock`, `when(...).thenReturn(...)` ou `thenThrow(...)` e `verify`. A extensão usa stubs estritos por padrão e falha quando um stub não é utilizado.
- Definir apenas stubs necessários e preferir argumentos concretos quando forem relevantes. Usar `any()` quando o valor não importar ao cenário; ao usar um matcher, usar matchers (`eq(...)`) em todos os argumentos da chamada.
- Evitar `lenient()`, `Strictness.LENIENT` e `RETURNS_DEEP_STUBS` como padrão, pois respostas automáticas podem esconder preparação ausente.
- Verificar quantidade, ordem ou ausência de chamadas somente quando fizerem parte do comportamento, como impedir persistência após validação inválida.
- Não exigir `verifyNoMoreInteractions` ou verificar todas as chamadas por rotina; isso pode acoplar o teste a detalhes internos.
- Evitar `mockStatic`, `mockConstruction` e `spy` sem necessidade. Se forem indispensáveis, fechar o escopo com `try-with-resources` e avaliar interferência em execução paralela.

Exemplo com Mockito. A ausência de chamada representa a regra de não gravar quando o conteúdo conflita; a propagação representa a regra de não transformar falha de banco em sucesso:

```java
package com.db.databasecompare.usecase.payment;

import static com.db.databasecompare.usecase.payment.PaymentFixtures.PAYMENT_ID;
import static com.db.databasecompare.usecase.payment.PaymentFixtures.aPayment;
import static com.db.databasecompare.usecase.payment.PaymentFixtures.aPaymentWithAmount;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SavePaymentInteractionsTest {
    @Mock
    private SavePaymentGateway gateway;

    private SavePaymentUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new SavePaymentUseCase(gateway);
    }

    @Test
    void nao_grava_quando_o_identificador_existe_com_outro_conteudo() {
        when(gateway.findById(PAYMENT_ID)).thenReturn(Optional.of(aPaymentWithAmount(1L)));

        assertThrows(PaymentConflictException.class, () -> useCase.execute(aPayment()));

        verify(gateway, never()).insert(any());
    }

    @Test
    void propaga_falha_do_banco_sem_tratar_como_pagamento_novo() {
        var falha = new IllegalStateException("Banco indisponível");
        when(gateway.findById(PAYMENT_ID)).thenThrow(falha);

        var erro = assertThrows(IllegalStateException.class, () -> useCase.execute(aPayment()));

        assertSame(falha, erro);
    }
}
```

## Determinismo e código assíncrono

- Não depender de rede, banco, horário real, ordem de execução ou variáveis de ambiente para um teste unitário. `createdAt` vem de fixtures fixas, como no dataset determinístico.
- Injetar `Clock` para decisões de tempo e usar `Clock.fixed` nos testes. Injetar geradores de identificadores ou aleatoriedade quando afetarem a regra; o gerador de datasets recebe a seed explicitamente e é testado pela reprodutibilidade do manifesto e do hash.
- Evitar `Thread.sleep` e esperas arbitrárias. Se o filesystem fizer parte da unidade, usar diretórios temporários isolados, como `@TempDir`.
- Código concorrente, como o fan-out com `ExecutorService`, threads virtuais ou `CompletableFuture`, recebe o `Executor` por injeção. No teste unitário, usar um executor síncrono (`Runnable::run`) ou controlado, para que a execução seja determinística.
- Aguardar resultados assíncronos com timeout explícito, como `get(timeout, unit)`, nunca com esperas fixas.
- Não usar APIs em preview, como Structured Concurrency no JDK 25, nem introduzir concorrência ou Reactor apenas para testar código síncrono. Bibliotecas adicionais só se aplicam ao código que já usa esses modelos.

Exemplo independente de código assíncrono com executor injetado, em dois arquivos:

```java
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

final class PrepararMensagem {
    private final Executor executor;

    PrepararMensagem(Executor executor) {
        this.executor = executor;
    }

    CompletableFuture<String> executar(String nome) {
        return CompletableFuture.supplyAsync(() -> "Olá, " + nome, executor);
    }
}
```

```java
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PrepararMensagemTest {
    @Test
    void prepara_mensagem_com_executor_sincrono() {
        var servico = new PrepararMensagem(Runnable::run);

        String resultado = servico.executar("Ana").join();

        assertEquals("Olá, Ana", resultado);
    }
}
```

O executor `Runnable::run` executa a tarefa na própria thread do teste; nenhuma thread real ou espera é necessária.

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

- [JUnit: asserções](https://docs.junit.org/current/writing-tests/assertions.html).
- [JUnit: nomes de exibição e geradores](https://docs.junit.org/current/writing-tests/display-names.html).
- [JUnit: ciclo de vida](https://docs.junit.org/current/writing-tests/test-instance-lifecycle.html).
- [JUnit: testes parametrizados](https://docs.junit.org/current/writing-tests/parameterized-classes-and-tests.html).
- [Mockito](https://site.mockito.org/).
- [JDK 25: `Clock`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/time/Clock.html) e [`CompletableFuture`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/CompletableFuture.html).
- [Testes de aplicações Spring Boot](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html).

Leitura complementar indicada pelo usuário:

- [Smita Kothari: testes unitários em Spring Boot](https://medium.com/@smita.s.kothari/unit-testing-in-spring-boot-best-practices-with-sample-code-e483eaa4cc19).
