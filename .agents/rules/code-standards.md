# Padrões de codificação do backend

## Escopo

Aplicar ao código Java do backend (módulos `app` e `domain`), em conjunto com [java.md](java.md), [folder-structure.md](folder-structure.md), [clean-architecture.md](clean-architecture.md), [logs.md](logs.md) e as rules de testes. Para os scripts Gradle Kotlin DSL, seguir também [gradle.md](gradle.md); para POMs e builds Maven, [maven.md](maven.md). Para documentar a API HTTP, seguir [spring-rest-docs.md](spring-rest-docs.md); nunca usar anotações do Swagger/OpenAPI no código.

O frontend e os testes E2E da interface seguem [code-standards-frontend.md](code-standards-frontend.md).

Preservar o pacote-base `com.nuclea.catalog`, definido em [folder-structure.md](folder-structure.md), e a dependência `app → domain`. Os exemplos são ilustrativos e usam o domínio do catálogo; cada trecho representa o arquivo e a camada indicados, sem exigir a criação dos recursos exemplificados.

## Não inserir comentários desnecessários

Escrever código que explique sua intenção com nomes expressivos, contratos claros e métodos pequenos. Não inserir comentários que repitam o código. Comentários são permitidos somente quando absolutamente necessários para explicar uma restrição, uma expressão complexa ou uma decisão técnica que não possa ser expressa pelos nomes, como a lista de sufixos ignorados na normalização do dicionário ou o motivo de usar `$elemMatch` em vez de critérios separados.

```java
static boolean isValidKey(String key) {
    return DICTIONARY_KEY_FORMAT.matcher(key).matches();
}

static boolean choosesVersionPerProduct(StackItem item) {
    return item instanceof StackItem.AvailableVersions;
}
```

Documentação de contratos, em Javadoc, deve explicar comportamento, pré-condições e significado dos dados, sem narrar cada instrução do método.

## Limitar classes e arquivos Java a 150 linhas e 200 para testes

Classes e arquivos `.java` devem ter, no máximo, 150 linhas; para testes, até 200 linhas. Ao atingir o limite, extrair responsabilidades coesas para classes, métodos ou arquivos próprios. O limite considera o arquivo completo, incluindo imports e linhas em branco; não se aplica a arquivos Markdown.

Não dividir uma responsabilidade arbitrariamente para satisfazer o número de linhas. Separar, por exemplo, a política de normalização do dicionário, a validação das versões escolhidas no sistema, a consulta de usos de um componente e a busca com filtros, respeitando as camadas do projeto.

Exemplo de caso de uso pequeno no `domain`, dependente de contratos:

```java
public interface FindComponent {
    Optional<CatalogComponent> execute(String name);
}

public interface FindComponentGateway {
    Optional<CatalogComponent> findByName(String name);
}

public final class FindComponentUseCase implements FindComponent {
    private final FindComponentGateway components;

    public FindComponentUseCase(FindComponentGateway components) {
        this.components = components;
    }

    @Override
    public Optional<CatalogComponent> execute(String name) {
        return components.findByName(name);
    }
}
```

Os três tipos do exemplo pertencem a arquivos próprios, como exige o Java para tipos públicos de nível superior. Aplicar a organização ao código novo e às responsabilidades alteradas, mantendo o trabalho solicitado focado.

## Limitar métodos a 30 linhas

Métodos devem ter, no máximo, 30 linhas, incluindo a assinatura. Extrair comportamentos maiores em métodos com uma responsabilidade clara. Não esconder um fluxo extenso em uma única expressão, lambda ou linha.

```java
static String requireKind(ComponentType type, String kind) {
    if (!type.acceptsKind(kind)) {
        throw new IllegalArgumentException("O subtipo " + kind + " não é válido para " + type.value());
    }
    return kind;
}
```

Os métodos extraídos também devem respeitar esse limite. Não criar helpers genéricos para reduzir a contagem de linhas.

## Formatação de código

Evitar:

```java
List<SearchResultItem> items =
            searchCatalog
                .execute(
                    new SearchFilters(
                        product,
                        component,
                        technology,
                        version))
                .items();
```

Preferir:

