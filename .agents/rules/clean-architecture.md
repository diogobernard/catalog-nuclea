# Clean Architecture

## Escopo e referências

Aplicar ao criar, alterar e revisar código dos módulos `app` e `domain` do backend. Preservar o pacote-base `com.nuclea.catalog`, a estrutura implementada, o modelo de dados e as regras de domínio do [AGENTS.md](../../AGENTS.md), os requisitos do [PRD](../../tasks/prd-catalogo-app-init/prd.md) e a TechSpec.

Esta rule sintetiza princípios pesquisados nas fontes originais e define sua aplicação neste repositório. As decisões sobre pacotes, interfaces, conversões e testes seguem também [code-standards.md](code-standards.md), [folder-structure.md](folder-structure.md), [java.md](java.md), [unit-tests.md](unit-tests.md), [e2e-tests.md](e2e-tests.md) e [spring-rest-docs.md](spring-rest-docs.md).

Os exemplos Java são ilustrativos, com tipos e operações do catálogo. Cada bloco representa um arquivo ou trecho da camada indicada; não exige criar novas classes na aplicação. Imports e membros sem relação com o exemplo podem estar omitidos.

Neste projeto, a arquitetura também protege a **integridade** do catálogo. O MongoDB não tem chave estrangeira, então as [regras de domínio](../../AGENTS.md#regras-de-domínio) (componente existente, versão entre as disponíveis, versão escolhida obrigatória, integração dentro do produto, integração não repetida e valores do dicionário) vivem uma única vez no `domain`. Toda entrada passa por elas; uma regra duplicada no controller, no adaptador ou no frontend pode divergir e aceitar referências quebradas.

## 1. Direcionar dependências para as regras de negócio

Dependências de código apontam para o núcleo: regras internas não conhecem mecanismos externos. O fluxo de execução pode sair do núcleo por interfaces implementadas na infraestrutura. Esse é o princípio central da [regra de dependência de Robert C. Martin](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html).

Neste projeto:

- Manter somente `app → domain` como dependência entre módulos.
- Não importar classes de `app`, Spring, Spring Data, do driver do MongoDB, HTTP ou Jackson em `domain`.
- Não retornar tipos de infraestrutura (`Document`, `Bson`, `Query`, `Criteria`, `Page`) em contratos do domínio.
- Manter a direção também dentro de `domain`: modelos e regras gerais não dependem de casos de uso específicos.
- Verificar imports, assinaturas e as dependências declaradas nos POMs, conforme `maven.md`; a localização de um arquivo, sozinha, não garante isolamento. O `domain/pom.xml` não declara Spring, Spring Data, o driver do MongoDB nem Jackson; conferir com `./mvnw -pl domain dependency:tree`.

```text
Dependências de código:
controller (app) ──────→ contrato de caso de uso (domain)
caso de uso (domain) ──→ contrato de gateway (domain)
gateway/mongo (app) ───→ contrato de gateway (domain)

Execução:
controller → caso de uso → gateway Mongo injetado → Spring Data → MongoDB
```

Evitar no `domain`:

```java
import org.springframework.data.mongodb.core.MongoOperations;

public final class SaveIntegrationUseCase {
    private final MongoOperations mongo;

    public SaveIntegrationUseCase(MongoOperations mongo) {
        this.mongo = mongo;
    }
}
```

O caso de uso deve receber `SaveIntegrationGateway`, definido no próprio `domain`.

## 2. Separar responsabilidades das camadas

Clean Architecture distingue regras gerais, casos de uso, adaptação de interfaces e mecanismos externos. A [descrição original das camadas](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html) não exige quatro módulos físicos. A aplicação local é:

| Responsabilidade | Local neste projeto | Exemplo |
| --- | --- | --- |
| Modelos, invariantes e políticas de negócio | `domain/model`, `domain/exception` | `CatalogComponent`, `StackItem`, `ProductSystem`, política de normalização do dicionário |
| Coordenação de uma operação do produto | `domain/usecase` | `SaveSystemUseCase`, `SaveIntegrationUseCase`, `SearchCatalogUseCase` |
| Contratos de interação com o núcleo | `domain/usecase`, `domain/gateway` | `SaveSystem`, `FindComponentUsagesGateway` |
| Tradução de HTTP e dados persistidos | `app/entrypoint`, `app/gateway/mongo` | Controllers, `MongoSystemGateway`, documentos de cada coleção |
| Frameworks, cliente do banco e composição | `app/config` | Beans Spring, `MongoClient`, `MongoTemplate`, criação dos índices |

Os caminhos Java da tabela são relativos a `src/main/java/com/nuclea/catalog` do módulo indicado. Um adaptador pode usar o framework necessário à sua função; o isolamento obrigatório protege o `domain`.

Uma entidade de negócio não é um registro de persistência. `CatalogComponent` representa o conceito; o documento da coleção `components`, com `_id` e campos em snake_case, é a forma de armazená-lo.

O módulo `domain` é o núcleo e contém duas camadas: a de **domínio** (`model`, `exception`, `gateway`, `usecase/validations`) e a de **aplicação** (`usecase/<funcionalidade>`), conforme [folder-structure.md](folder-structure.md).

## 3. Manter invariantes no domínio e coordenação nos casos de uso

A arquitetura deve comunicar e sustentar as operações do produto, conforme [Screaming Architecture](https://blog.cleancoder.com/uncle-bob/2011/09/30/Screaming-Architecture.html).

- Validar invariantes no modelo responsável, para protegê-las em qualquer entrada: cada item de stack tem `version` **ou** `available_versions`; `type` e `info.kind` combinam conforme a tabela do AGENTS.md; `mode` é `sync` ou `async`; em integrações com banco, `permission` é `read` ou `write`; a chave do dicionário segue `^[a-z0-9-]+$`; tecnologia e versão ficam em campos separados.
- Manter no domínio as regras que dependem de mais de um documento: componente do sistema existente, versão escolhida entre as `available_versions`, versão escolhida obrigatória, origem e destino no sistema do produto, integração não repetida, exclusão de componente em uso, valores controlados no dicionário e normalização de variações.
- Usar casos de uso para coordenar gateways e regras; não concentrar regras em controllers ou gateways.
- O gateway lê e grava; a decisão de aceitar ou recusar fica no domínio. Por exemplo, o gateway devolve os componentes com seus itens de stack, e o modelo do sistema verifica as versões escolhidas.

Exemplo de objeto do domínio com invariantes, em `domain/model/component`:

```java
public record AvailableVersions(String name, List<String> versions) implements StackItem {
    public AvailableVersions {
        Objects.requireNonNull(name, "O nome da tecnologia é obrigatório");
        if (versions == null || versions.isEmpty()) {
            throw new IllegalArgumentException("Informe ao menos uma versão disponível de " + name);
        }
        versions = List.copyOf(versions);
    }

    public void requireAvailable(String chosen) {
        if (!versions.contains(chosen)) {
            throw new VersionNotAvailableException(name, chosen, versions);
        }
    }
}
```

`VersionNotAvailableException` monta a mensagem do contrato, como "A versão 4 do atlante não está entre as disponíveis: 1, 2, 3". Esse modelo continua válido quando criado por um teste, um controller ou uma carga inicial. Uma anotação de validação HTTP não deve ser sua única proteção.

## 4. Definir portas pelo que o caso de uso precisa

Uma porta descreve uma interação da aplicação; adaptadores realizam essa interação para uma tecnologia. Esse princípio vem de [Ports & Adapters, de Alistair Cockburn](https://alistair.cockburn.us/hexagonal-architecture).

Neste projeto, definir contratos de entrada em `domain/usecase` e contratos de saída em `domain/gateway`. Receber dependências de comportamento por interface, conforme `code-standards.md`.

Exemplo de porta de entrada, em `domain/usecase/system/SaveSystem.java`:

```java
public interface SaveSystem {
    ProductSystem execute(ProductSystem system);
}
```

Exemplos de portas de saída, em `domain/gateway/`:

```java
public interface FindComponentsGateway {
    List<CatalogComponent> findByNames(Collection<String> names);
}

public interface SaveSystemGateway {
    ProductSystem insert(ProductSystem system);
}
```

Exemplo de coordenação, em `domain/usecase/system/SaveSystemUseCase.java`. `requireConsistentWith` aplica as regras 1 a 3 do AGENTS.md: componente existente, versão entre as disponíveis e versão escolhida obrigatória.

```java
public final class SaveSystemUseCase implements SaveSystem {
    private final FindComponentsGateway components;
    private final SaveSystemGateway systems;

    public SaveSystemUseCase(FindComponentsGateway components, SaveSystemGateway systems) {
        this.components = components;
        this.systems = systems;
    }

    @Override
    public ProductSystem execute(ProductSystem system) {
        List<CatalogComponent> found = components.findByNames(system.componentNames());
        system.requireConsistentWith(found);
        return systems.insert(system);
    }
}
```

Expressar operações e garantias necessárias, como `insert` do sistema (grava se o produto ainda não tem sistema; caso contrário, lança a exceção do domínio) e `findUsages` (sistemas e integrações que usam um componente), em vez de copiar a API do Spring Data. Não expor `MongoOperations`, `MongoRepository`, `Query`, `Criteria`, agregações ou caminhos HTTP nas portas do domínio. Não criar gateways genéricos com `Object` ou métodos `<T>`.

Cada porta tem uma implementação em `app/gateway/mongo`. Seu contrato, incluindo ausência, recusa por unicidade e falha, é comprovado contra um MongoDB real nos testes de integração do `app` (tag `integration`), e os fakes usados nos testes do `domain` seguem o mesmo contrato, conforme o princípio de Liskov em [code-standards.md](code-standards.md).

Manter a porta de entrada e a implementação do caso de uso no `domain`; implementar no `app` somente as portas de saída. Um caso de uso não chama outro caso de uso.

Responsabilidades que alteram a semântica do contrato, como "um sistema por produto" e "integração não repetida", ficam em `domain/usecase`. O índice único que as reforça sob concorrência fica em `app/config/mongo`. Proteções técnicas, como timeouts do cliente, ficam em `app/config`.

## 5. Converter dados nas fronteiras

Controllers traduzem entradas do protocolo para dados simples e devolvem respostas a partir do resultado do caso de uso. Essa separação é descrita em [Clean Architecture, de Robert C. Martin](https://blog.cleancoder.com/uncle-bob/2011/11/22/Clean-Architecture.html).

Neste repositório, colocar `toDomain` e `fromDomain` no próprio tipo de borda, conforme `code-standards.md`. O domínio não fornece métodos que importam DTOs HTTP ou documentos persistidos.

Exemplo de resposta em `app/entrypoint/model/IntegrationResponse.java`, com os nomes do contrato em snake_case:

```java
public record IntegrationResponse(
        String product,
        @JsonProperty("origin_id") String originId,
        @JsonProperty("destination_id") String destinationId,
        String mode,
        String protocol,
        String description) {

    public static IntegrationResponse fromDomain(Integration integration) {
        return new IntegrationResponse(
            integration.product(),
            integration.originId(),
            integration.destinationId(),
            integration.mode().value(),
            integration.protocol(),
            integration.description());
    }
}
```

Exemplo de conversão na leitura persistida, como trecho do gateway MongoDB. `findById` retorna `null` quando não há documento:

```java
@Override
public Optional<CatalogComponent> findByName(String name) {
    return Optional.ofNullable(mongo.findById(name, ComponentDocument.class))
        .map(ComponentDocument::toDomain);
}
```

O gateway retorna `Optional<CatalogComponent>`, sem deixar tipos do Spring Data escaparem para o domínio. Conversões preservam a identidade (o `_id` é o nome do componente), a forma de cada item de stack (versão fixa ou versões disponíveis), a nulabilidade e o significado; não fazem consultas adicionais nem leituras implícitas do relógio.

## 6. Manter controllers restritos ao protocolo

No `app/entrypoint`, validar formato de parâmetros e corpo HTTP; delegar a operação ao contrato do caso de uso e converter o resultado. Não consultar o MongoDB, verificar versões disponíveis, normalizar termos do dicionário nem montar o grafo no controller.

Exemplo de trecho do GET de um componente; `findComponent` é uma dependência do tipo `FindComponent` composta com o gateway MongoDB:

```java
@GetMapping("/{name}")
public ResponseEntity<ComponentResponse> findByName(@PathVariable String name) {
    return findComponent.execute(name)
        .map(ComponentResponse::fromDomain)
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.notFound().build());
}
```

Controllers e DTOs não recebem anotações do Swagger/OpenAPI. A documentação do contrato HTTP é gerada por testes com Spring REST Docs, conforme [spring-rest-docs.md](spring-rest-docs.md).

Definir respostas de sucesso no controller e traduzir falhas para status HTTP em `app/entrypoint/handlers`, com um `ProblemDetail` cujo `detail` diz o que impediu a ação e como resolver. Exceções do domínio expressam o motivo da falha sem depender de `HttpStatus`; os status de cada recusa seguem a TechSpec. Falhas do MongoDB preservam a causa e são registradas conforme [logs.md](logs.md); nunca são convertidas em `404` ou lista vazia.

## 7. Compor dependências na borda da aplicação

Separar configuração de serviços de seu uso e receber dependências pelo construtor. A fundamentação está em [Dependency Injection, de Martin Fowler](https://martinfowler.com/articles/injection.html).

Configurar beans, o cliente do MongoDB, timeouts e índices em `app/config`. Instanciar o caso de uso nessa borda, expondo seu contrato:

```java
@Configuration
class SystemConfiguration {
    @Bean
    SaveSystem saveSystem(FindComponentsGateway components, SaveSystemGateway systems) {
        return new SaveSystemUseCase(components, systems);
    }
}
```

Não usar `ApplicationContext`, busca global de serviços ou criação de clientes de banco dentro dos casos de uso ou por requisição. Quando uma regra depender da hora, receber `Clock` pela composição.

## 8. Isolar mecanismos e preservar garantias do produto

Manter Spring, Spring Data, o driver do MongoDB e Jackson no `app`.

Definir a garantia de negócio no contrato e implementá-la no adaptador responsável:

| Garantia do contrato | Responsabilidade do domínio | Mecanismo no `app` |
| --- | --- | --- |
| Um sistema por produto, mesmo sob concorrência | Recusar o segundo sistema com mensagem clara | Índice único `{ product: 1 }` em `systems`, com `DuplicateKeyException` traduzida para a exceção do domínio |
| Integração não repetida para `product`, `origin_id` e `destination_id` | Verificar antes de gravar e recusar com mensagem clara | Índice único nesses três campos de `integrations` |
| Nome de componente único | Recusar o nome em uso | `_id` da coleção `components` |
| Componente em uso não é excluído | Consultar os usos e recusar informando onde ele é usado | Consultas em `systems` e `integrations` pelo nome do componente |
| Busca por tecnologia e versão | Filtros e origem da versão (fixa no componente ou escolhida no produto) | `$elemMatch` em `systems` e `components` e o índice de `components.stack.name` e `components.stack.version` |
| Erros compreensíveis | Expressar os motivos do negócio | Tradução para `ProblemDetail`, logs sanitizados |

Não trocar o índice único por uma sequência de consulta e inserção sem proteção no banco: a verificação no caso de uso produz a mensagem clara, e o índice garante a regra sob concorrência. Não mover controle transacional para o `domain`. Se uma operação precisar de transação multidocumento, manter o mecanismo no adaptador, com uma operação de gateway que cumpra a garantia; transações exigem MongoDB em replica set, o que o container de desenvolvimento do AGENTS.md não configura.

## 9. Testar regras sem depender da infraestrutura

A substituição de adaptadores permite testar a aplicação isoladamente, conforme [Ports & Adapters](https://alistair.cockburn.us/hexagonal-architecture). Aplicar as suítes, separadas no Maven conforme [unit-tests.md](unit-tests.md):

- Unidade do `domain` (Surefire): modelos, regras de domínio, normalização do dicionário, montagem do grafo e casos de uso com gateways simulados, sem Spring nem Docker.
- Unidade do `app` (Surefire): conversões de DTOs e documentos e comportamentos locais do adaptador.
- Integração do `app` (Failsafe, tag `integration`): contrato do gateway MongoDB contra o banco real por Testcontainers, incluindo índices únicos e consultas com `$elemMatch`.
- E2E da API (Failsafe, tag `e2e`): jornadas HTTP da API, conforme [e2e-tests.md](e2e-tests.md).

Exemplo de teste de uma regra real em `domain/src/test/java/com/nuclea/catalog/model/component`:

```java
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class AvailableVersionsTest {
    private final AvailableVersions atlante = new AvailableVersions("atlante", List.of("1", "2", "3"));

    @Test
    void aceita_versao_entre_as_disponiveis() {
        assertDoesNotThrow(() -> atlante.requireAvailable("2"));
    }

    @Test
    void recusa_versao_fora_das_disponiveis_informando_as_disponiveis() {
        var erro = assertThrows(VersionNotAvailableException.class, () -> atlante.requireAvailable("4"));

        assertEquals("A versão 4 do atlante não está entre as disponíveis: 1, 2, 3", erro.getMessage());
    }
}
```

Proteger também item de stack sem versão escolhida, componente inexistente no sistema, integração fora do produto ou repetida, exclusão de componente em uso, variações do dicionário (`postgresDB`, `DB2`, `postgis`) e a origem da versão na busca, nas camadas adequadas. Conferir os comandos atuais em [AGENTS.md](../../AGENTS.md).

## 10. Organizar pelo negócio e manter abstrações específicas

Usar nomes como `component`, `system`, `integration`, `dictionary`, `graph` e `search` para explicar as capacidades, seguindo [Screaming Architecture](https://blog.cleancoder.com/uncle-bob/2011/09/30/Screaming-Architecture.html), e `gateway/mongo` para o adaptador. Criar subpacotes em minúsculas, sem underscores.

Cada interface deve expressar uma responsabilidade e seu comportamento. Conforme as regras locais, usar interfaces para dependências de comportamento; modelos, DTOs e tipos de valor continuam concretos.

Não criar um módulo para cada círculo, classes `BaseGateway<T>`, repositórios genéricos compartilhados entre coleções, gateways abstratos com "hooks" ou componentes Mapper para copiar o desenho arquitetural.

Ao revisar uma alteração, verificar a direção das dependências, os tipos que cruzam fronteiras, a localização das regras de domínio e os testes do comportamento afetado.

## Fontes primárias consultadas

Os textos abaixo fundamentam os princípios; exemplos e decisões locais foram adaptados ao projeto.

- Robert C. Martin — [The Clean Architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html), 13/08/2012: regra de dependência e responsabilidades das camadas.
- Robert C. Martin — [Clean Architecture](https://blog.cleancoder.com/uncle-bob/2011/11/22/Clean-Architecture.html), 22/11/2011: separação entre protocolo e regras de negócio.
- Robert C. Martin — [Screaming Architecture](https://blog.cleancoder.com/uncle-bob/2011/09/30/Screaming-Architecture.html), 30/09/2011: arquitetura orientada às capacidades e aos casos de uso.
- Alistair Cockburn — [Hexagonal Architecture / Ports & Adapters](https://alistair.cockburn.us/hexagonal-architecture), artigo original de 2005: portas, adaptadores e execução isolada.
- Martin Fowler — [Inversion of Control Containers and the Dependency Injection pattern](https://martinfowler.com/articles/injection.html), 23/01/2004: injeção e separação entre configuração e uso.
