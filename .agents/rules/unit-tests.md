# Regras para testes unitários do backend

## Escopo

Aplicar ao criar, revisar ou alterar testes unitários Java do backend (`backend/`): modelos, políticas, validações e casos de uso do `domain` e comportamentos locais do `app`. Seguir também `java.md`, `maven.md` e `folder-structure.md`.

Os testes do frontend seguem [unit-tests-frontend.md](unit-tests-frontend.md); os testes E2E da API, [e2e-tests.md](e2e-tests.md).

Os exemplos são ilustrativos e usam o pacote deste projeto. Os tipos do primeiro exemplo e as fixtures são reutilizados nos testes seguintes; adaptar nomes e contratos ao código real.

## Organização e ferramentas

- Usar JUnit Jupiter para organizar e executar testes e suas asserções (`org.junit.jupiter.api.Assertions`), respeitando as versões gerenciadas pelo projeto.
- Manter os testes em `src/test/java` de cada módulo, espelhando o pacote de produção, conforme `folder-structure.md`: casos de uso, modelos, regras de domínio e normalização do dicionário em `backend/domain`; conversões e comportamentos locais de entradas e adaptadores em `backend/app`.
- Nomear arquivos e classes como `<ClasseTestada>Test.java` e `<ClasseTestada>Test`. Preservar nomes existentes quando a alteração não exigir padronização.
- Declarar classes e métodos de teste sem modificador de acesso (visibilidade de pacote), como permite o JUnit Jupiter.
- Manter fixtures e provedores em código de teste; arquivos de apoio ficam em `src/test/resources` do respectivo módulo.
- Preferir as ferramentas já adotadas. Mockito é a biblioteca de mocks deste projeto; não misturar bibliotecas de mocks no mesmo teste nem adicionar dependências sem necessidade.
- Não copiar versões antigas dos artigos. Conferir compatibilidade com o JDK 25, o Maven 3.10 e o gerenciamento de dependências do Spring Boot; Mockito e JaCoCo precisam suportar class files do Java 25.

Conferir o que o POM de cada módulo declara antes de usar uma biblioteca: JUnit Jupiter (o artefato `junit-jupiter` já inclui `junit-jupiter-params`), Mockito e os starters de teste Spring precisam estar declarados, com escopo `test`, no módulo que contém os testes.

Os dois módulos herdam do POM raiz, cujo parent é o `spring-boot-starter-parent`. Por isso o BOM do Spring Boot gerencia as versões de JUnit Jupiter e Mockito também no `domain`, sem levar o Spring para o módulo, e o Surefire do parent já executa a JUnit Platform. Exemplo para o `domain`; no `app`, o `spring-boot-starter-test` já fornece JUnit Jupiter, Mockito e AssertJ:

```xml
<!-- domain/pom.xml -->
<dependencies>
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.mockito</groupId>
        <artifactId>mockito-core</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.mockito</groupId>
        <artifactId>mockito-junit-jupiter</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

No Java 25, o Mockito precisa ser carregado como agente Java no Surefire e no Failsafe, conforme a [documentação do Mockito](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html), em vez de depender do carregamento dinâmico de agentes, que o JDK sinaliza com avisos. O goal `properties` do `maven-dependency-plugin` expõe o caminho do JAR na propriedade `org.mockito:mockito-core:jar`, e `@{argLine}` preserva o agente do JaCoCo, conforme a seção "Cobertura obrigatória":

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-dependency-plugin</artifactId>
    <executions>
        <execution>
            <goals>
                <goal>properties</goal>
            </goals>
        </execution>
    </executions>
</plugin>
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <configuration>
        <argLine>@{argLine} -javaagent:${org.mockito:mockito-core:jar}</argLine>
    </configuration>
</plugin>
```

- Aplicar o mesmo `argLine` ao `maven-failsafe-plugin`.
- Definir no POM raiz a propriedade `argLine` vazia, para que `@{argLine}` seja substituído mesmo quando o JaCoCo não executar.
- Não usar `-XX:+EnableDynamicAgentLoading` para silenciar o aviso do JDK no lugar do agente.

Para exibir nomes de testes como frases nos relatórios, configurar em `src/test/resources/junit-platform.properties` de cada módulo:

```properties
junit.jupiter.displayname.generator.default = \
    org.junit.jupiter.api.DisplayNameGenerator$ReplaceUnderscores
```