```java
var filters = new SearchFilters(product, component, technology, version);
List<SearchResultItem> items = searchCatalog.execute(filters).items();
```

## Formatar código para linhas muito extensas

Evitar:

```java
@Override
public ProductSystem insert(ProductSystem system) {
    try {
        return mongo.insert(SystemDocument.fromDomain(system), SYSTEMS_COLLECTION).toDomain();
    } catch (DuplicateKeyException duplicate) {
        throw new ProductAlreadyHasSystemException(system.product(), duplicate);
    }
}

new Integration(input.product(), input.originId(), input.destinationId(), IntegrationMode.fromValue(input.mode()),
    input.protocol(), input.permission(), input.description());

@Bean
SaveSystem saveSystem(FindComponentsGateway components, SaveSystemGateway systems) { return new SaveSystemUseCase(components, systems); }
```

Preferir:

```java
@Override
public ProductSystem insert(ProductSystem system) {
    var document = SystemDocument.fromDomain(system);
    try {
        return mongo.insert(document, SYSTEMS_COLLECTION).toDomain();
    } catch (DuplicateKeyException duplicate) {
        throw new ProductAlreadyHasSystemException(system.product(), duplicate);
    }
}

new Integration(
    input.product(),
    input.originId(),
    input.destinationId(),
    IntegrationMode.fromValue(input.mode()),
    input.protocol(),
    input.permission(),
    input.description());

@Bean
SaveSystem saveSystem(FindComponentsGateway components, SaveSystemGateway systems) {
    return new SaveSystemUseCase(components, systems);
}
```

## Preferir cláusulas de guarda

Não aninhar mais de três níveis de `if`/`else`. Usar validações de pré-condição, cláusulas de guarda e retornos antecipados para encerrar casos inválidos ou ausentes antes do fluxo principal. Capturar somente exceções esperadas e preservar suas causas.

Evitar:

```java
public Optional<String> normalizedTerm(String typed) {
    if (typed != null) {
        if (!typed.isBlank()) {
            return Optional.of(TermNormalizer.normalize(typed));
        }
    }
    return Optional.empty();
}
```

Preferir:

```java
public Optional<String> normalizedTerm(String typed) {
    if (typed == null || typed.isBlank()) {
        return Optional.empty();
    }
    return Optional.of(TermNormalizer.normalize(typed));
}
```

Não usar um retorno antecipado para transformar falhas de banco em sucesso, `404` ou lista vazia, nem para tratar uma escrita com resultado desconhecido como confirmada.

## Limitar parâmetros a três

Evitar métodos e construtores com mais de três parâmetros. Agrupar informações do mesmo contexto em um objeto nomeado, sem reunir dados sem relação apenas para esconder a assinatura. Em construtores de serviços, muitas dependências indicam uma possível mistura de responsabilidades.

```java
public record SearchFilters(String product, String component, String technology, String version) {
}

public interface SearchCatalog {
    SearchResult execute(SearchFilters filters);
}
```

No exemplo, um filtro não informado é `null`, conforme as regras de nulabilidade de [java.md](java.md).

Componentes de um `record` que representa um contrato HTTP, um modelo ou um documento persistido seguem a estrutura real desse contrato, como os sete campos de uma integração; não criar agrupamentos artificiais para limitar seu construtor canônico a três componentes.

## Evitar linhas em branco dentro de métodos

Organizar métodos de produção pela extração de responsabilidades e por nomes claros, evitando linhas em branco dentro do corpo. Manter linhas em branco entre membros de classes.

```java
static List<String> productsUsing(List<ProductSystem> systems, String component) {
    return systems.stream()
        .filter(system -> system.contains(component))
        .map(ProductSystem::product)
        .sorted()
        .toList();
}
```

Em testes, manter a separação entre preparação, ação e verificação com linhas em branco, conforme [unit-tests.md](unit-tests.md) e [e2e-tests.md](e2e-tests.md).

## Extrair números e strings mágicos

Extrair regras de contrato, limites, códigos, nomes de coleções e campos, índices e chaves para constantes com nomes que expliquem seu significado. Usar o escopo mais próximo da responsabilidade: constantes `private static final` na classe que as utiliza, inclusive para objetos imutáveis como padrões de expressão regular.

