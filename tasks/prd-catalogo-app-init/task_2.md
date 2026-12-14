# Tarefa 2.0: Núcleo do domínio: modelos, regras, exceções, portas de saída e tradução de erros

## Visão geral

Cria no `domain` os contratos que todas as áreas do backend compartilham: modelos com suas invariantes, regras de domínio aplicadas pelos próprios modelos, normalização do dicionário, `ControlledValueResolver`, **todas** as exceções do domínio e **todas** as portas de saída. No `app`, cria a tradução de cada exceção para `ProblemDetail`. Assim, as tarefas 3.0 e 4.0 podem rodar em paralelo, testando os seus casos de uso com fakes das portas da outra área, e as tarefas 5.0 e 6.0 não editam o tratamento de erros.

- **Onda:** 2. **Depende de:** 1.0. **Paralela com:** 9.0, 10.0 e 11.0.
- **Worktree:** `task/2-nucleo-dominio` em `../catalog-nuclea-worktrees/task-2`.
- **Entrega:** `domain` com modelos, políticas, exceções e portas, coberto 100% por testes de unidade; `ApiExceptionHandler` completo no `app`; `./mvnw verify` verde.

<skills>
### Conformidade com skills

- `executar-task`: executa esta tarefa na worktree indicada.
- `react`, `impeccable` e `aws-ec2-lab` não se aplicam.
</skills>

<rules>
### Conformidade com o AGENTS.md e as rules

Leitura obrigatória do `AGENTS.md` e de todas as rules em `.agents/rules/`. As mais relevantes para esta tarefa:

- `clean-architecture.md`: o `domain` não importa Spring, Spring Data, driver nem Jackson; invariantes ficam nos modelos; portas de saída descrevem o que o caso de uso precisa, sem `Query`, `Criteria` nem `<T>`; exceções sem `HttpStatus`; a tradução para HTTP fica em `app/entrypoint/handlers`.
- `java.md`: `sealed` para `StackItem` e `ComponentInfo`; enums com `switch` exaustivo, sem `default`; records com cópia de listas no construtor compacto; versões como texto, comparadas por igualdade; `Locale.ROOT` na normalização; `Optional` só em retorno; nenhum nome totalmente qualificado (`CatalogComponent` e `ProductSystem`, nunca `Component` e `System`).
- `code-standards.md`: classes com até 150 linhas, métodos com até 30, até três parâmetros (records de contrato são exceção), constantes para formatos e sufixos (`IGNORED_SUFFIXES`), nenhum Mapper nem gateway genérico, comentário só para decisões como a lista de sufixos.
- `unit-tests.md`: testes sem Spring, nomes em `snake_case` em português, valores de referência fixos para a normalização e 100% de linhas e ramificações no `domain`.
- `logs.md`: recusas previstas no contrato (`400`, `404`, `409` e `422`) não geram `ERROR` nem stack trace; `erro_inesperado` só para exceções não mapeadas; a resposta `503` nunca repassa a mensagem do driver.

Desvio justificado: as exceções lançadas só pelos casos de uso e pelos gateways (por exemplo `ProductNameInUseException` e `SystemAlreadyExistsException`) são criadas aqui, antes dos casos de uso, para que 3.0 e 4.0 não as dupliquem em paralelo. O `detail` de cada uma é contrato do `ProblemDetail`, então elas têm teste da mensagem no `domain`, o que mantém o módulo em 100% de cobertura.
</rules>