## Suítes do backend

| Suíte | Execução | Conteúdo |
| --- | --- | --- |
| Unidade do `domain` | Surefire, fase `test` | Modelos, invariantes, normalização do dicionário e casos de uso com gateways simulados, sem Spring nem Docker. |
| Unidade do `app` | Surefire, fase `test` | Conversões de DTOs e documentos, tradução de exceções e comportamentos locais dos adaptadores. |
| Integração do `app` | Failsafe, tag `integration` | Contrato do gateway MongoDB contra um MongoDB real por Testcontainers, incluindo índices únicos e consultas com `$elemMatch`, e testes de documentação da API, conforme [spring-rest-docs.md](spring-rest-docs.md). |
| E2E da API | Failsafe, tag `e2e` | Jornadas HTTP completas da API, conforme [e2e-tests.md](e2e-tests.md). |

Esta rule trata das duas primeiras suítes e dos limites que as separam das demais. A separação segue [maven.md](maven.md):

- Marcar com `@Tag("integration")` os testes que carregam contexto Spring (`@WebMvcTest`, `@DataMongoTest`, `@SpringBootTest`) ou sobem containers, e com `@Tag("e2e")` os E2E da API. Testes unitários não têm tag.
- O Surefire executa os testes unitários na fase `test` e exclui as duas tags (`<excludedGroups>integration,e2e</excludedGroups>`).
- O Failsafe executa os goals `integration-test` e `verify`, inclui `**/*IT.java` e `**/*Test.java` e seleciona as tags pela propriedade `it.groups`, cujo padrão é `integration,e2e`. Assim, `./mvnw verify` executa as quatro suítes.
- Os testes do gateway MongoDB usam o sufixo `IT` (`MongoSystemGatewayIT`), e os de documentação, `<Controller>DocumentationTest`. A tag, e não o nome, decide a suíte: uma classe `*IT` sem tag não roda em nenhuma delas, e uma classe `*Test` com contexto Spring e sem tag roda no Surefire como se fosse unitária.

## Limites do teste unitário

- Instanciar a classe testada diretamente pelo construtor. Usar dependências reais simples, fakes ou mocks locais para isolar fronteiras externas.
- Não carregar contexto Spring com `@SpringBootTest` nem usar `@Autowired` para montar um teste unitário.
- MongoDB real, servidor HTTP e Testcontainers pertencem a testes de integração. O adaptador `gateway/mongo` tem seu contrato comprovado nos testes de integração (tag `integration`), não por mocks do driver ou do `MongoTemplate`.
- `@WebMvcTest` e `@DataMongoTest` carregam partes do contexto e verificam integração com o framework; não classificá-los como testes unitários puros.
- Uma chamada direta a um controller não comprova roteamento HTTP, serialização, Bean Validation ou a tradução para `ProblemDetail`.

Um teste de carregamento de contexto (`contextLoads`) não substitui a cobertura unitária de comportamento.

## Cenários e legibilidade