```java
private static final String SYSTEMS_COLLECTION = "systems";
private static final String PRODUCT_FIELD = "product";
private static final Pattern DICTIONARY_KEY_FORMAT = Pattern.compile("^[a-z0-9-]+$");
private static final List<String> IGNORED_SUFFIXES = List.of("db");
```

Usar enums e constantes de bibliotecas quando já representarem o conceito, como `HttpStatus.NOT_FOUND`. Valores que variam por ambiente, como a URI do MongoDB e os timeouts do cliente, são propriedades tipadas em `app/config/properties`, não constantes.

## Declarar variáveis perto do uso

Declarar variáveis no menor escopo possível e próximas da operação que as utiliza. Preferir valores não reatribuídos; usar variáveis mutáveis somente quando a mudança de estado for necessária. Evitar preparar dados que uma cláusula de guarda pode tornar dispensáveis.

```java
static List<String> pendingChoices(CatalogComponent component, SystemComponent item) {
    if (component.availableVersionItems().isEmpty()) {
        return List.of();
    }
    var chosen = new HashSet<String>();
    item.stack().forEach(choice -> chosen.add(choice.name()));
    return component.availableVersionItems().stream()
        .map(StackItem::name)
        .filter(name -> !chosen.contains(name))
        .toList();
}
```

## Aplicar SOLID

Aplicar os cinco princípios a responsabilidades e contratos concretos do projeto. Não criar hierarquias, classes base ou abstrações sem um comportamento que as justifique.

| Princípio | Diretriz | Exemplo no projeto |
| --- | --- | --- |
| **S — responsabilidade única** | Cada classe tem uma responsabilidade e um motivo principal para mudar. | O controller cuida do protocolo; o caso de uso coordena regras; o gateway acessa o MongoDB; a política do dicionário normaliza termos. |
| **O — aberto para extensão** | Acrescentar comportamentos por novos contratos ou implementações, sem espalhar condicionais por consumidores. | Um novo filtro da busca entra como um novo critério combinado pelo gateway, sem alterar os critérios existentes nem acrescentar `if` no controller. |
| **L — substituição de Liskov** | Implementações da mesma interface preservam pré-condições, resultados, ausência e falhas do contrato. | O gateway MongoDB e os fakes dos testes do `domain` devolvem `Optional.empty()` para componente inexistente e lançam a mesma exceção do domínio para integração repetida. |
| **I — segregação de interfaces** | Expor contratos pequenos para as operações de que cada consumidor precisa. | `FindComponentUsagesGateway` não carrega métodos de gravação ou de busca que o caso de uso de exclusão não utiliza. |
| **D — inversão de dependências** | Casos de uso dependem de abstrações do domínio; detalhes de infraestrutura implementam essas abstrações no `app`. | O gateway MongoDB é fornecido ao caso de uso por composição, sem importar o Spring Data no `domain`. |

Para o princípio aberto/fechado, selecionar a implementação pela composição da aplicação. Para substituição, comprovar o contrato de cada gateway contra um MongoDB real em `:app:integrationTest` e manter os fakes dos testes do `domain` fiéis a esse contrato. Não implementar uma interface lançando `UnsupportedOperationException`.

## Sempre usar interfaces nas assinaturas e na injeção de dependências

**Sempre usar interfaces para dependências de comportamento recebidas ou expostas por métodos, serviços, casos de uso, gateways e construtores.** Não exigir a implementação concreta quando o consumidor precisa apenas de seu contrato.

Expor também coleções pelas interfaces `List`, `Set`, `Map` ou `Collection`, sem exigir `ArrayList`, `HashSet` ou `HashMap` nas assinaturas. Instanciar implementações concretas somente onde elas são construídas e configuradas.

Evitar:

```java
public final class SaveIntegrationUseCase {
    private final MongoIntegrationGateway integrations;

    public SaveIntegrationUseCase(MongoIntegrationGateway integrations) {
        this.integrations = integrations;
    }
}

public interface ListProductComponents {
    ArrayList<CatalogComponent> list(ArrayList<String> names);
}
```

Preferir:

```java
public final class SaveIntegrationUseCase implements SaveIntegration {
    private final SaveIntegrationGateway integrations;

    public SaveIntegrationUseCase(SaveIntegrationGateway integrations) {
        this.integrations = integrations;
    }

    @Override
    public void execute(Integration integration) {
        integrations.insert(integration);
    }
}

static List<CatalogComponent> sortByName(List<CatalogComponent> components) {
    return components.stream()
        .sorted(Comparator.comparing(CatalogComponent::name))
        .toList();
}
```

O caso de uso real também verifica a integração repetida e a origem e o destino no sistema do produto, conforme [unit-tests.md](unit-tests.md); o exemplo mostra apenas a dependência por interface.

Essa regra trata contratos de comportamento e coleções. Tipos de valor e dados, como `String`, `boolean`, modelos, DTOs e documentos persistidos, continuam sendo tipos concretos nas assinaturas; não criar interfaces para cada componente de um `record`. Fábricas e configuração podem construir classes concretas e devem expor o contrato disponível da biblioteca, como `MongoOperations`, implementada pelo `MongoTemplate`, e `MongoClient`, que já é interface.

## Usar generics somente quando extremamente necessário

**SOMENTE QUANDO FOR EXTREMAMENTE NECESSÁRIO** criar métodos, classes ou interfaces próprias com parâmetros de tipo (`<T>`, `<R>` etc.). Preferir contratos específicos, com entradas e saídas que expressem a operação real.

Não criar um gateway, repositório, conversor ou adaptador base genérico para reutilizar código entre as coleções. Evitar `Object`, casts não verificados, `@SuppressWarnings("unchecked")`, `Class<T>`, tipos brutos (raw types), múltiplos parâmetros de tipo e abstrações que transfiram ao consumidor a escolha do tipo de resposta.

Evitar:

```java
public interface CatalogGateway<T> {
    <R> List<R> find(Query query, Class<R> type);

    T save(T document);
}
```

Preferir:

```java
public interface FindComponentUsagesGateway {
    ComponentUsages findUsages(String componentName);
}
```

O uso de tipos parametrizados exigidos por coleções e bibliotecas, como `List<CatalogComponent>` ou `MongoRepository<ComponentDocument, String>`, é permitido. Isso não autoriza criar novas abstrações genéricas.

## Converter com toDomain e fromDomain no próprio tipo de borda

**Não criar classes ou componentes Mapper.** Colocar as conversões nos `record` que representam requests, responses e documentos persistidos.

- `toDomain()`: método de instância que converte o objeto de borda para o domínio.
- `fromDomain(...)`: método de fábrica `static` no próprio tipo, que constrói o objeto de borda a partir do domínio.
- Implementar somente as direções necessárias; um request não precisa de uma fábrica de response artificial.
- Passar explicitamente o contexto necessário; não consultar banco ou relógio dentro da conversão.
- Conversões de objetos aninhados usam os métodos desses próprios tipos.

Usar `toDomain` e `fromDomain` em camelCase, sem criar interfaces genéricas `ToDomain<T>` ou `FromDomain<T>`.

Exemplo de request HTTP em `app/entrypoint/model`. Os nomes em snake_case do contrato são fixados com `@JsonProperty`, e a Bean Validation detecta campos obrigatórios ausentes, conforme [java.md](java.md):

```java
package com.nuclea.catalog.entrypoint.model;

public record CreateIntegrationRequest(
        @NotBlank String product,
        @NotBlank @JsonProperty("origin_id") String originId,
        @NotBlank @JsonProperty("destination_id") String destinationId,
        @NotBlank String mode,
        String protocol,
        String permission,
        String description) {

    public Integration toDomain() {
        return new Integration(
            product,
            originId,
            destinationId,
            IntegrationMode.fromValue(mode),
            protocol,
            permission,
            description);
    }
}
```

Exemplo de item de stack embutido no documento de `components`, em `app/gateway/mongo`. Cada item tem `version` **ou** `available_versions`, conforme o AGENTS.md:

```java
package com.nuclea.catalog.gateway.mongo;

public record StackItemDocument(
        String name,
        String version,
        @Field("available_versions") List<String> availableVersions) {

    public static StackItemDocument fromDomain(StackItem item) {
        return switch (item) {
            case StackItem.FixedVersion fixed -> new StackItemDocument(fixed.name(), fixed.version(), null);
            case StackItem.AvailableVersions available ->
                new StackItemDocument(available.name(), null, available.versions());
        };
    }

    public StackItem toDomain() {
        if (availableVersions == null) {
            return new StackItem.FixedVersion(name, version);
        }
        return new StackItem.AvailableVersions(name, availableVersions);
    }
}
```

O domínio nunca importa DTOs HTTP, documentos persistidos, Jackson ou Spring Data. Conversões preservam a forma de cada dado (versão fixa ou versões disponíveis, subtipo, permissão), a nulabilidade e o significado. Não converter versões para número, preencher lacunas ou descartar dados sem uma regra explícita.

## Criar gateways específicos por operação

Criar adaptadores por responsabilidade em `app/gateway/mongo`. Os métodos expressam operações específicas, como `insert`, `findByName`, `findUsages` e `search`, recebendo tipos do domínio e retornando tipos do domínio.

**Não expor um método genérico `List<Document> execute(Bson filter)` nem um método com `<T>` e `Class<T>`.** O consumidor não escolhe consultas arbitrárias nem tipos de resposta; essas decisões ficam no adaptador.

- Criar os índices exigidos pelas regras pela configuração da aplicação, em `app/config/mongo`: o único de `systems.product`, o de `components.stack.name` e `components.stack.version` e o único de `product`, `origin_id` e `destination_id` em `integrations`. Não criá-los manualmente nem pelos testes.
- Filtrar nome e versão do mesmo item de lista com `$elemMatch` (`Criteria.elemMatch`), conforme o AGENTS.md. Critérios separados casariam o nome de um item com a versão de outro.
- Configurar o cliente do MongoDB e seus timeouts em `app/config`, de forma explícita.
- Consultar no MongoDB só os documentos e campos necessários. Não carregar coleções inteiras em memória para filtrar no Java.
- Traduzir os erros conforme o contrato: a chave duplicada de um índice único é a recusa de uma regra do domínio (segundo sistema do produto, integração repetida, nome de componente em uso), não falha de banco; timeout e falha de conexão são falhas e preservam a causa.

## Manter dados sensíveis fora do código

Nunca colocar senhas, chaves ou credenciais em código, exemplos, arquivos versionados, logs, respostas HTTP, relatórios ou evidências. Usar variáveis de ambiente e propriedades tipadas no `app`, mantendo `.env` fora do Git e do contexto de build.

Exemplo para `.env.example`, somente com placeholders:

```env
SPRING_DATA_MONGODB_URI=mongodb://<USUARIO_FICTICIO>:<DB_PASSWORD_FICTICIA>@localhost:27017/catalog
```

Validar a configuração sem revelar seu valor:

```java
static void requireConfiguredUri(String uri) {
    if (uri == null || uri.isBlank()) {
        throw new IllegalArgumentException("SPRING_DATA_MONGODB_URI não configurada");
    }
}
```

Seguir integralmente [logs.md](logs.md), incluindo sanitização de mensagens do driver, exclusão de health checks e registro de falhas.

## Verificação

Ao implementar esses padrões, verificar os limites de tamanho, a coesão das responsabilidades, os contratos por interface, a necessidade de generics, as conversões locais e a localização das regras de domínio no `domain`. Mudanças de comportamento exigem testes significativos na camada adequada, conforme o `AGENTS.md`.

Para alterações somente nesta documentação, conferir exemplos, conteúdo, caminhos, links e `git diff --check`. Não afirmar que trechos ilustrativos foram compilados quando a validação foi apenas documental.

## Referências

- [Java: Record Classes](https://docs.oracle.com/en/java/javase/25/language/records.html).
- [Java: Sealed Classes](https://docs.oracle.com/en/java/javase/25/language/sealed-classes-interfaces.html).
- [Java: Java Collections Framework](https://docs.oracle.com/en/java/javase/25/core/java-collections-framework.html).
- [JDK 25: especificação de comentários de documentação (Javadoc)](https://docs.oracle.com/en/java/javase/25/docs/specs/javadoc/doc-comment-spec.html).