<requirements>
- Produto com sigla imutável no formato `^[a-z0-9-]+$`, `label`, segmentações e `active`; produto desativado exige recusa ao alterar sistema e integrações (RF1, RF31, D-01, D-02).
- Componente com `type` × `info.kind` válidos, nome no formato `^[a-z0-9][a-z0-9._-]*$`, linguagem e stack com `version` **ou** `available_versions` (ao menos uma, sem repetição), e banco e mensageria com tecnologia, subtipo e versão (RF3 a RF6, D-15).
- Sistema aplicando as regras 1 a 3 do `AGENTS.md`, comparação da lista recebida com a gravada, pendências e escolhas obsoletas (RF8 a RF11, RF32 e RF33).
- Integração com modo `sync`/`async`, permissão obrigatória só com banco e origem diferente do destino; sistema verificando a regra 4 (RF12 a RF14, D-16).
- Normalização do dicionário pelas formas compacta e sem sufixo, `match_keys`, sinônimos e chave derivada do rótulo, sem similaridade de texto (RF16 a RF20, D-05, D-06).
- `ControlledValueResolver` resolvendo cada valor controlado pelas categorias do campo e devolvendo os sinônimos a registrar, com recusa `unknown-term` sem correspondência (regra 6, D-07).
- Tradução de cada exceção para o status, o `code`, o `detail` e as extensões da tabela de `ProblemDetail` (D-08).
</requirements>

## Subtarefas

- [x] 2.1 Criar `model/product`: `Product`, com validação da sigla e a regra de produto ativo (`ProductInactiveException`).
- [x] 2.2 Criar `model/component`: `CatalogComponent`, `ComponentType`, `ComponentKind`, `ComponentInfo` (`ApplicationInfo`, `ResourceInfo` e `ExternalInfo`), `Language`, `StackItem` (`FixedVersion` e `AvailableVersions` com `requireAvailable`) e `ComponentUsages`, com `controlledValues()`, `withResolvedValues(...)`, `stackChanges(...)` e `removedChosenVersions(...)`.
- [x] 2.3 Criar `model/system`: `ProductSystem`, `SystemComponent`, `ChosenVersion` e `PendingChoice`, com `requireConsistentWith(...)` (regras 1 a 3, incluindo componente repetido), `removedComponents(...)`, `withoutObsoleteChoices(...)`, `pendingChoices(...)` e `requireContains(...)` (regra 4).
- [x] 2.4 Criar `model/integration`: `Integration`, `IntegrationMode`, `Permission` e `IntegrationKey`, com `requirePermissionFor(...)` e a recusa de origem igual ao destino.
- [x] 2.5 Criar `model/dictionary`: `DictionaryTerm`, `DictionaryCategory`, `TermNormalizer` (formas de comparação e `matchKeys`), a correspondência por `match_keys` e sinônimos (`TermMatcher`), `DictionaryKey` (derivação e formato) e `ControlledValue`.
- [x] 2.6 Criar `usecase/validations/ControlledValueResolver` e o resultado `Resolution`, consultando `framework` e `technology` juntas no item de stack.
- [x] 2.7 Criar em `model/search` os tipos da porta de busca (`SearchFilters` e `SearchCandidate`), sem regras: a recusa de `version` sem `technology` fica no caso de uso da tarefa 4.0.
- [x] 2.8 Criar todas as exceções de `domain/exception` correspondentes aos códigos `404`, `409` e `422` da tabela de `ProblemDetail`, cada uma com o `detail` em português (o que impediu a ação e como resolver) e os dados das extensões.
- [x] 2.9 Criar todas as portas de saída de `domain/gateway` listadas em *Principais interfaces*, cada uma em arquivo próprio e com os tipos do domínio.
- [x] 2.10 Criar `ApiExceptionHandler` e `ProblemDetails` em `app/entrypoint/handlers`, cobrindo todos os códigos: `400 invalid-request` (JSON malformado, Bean Validation e `IllegalArgumentException` de invariante, com `errors[]`), as recusas do domínio, `503 database-unavailable` (exceção de falha da tarefa 1.0) e `erro_inesperado`. Dividir em classes coesas se passar de 150 linhas. Os tipos de resposta usados nas extensões (`usages`, `pending`, `integrations[]`) ficam em `entrypoint/model` e serão reutilizados pelas tarefas 5.0 e 6.0.
- [x] 2.11 Escrever os testes da tarefa e executar `./mvnw verify`, registrando a cobertura por módulo.