- Nomear métodos em português, em `snake_case` e sem acentos, descrevendo cenário e resultado, como `recusa_versao_fora_das_disponiveis`. O gerador `ReplaceUnderscores` exibe esse nome como frase nos relatórios; não duplicar a descrição em `@DisplayName`.
- Organizar cada teste em preparação, ação e verificação (Arrange, Act, Assert ou Given, When, Then). Usar linhas em branco; comentários só quando ajudarem a leitura.
- Manter um comportamento por teste. Várias asserções são adequadas quando descrevem o mesmo resultado.
- Verificar saída, estado observável ou efeito externo relevante. Não testar métodos privados por reflexão nem espelhar o algoritmo de produção no cálculo do resultado esperado.
- Cobrir caminho de sucesso, ausência de dados, entradas inválidas, limites e falhas de dependências quando fizerem parte do contrato.
- Priorizar no `domain` as [regras de domínio](../../AGENTS.md#regras-de-domínio), que o MongoDB não garante:
  - componente de um sistema inexistente em `components`;
  - versão escolhida fora das `available_versions`, inclusive a mensagem com as versões disponíveis;
  - item de stack com `available_versions` sem versão escolhida no produto;
  - origem ou destino de integração fora do sistema do produto;
  - integração repetida para o mesmo `product`, `origin_id` e `destination_id`;
  - valor controlado ausente do dicionário;
  - exclusão de componente usado em sistemas ou integrações, informando onde ele é usado;
  - segundo sistema para o mesmo produto;
  - nome de componente já em uso.
- Cobrir a normalização do dicionário com valores de referência fixos: maiúsculas, espaços, hífens, pontos, sufixos comuns (`postgresDB`, `postgres DB`, `POSTGRES` → `postgres`), sinônimos, números que fazem parte do nome (`db2`, `log4j`), a recusa de similaridade (`postgis` não vira `postgres`) e o formato `^[a-z0-9-]+$` das chaves.
- Cobrir a montagem do grafo de um produto (nós e arestas) e a origem da versão na busca (fixa no componente ou escolhida no produto).
- Testar `null` somente em contratos anuláveis; não fabricar entradas impossíveis apenas para exercitar uma linha.
- Não criar testes que apenas comprovem acessores, métodos gerados de `record` (`equals`, `hashCode`, `toString`), construtores triviais ou o próprio comportamento de um mock.
- Ao corrigir um defeito, adicionar um cenário que reproduza a regressão e diferencie o comportamento incorreto do esperado.

## Cobertura obrigatória

- Exigir **100% de cobertura de linhas e de ramificações (branches)** do código de produção mantido pelo projeto em `domain` e `app`. No `domain`, a cobertura vem de testes unitários; no `app`, considera testes unitários e de integração, pois o adaptador MongoDB só é comprovado contra o banco real. Verificar cada módulo separadamente; a média entre módulos não substitui a meta individual.
- Cobrir todos os comportamentos e decisões com asserções significativas, incluindo sucesso, limites, validações, ausência de dados e falhas previstas no contrato. Executar uma linha sem verificar seu resultado não comprova a qualidade do teste.
- Excluir da medição apenas código gerado automaticamente, com exclusões explícitas e justificadas. Não excluir código de produção escrito manualmente nem reduzir a meta para alcançar o percentual.
- Usar relatórios de cobertura para identificar linhas e ramificações sem proteção. Não criar testes artificiais, testar detalhes privados ou fabricar estados impossíveis apenas para atingir 100%.
- Comprovar a meta por relatório da ferramenta de cobertura configurada no build, registrando os percentuais de linhas e ramificações por módulo. Uma suíte passando, um teste de contexto ou a contagem de testes não comprova 100% de cobertura.

A ferramenta é o [`jacoco-maven-plugin`](https://www.jacoco.org/jacoco/trunk/doc/maven.html), configurado em cada módulo:

- `prepare-agent` instrumenta o Surefire, e `report` gera o relatório em `target/site/jacoco/`. O goal `check`, na fase `verify`, falha o build abaixo da meta: `COVEREDRATIO` mínimo de `1.00` para os contadores `LINE` e `BRANCH`, no elemento `BUNDLE`.
- No `app`, `prepare-agent-integration` instrumenta o Failsafe, e `merge` junta os dados das duas suítes antes de `report` e `check`, que leem o arquivo combinado.
- Vincular `prepare-agent-integration` a uma fase entre `test` e `integration-test`, como `package`, e `merge`, `report` e `check` à fase `verify`, nessa ordem. Não usar fases `pre-*`/`post-*`, conforme [maven.md](maven.md).
- Só o `./mvnw verify` completo comprova a meta. Execuções parciais com `-Djacoco.haltOnFailure=false` servem para diagnóstico.

Enquanto o build não medir a cobertura, registrar essa limitação e não declarar a meta atingida. Configurar a ferramenta exige verificar compatibilidade com as versões do projeto e validar as alterações de build.

## Exemplo sem mocks: caso de uso e fake

Código de produção ilustrativo. Distribuir os tipos entre `domain/model`, `domain/gateway`, `domain/exception` e `domain/usecase`, um tipo público por arquivo, mantendo seus pacotes e imports correspondentes.

```java
package com.nuclea.catalog.usecase.integration;

public record Integration(String product, String originId, String destinationId, String mode) {
}

public interface SaveIntegrationGateway {
    boolean exists(String product, String originId, String destinationId);

    void insert(Integration integration);
}

public class DuplicateIntegrationException extends RuntimeException {
    private final Integration integration;

    public DuplicateIntegrationException(Integration integration) {
        super("Já existe uma integração de " + integration.originId() + " para "
            + integration.destinationId() + " no produto " + integration.product());
        this.integration = integration;
    }

    public Integration integration() {
        return integration;
    }
}

public final class SaveIntegrationUseCase {
    private final SaveIntegrationGateway gateway;

    public SaveIntegrationUseCase(SaveIntegrationGateway gateway) {
        this.gateway = gateway;
    }

    public void execute(Integration integration) {
        if (gateway.exists(integration.product(), integration.originId(), integration.destinationId())) {
            throw new DuplicateIntegrationException(integration);
        }
        gateway.insert(integration);
    }
}
```

O exemplo é sequencial para ilustrar o teste; o caso de uso real também verifica se origem e destino estão no sistema do produto, e o adaptador reforça a unicidade com um índice único, conforme [clean-architecture.md](clean-architecture.md).

Teste com fake em memória. Verificar o conteúdo do fake comprova a gravação; testar a exceção comprova a recusa da integração repetida.

```java
package com.nuclea.catalog.usecase.integration;

import static com.nuclea.catalog.usecase.integration.IntegrationFixtures.anIntegration;
import static com.nuclea.catalog.usecase.integration.IntegrationFixtures.anIntegrationTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SaveIntegrationUseCaseTest {
    @Test
    void grava_integracao_com_destino_ainda_nao_ligado_a_origem() {
        var gateway = new SaveIntegrationGatewayFake(anIntegration());
        var useCase = new SaveIntegrationUseCase(gateway);

        useCase.execute(anIntegrationTo("queue-firp-events"));

        assertEquals(List.of(anIntegration(), anIntegrationTo("queue-firp-events")), gateway.saved());
    }

    @Test
    void recusa_integracao_repetida_para_o_mesmo_produto_origem_e_destino() {
        var useCase = new SaveIntegrationUseCase(new SaveIntegrationGatewayFake(anIntegration()));

        var erro = assertThrows(
            DuplicateIntegrationException.class,
            () -> useCase.execute(anIntegration()));

        assertEquals(anIntegration(), erro.integration());
    }

    private static final class SaveIntegrationGatewayFake implements SaveIntegrationGateway {
        private final List<Integration> integrations = new ArrayList<>();

        SaveIntegrationGatewayFake(Integration existente) {
            integrations.add(existente);
        }

        @Override
        public boolean exists(String product, String originId, String destinationId) {
            return integrations.stream().anyMatch(integration ->
                integration.product().equals(product)
                    && integration.originId().equals(originId)
                    && integration.destinationId().equals(destinationId));
        }

        @Override
        public void insert(Integration integration) {
            integrations.add(integration);
        }

        List<Integration> saved() {
            return List.copyOf(integrations);
        }
    }
}
```

## Asserções, fixtures e ciclo de vida

- Usar `assertEquals(esperado, resultado)` na ordem correta. Preferir asserções específicas como `assertNull`, `assertNotNull`, `assertTrue` e `assertThrows(Tipo.class, ...)` a verificações genéricas que dificultem o diagnóstico. Usar `assertAll` para agrupar verificações do mesmo resultado.
- Comparar objetos por igualdade quando essa igualdade representar o contrato; comparar campos específicos quando a identidade ou outros campos não fizerem parte do cenário.
- Verificar tipo e dados relevantes de exceções. Exigir o texto exato da mensagem somente quando ele fizer parte do contrato, como a lista de versões disponíveis exibida ao usuário.
- Usar métodos de fixture para objetos complexos, com variações nomeadas (`anIntegrationTo`) ou um builder de teste, destacando no teste apenas valores relevantes. Cada chamada deve criar objetos mutáveis novos, quando houver mutabilidade. Não adicionar ao código de produção métodos usados apenas por testes.
- Preservar o ciclo padrão `PER_METHOD` do JUnit: cada teste recebe uma nova instância. Inicializar dependências simples em campos `private final` ou dentro do método.
- Usar `@BeforeEach` quando existir preparação comum que precise ser refeita. Evitar fixtures extensas que escondam o cenário.
- Usar `@Nested` em classes internas não estáticas quando houver grupos de comportamentos que facilitem navegação e relatórios.
- Não alterar globalmente o ciclo para `PER_CLASS` apenas por conveniência. Quando esse ciclo for necessário, garantir a limpeza do estado e o isolamento entre métodos, considerando execução paralela.

Exemplo de fixture, reutilizando o tipo `Integration` definido acima. Valores fixos e sintéticos mantêm os testes determinísticos:

```java
package com.nuclea.catalog.usecase.integration;

final class IntegrationFixtures {
    static final String PRODUCT = "pcr";
    static final String ORIGIN = "connector-cd-plugin";

    private IntegrationFixtures() {
    }

    static Integration anIntegration() {
        return anIntegrationTo("db-firp-core");
    }

    static Integration anIntegrationTo(String destinationId) {
        return new Integration(PRODUCT, ORIGIN, destinationId, "sync");
    }
}
```

## Testes parametrizados

- Parametrizar cenários com o mesmo comportamento e diferentes entradas; manter cenários com preparação distinta em testes separados.
- Usar `@ValueSource`, `@CsvSource` ou `@MethodSource` conforme a complexidade dos dados. Para contratos anuláveis, avaliar `@NullSource` e `@NullAndEmptySource`.
- Em `@MethodSource`, usar um método `static` que retorne `Stream<Arguments>` (ou outro fluxo de valores) com o ciclo padrão, ou uma configuração local de ciclo de vida devidamente justificada.
- Informar casos que expliquem a regra e seus limites; não gerar massas grandes de valores equivalentes apenas para aumentar a contagem de testes.

Exemplo, que requer `junit-jupiter-params` no classpath de teste. `TermMatcher` é ilustrativo: recebe os termos de uma categoria do dicionário e encontra a chave que corresponde a um valor digitado.

```java
package com.nuclea.catalog.model.dictionary;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TermMatcherTest {
    private final TermMatcher matcher = new TermMatcher(List.of("postgres", "db2"));

    @ParameterizedTest(name = "{0} corresponde a {1}")
    @CsvSource({
        "postgresDB,  postgres",
        "postgres DB, postgres",
        "POSTGRES,    postgres",
        "DB2,         db2",
    })
    void reconhece_variacoes_de_um_termo_existente(String digitado, String esperado) {
        assertEquals(Optional.of(esperado), matcher.match(digitado));
    }

    @Test
    void nao_associa_termo_apenas_parecido() {
        assertEquals(Optional.empty(), matcher.match("postgis"));
    }
}
```

## Mocks e verificação de efeitos

- Mockar fronteiras ou colaboradores quando isso tornar o cenário mais claro. Manter a classe testada real; modelos e coleções simples normalmente não precisam de mocks.
- Preferir injeção explícita pelo construtor à montagem automática que esconda as dependências. Não usar `@InjectMocks`; instanciar a classe testada com `new`.
- Com Mockito, usar `@ExtendWith(MockitoExtension.class)` e `@Mock`, `when(...).thenReturn(...)` ou `thenThrow(...)` e `verify`. A extensão usa stubs estritos por padrão e falha quando um stub não é utilizado.
- Definir apenas stubs necessários e preferir argumentos concretos quando forem relevantes. Usar `any()` quando o valor não importar ao cenário; ao usar um matcher, usar matchers (`eq(...)`) em todos os argumentos da chamada.
- Evitar `lenient()`, `Strictness.LENIENT` e `RETURNS_DEEP_STUBS` como padrão, pois respostas automáticas podem esconder preparação ausente.
- Verificar quantidade, ordem ou ausência de chamadas somente quando fizerem parte do comportamento, como impedir a gravação depois de uma validação recusada.
- Não exigir `verifyNoMoreInteractions` ou verificar todas as chamadas por rotina; isso pode acoplar o teste a detalhes internos.
- Evitar `mockStatic`, `mockConstruction` e `spy` sem necessidade. Se forem indispensáveis, fechar o escopo com `try-with-resources` e avaliar interferência em execução paralela.

Exemplo com Mockito. A ausência de chamada representa a regra de não gravar integração repetida; a propagação representa a regra de não transformar falha de banco em sucesso:

```java
package com.nuclea.catalog.usecase.integration;

import static com.nuclea.catalog.usecase.integration.IntegrationFixtures.ORIGIN;
import static com.nuclea.catalog.usecase.integration.IntegrationFixtures.PRODUCT;
import static com.nuclea.catalog.usecase.integration.IntegrationFixtures.anIntegration;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SaveIntegrationInteractionsTest {
    @Mock
    private SaveIntegrationGateway gateway;

    private SaveIntegrationUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new SaveIntegrationUseCase(gateway);
    }

    @Test
    void nao_grava_quando_a_integracao_ja_existe() {
        when(gateway.exists(PRODUCT, ORIGIN, "db-firp-core")).thenReturn(true);

        assertThrows(DuplicateIntegrationException.class, () -> useCase.execute(anIntegration()));

        verify(gateway, never()).insert(any());
    }

    @Test
    void propaga_falha_do_banco_sem_gravar_a_integracao() {
        var falha = new IllegalStateException("Banco indisponível");
        when(gateway.exists(PRODUCT, ORIGIN, "db-firp-core")).thenThrow(falha);

        var erro = assertThrows(IllegalStateException.class, () -> useCase.execute(anIntegration()));

        assertSame(falha, erro);
        verify(gateway, never()).insert(any());
    }
}
```

## Determinismo

- Não depender de rede, banco, horário real, ordem de execução ou variáveis de ambiente para um teste unitário.
- Injetar `Clock` para decisões de tempo e usar `Clock.fixed` nos testes. Injetar geradores de identificadores ou aleatoriedade quando afetarem a regra.
- Evitar `Thread.sleep` e esperas arbitrárias. Se o filesystem fizer parte da unidade, usar diretórios temporários isolados, como `@TempDir`.
- Código concorrente recebe o `Executor` por injeção. No teste unitário, usar um executor síncrono (`Runnable::run`) ou controlado, para que a execução seja determinística, e aguardar resultados assíncronos com timeout explícito, nunca com esperas fixas.
- Não usar APIs em preview, como Structured Concurrency no JDK 25, nem introduzir concorrência apenas para testar código síncrono.

## Execução e revisão

- Executar os comandos dentro de `backend/`, pelo Wrapper. Executar os testes afetados e, após alterações que alcancem vários componentes, a suíte correspondente.
- Garantir que os comandos e o CI executem as suítes unitárias, de integração e E2E; separar os grupos por tag não pode deixar nenhum deles de fora.
- Verificar a meta obrigatória de 100% de cobertura de linhas e ramificações conforme a seção "Cobertura obrigatória"; registrar lacunas e limitações de medição.
- Ao filtrar com `-Dtest` mais de um módulo, acrescentar `-Dsurefire.failIfNoSpecifiedTests=false`, pois os módulos sem o teste selecionado falham.
- Os testes de integração e E2E exigem Docker.
- Informar comandos executados, resultados e limitações. Não considerar ausência de testes descobertos como evidência de que a alteração foi validada.

```sh
cd backend

# Um teste que realmente exista.
./mvnw -pl domain test -Dtest=SaveIntegrationUseCaseTest

# Suítes.
./mvnw test                                                                    # unidade do domain e do app (Surefire)
./mvnw -pl app -am verify -Dit.groups=integration -Djacoco.haltOnFailure=false # integração do app (Failsafe)
./mvnw verify                                                                  # todas as suítes, a cobertura e a documentação
```

Os testes ilustrados neste documento não são adicionados automaticamente ao projeto. Substituir o filtro pelo nome da classe efetivamente criada.

## Referências

Documentação oficial usada para validar as APIs e seu comportamento:

- [JUnit: asserções](https://docs.junit.org/current/writing-tests/assertions.html).
- [JUnit: nomes de exibição e geradores](https://docs.junit.org/current/writing-tests/display-names.html).
- [JUnit: ciclo de vida](https://docs.junit.org/current/writing-tests/test-instance-lifecycle.html).
- [JUnit: testes parametrizados](https://docs.junit.org/current/writing-tests/parameterized-classes-and-tests.html).
- [Mockito](https://site.mockito.org/) e [agente Java do Mockito](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html).
- [Maven Surefire](https://maven.apache.org/surefire/maven-surefire-plugin/), [Maven Failsafe](https://maven.apache.org/surefire/maven-failsafe-plugin/) e [JaCoCo Maven Plugin](https://www.jacoco.org/jacoco/trunk/doc/maven.html).
- [JDK 25: `Clock`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/time/Clock.html) e [`CompletableFuture`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/CompletableFuture.html).
- [Testes de aplicações Spring Boot](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html).

Leitura complementar indicada pelo usuário:

- [Smita Kothari: testes unitários em Spring Boot](https://medium.com/@smita.s.kothari/unit-testing-in-spring-boot-best-practices-with-sample-code-e483eaa4cc19).