## Detalhes de implementação

- Componentes e pacotes do `domain`: TechSpec, seção *Visão dos componentes* (tabela do módulo `domain`).
- Assinaturas de portas e políticas: seção *Principais interfaces* (portas de saída e *Políticas e regras do domínio*).
- Algoritmo de normalização, sinônimos e sugestão: seção *Principais interfaces*, bloco *Normalização do dicionário (`TermNormalizer`)*.
- Campos, formatos e variantes: seção *Modelos de dados* (`Product`, `CatalogComponent`, `ComponentUsages`, `ProductSystem`, `Integration` e `DictionaryTerm`).
- Códigos, status e extensões: seção *Modelos de dados*, `ProblemDetail` — envelope de erro.
- Comparação de listas e campos imutáveis no `PATCH`: seção *Alteração parcial (`PATCH`)* e decisões D-22 e D-23.

## Critérios de aceitação relacionados

- CA-01
- CA-02
- CA-03
- CA-04
- CA-05
- CA-06
- CA-07
- CA-08
- CA-09
- CA-10
- CA-12
- CA-13
- CA-14
- CA-21
- CA-22
- CA-23

## Testes da tarefa

### Testes de unidade

- [x] TU-01 — `ProductTest`: aceita sigla `pcr` e recusa sigla com maiúscula, espaço ou vazia.
- [x] TU-04 — `AvailableVersionsTest`: aceita versão disponível e recusa a 4 com a mensagem das disponíveis.
- [x] TU-05 — `CatalogComponentTest`: aplicação com item fixo e item com `available_versions`; recusa item com as duas formas ou nenhuma, lista vazia ou repetida, e `kind` incompatível com `type`.
- [x] TU-09 — `ProductSystemTest`: regras 1 a 3 (componente inexistente, repetido, versão fora, escolha ausente) na ordem definida.
- [x] TU-10 — `ProductSystemPendingChoicesTest`: calcula pendências e ignora escolhas obsoletas.
- [x] TU-13 — `IntegrationTest`: permissão obrigatória com banco e proibida sem banco; origem diferente do destino.
- [x] TU-15 — `TermNormalizerTest` (parametrizado): `postgresDB`, `postgres DB`, `POSTGRES` → `postgres`; `DB2` → `db2`; `log4j` intacto; `db` sozinho não vira vazio.
- [x] TU-16 — `TermMatcherTest`: correspondência por `match_keys` e sinônimos; `postgis` não corresponde a `postgres`.
- [x] TU-17 — `DictionaryKeyTest`: deriva `spring-boot` de "Spring Boot"; recusa derivação vazia; valida `^[a-z0-9-]+$`.
- [x] TU-18 — `ControlledValueResolverTest`: resolve variações, lista sinônimos novos só quando o texto difere, recusa valor sem termo, consulta `framework` e `technology` no item de stack.
- [x] TU-26 — `ApiExceptionHandlerTest`: cada exceção do domínio vira o status, o `code`, o `detail` e as extensões da tabela; falha de banco vira `503` sem mensagem do driver.
- [x] Complemento sem ID na TechSpec: teste do `detail` e dos dados de contexto de cada exceção que nenhum modelo desta tarefa lança.

## Arquivos relevantes

- `backend/domain/src/main/java/com/nuclea/catalog/model/{product,component,system,integration,dictionary,search}/`
- `backend/domain/src/main/java/com/nuclea/catalog/usecase/validations/`
- `backend/domain/src/main/java/com/nuclea/catalog/exception/`
- `backend/domain/src/main/java/com/nuclea/catalog/gateway/`
- `backend/domain/src/test/java/com/nuclea/catalog/{model,usecase/validations,exception}/`
- `backend/app/src/main/java/com/nuclea/catalog/entrypoint/handlers/`
- `backend/app/src/main/java/com/nuclea/catalog/entrypoint/model/` (tipos das extensões)
- `backend/app/src/test/java/com/nuclea/catalog/entrypoint/handlers/`
