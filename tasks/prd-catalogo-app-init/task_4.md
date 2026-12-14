# Tarefa 4.0: Sistemas, integrações, grafo e busca: casos de uso e gateways MongoDB

## Visão geral

Implementa no `domain` os casos de uso de sistemas, integrações, grafo e busca, com as portas de entrada, as portas de alteração parcial (`SystemPatch` e `IntegrationPatch`), os modelos do grafo e do resultado da busca e os montadores `ProductGraphAssembler` e `SearchResultAssembler`. No `app`, implementa os gateways MongoDB de `systems` e `integrations`, o gateway de usos de componente e o gateway de candidatos da busca. Os casos de uso usam fakes das portas da tarefa 2.0, inclusive as implementadas pela tarefa 3.0 (`FindProductGateway`, `FindComponentsGateway` e `FindDictionaryTermGateway`), e por isso não dependem dela.

- **Onda:** 3. **Depende de:** 2.0. **Paralela com:** 3.0 e com as tarefas de frontend ainda abertas.
- **Worktree:** `task/4-sistemas-integracoes-grafo-busca` em `../catalog-nuclea-worktrees/task-4`.
- **Entrega:** casos de uso e montadores testados com fakes, e gateways comprovados contra o MongoDB do Testcontainers; `./mvnw verify` verde. Controllers e composição ficam na tarefa 6.0.

<skills>
### Conformidade com skills

- `executar-task`: executa esta tarefa na worktree indicada.
- `react`, `impeccable` e `aws-ec2-lab` não se aplicam.
</skills>

<rules>
### Conformidade com o AGENTS.md e as rules

Leitura obrigatória do `AGENTS.md` e de todas as rules em `.agents/rules/`. As mais relevantes para esta tarefa:

- `clean-architecture.md`: regras 1 a 5, 9 e 10 decididas no `domain`; o gateway da busca só pré-filtra os candidatos, e o `SearchResultAssembler` decide a versão final e a origem (D-10); unicidade do sistema por produto e da integração reforçada por índice único; sem transações.
- `code-standards.md`: `$elemMatch` (`Criteria.elemMatch`) para nome e versão no mesmo item de lista; consultas só dos campos necessários, sem carregar coleções inteiras; gateways específicos por operação; `toDomain`/`fromDomain` nos documentos.
- `java.md`: `VersionSource` como enum com `switch` exaustivo; `ObjectId` exposto como texto hexadecimal; nulabilidade tratada na borda (item de sistema sem `version` nem `stack`).
- `logs.md`: falhas pelo tratamento comum da tarefa 1.0; `DuplicateKeyException` sem `ERROR`; sem `description` nos logs.
- `unit-tests.md` e `e2e-tests.md` (concorrência): fakes fiéis; nas gravações concorrentes, só o resultado garantido pelo contrato é verificado (uma gravada e outra recusada).

Desvios: nenhum.
</rules>

<requirements>
- Sistemas: um por produto; produto existente e ativo; regras 1 a 3 na criação e no `PATCH`; lista recebida comparada com a gravada (componentes a mais, a menos e alterados); componente com integrações no produto não sai do sistema; pendências calculadas na leitura e exigidas no próximo `PATCH`; escolhas obsoletas ignoradas na leitura e descartadas no salvamento; lista igual à gravada não grava (RF8 a RF11, RF32, RF33, regras 1 a 3, 9 e 10, D-03, D-04, D-23).
- Integrações: origem e destino no sistema do produto; integração não repetida, inclusive ao trocar o destino; permissão conforme banco; produto imutável; produto desativado somente leitura; `PATCH` só dos atributos enviados (RF12 a RF15, regras 4, 5 e 10, D-16).
- Usos de um componente: produtos cujo sistema o contém e integrações em que ele é origem ou destino (RF7).
- Grafo: nós com `type`, `kind`, versão no produto e tecnologias com `source`; arestas com `description`, `mode` e `protocol`; produto sem sistema devolve só o produto; pendência com versão ausente (RF21, RF22, RF24).
- Busca: filtros por produto, componente, tecnologia e versão combinados; versões fixas e escolhidas consideradas; origem de cada versão; desativados excluídos por padrão; `version` sem `technology` recusada; tecnologia sem termo devolve vazio sem consultar candidatos (RF28 a RF30, RF31).
</requirements>

## Subtarefas

- [x] 4.1 Criar os casos de uso de sistema em `usecase/system`: `CreateSystem`, `UpdateSystem` (com a porta `SystemPatch`), `FindSystem` e o retorno `SystemView` (sistema com as `PendingChoice`).
- [x] 4.2 Criar os casos de uso de integração em `usecase/integration`: `CreateIntegration`, `UpdateIntegration` (com a porta `IntegrationPatch`), `DeleteIntegration`, `FindIntegration` e `ListIntegrations`.
- [x] 4.3 Criar `model/graph` (`ProductGraph`, `GraphNode`, `GraphEdge`, `TechnologyVersion`, `VersionSource` e `ProductGraphAssembler`) e o caso de uso `FindProductGraph`.
- [x] 4.4 Criar `SearchResult`, `SearchResultItem` e `SearchResultAssembler` em `model/search` e o caso de uso `SearchCatalog`, que resolve a tecnologia no dicionário antes de consultar os candidatos.
- [x] 4.5 Criar `SystemDocument` e `MongoSystemGateway`: `insert` com o índice único traduzido para `SystemAlreadyExistsException`, `update` com `$set` de `components` só quando a lista muda (sem reescrever `product`), `findByProduct` e `findByComponent`.
- [x] 4.6 Criar `IntegrationDocument` e `MongoIntegrationGateway`: `exists`, `insert` e `update` com o índice único traduzido para `DuplicateIntegrationException`, `findById`, `findByProduct`, `findByProductAndComponent` e `delete`.
- [x] 4.7 Criar `MongoComponentUsagesGateway`, que consulta `systems` e `integrations` pelo nome do componente.
- [x] 4.8 Criar `MongoSearchCatalogGateway`, com agregação indexada e `$elemMatch` em `systems` e `components`, devolvendo `SearchCandidate` por tipos de leitura próprios. Os testes inserem os documentos de `components` no formato do `AGENTS.md`, sem depender do `ComponentDocument` da tarefa 3.0.
- [x] 4.9 Escrever os testes da tarefa e executar `./mvnw verify`, registrando a cobertura por módulo.

## Detalhes de implementação

- Portas de entrada, de alteração parcial e de saída: TechSpec, seção *Principais interfaces*.
- Validação do `PATCH` do sistema e ordem das escritas: seções *Alteração parcial (`PATCH`)* e *Ordem das escritas* (linha *Alterar o sistema*); decisão D-23.
- Ordem de cadastro e recusas por dependência ausente: seção *Ordem de cadastro*.
- Formatos: seção *Modelos de dados* (`ProductSystem`, `Integration`, `ComponentUsages`, `ProductGraph` e `SearchResult`) e coleções `systems` e `integrations`.
- Pré-filtro da busca e decisão no `domain`: seção *Endpoints da API*, `GET /search`, e decisão D-10.
- Os gateways usam o tratamento comum de falhas da tarefa 1.0; os índices já existem pela `MongoIndexConfiguration`.

## Critérios de aceitação relacionados

- CA-04
- CA-05
- CA-06
- CA-07
- CA-08
- CA-09
- CA-10
- CA-15
- CA-19
- CA-20
- CA-21
- CA-22

## Testes da tarefa

### Testes de unidade

- [x] TU-11 — `CreateSystemUseCaseTest`: recusa segundo sistema, produto inexistente e produto desativado.
- [x] TU-12 — `UpdateSystemUseCaseTest`: compara a lista recebida com a gravada; componente a mais inexistente ou sem a escolha recusado; componente a menos com integrações recusado; versão alterada de um componente preserva as escolhas dele e os demais componentes; pendência exigida; escolhas obsoletas descartadas; lista igual à gravada não grava; produto desativado.
- [x] TU-14 — `CreateIntegrationUseCaseTest`: recusa destino fora do sistema, integração repetida e produto desativado; propaga falha do gateway sem gravar.
- [x] TU-21 — `ProductGraphAssemblerTest`: nós com `type`, `kind` e tecnologias com `source`; arestas com `description`, `mode` e `protocol`; pendência com versão nula; produto sem sistema.
- [x] TU-22 — `SearchResultAssemblerTest`: atlante 1 só nos produtos com 1; jboss fixo com `source=component`; filtros combinados; componente sem produto; produto desativado excluído por padrão.
- [x] TU-23 — `SearchCatalogUseCaseTest`: `version` sem `technology` recusado; tecnologia sem termo devolve vazio sem consultar candidatos.
- [x] TU-38 — `UpdateIntegrationUseCaseTest`: altera só a `description`; `permission: null` em integração com banco recusada; troca do destino para fora do sistema recusada; repetição ignora a própria integração; produto desativado.
- [x] TU-25 (parte desta tarefa) — `SystemDocument`: conversões e item de sistema sem `stack`, sem campos nulos ou listas vazias no documento.
- [x] TU-41 (parte desta tarefa) — `changes(anterior, alterado)` de `SystemDocument` e `IntegrationDocument`: só os caminhos alterados entram no `Update`.

### Testes de integração

- [x] TI-03 — `MongoComponentUsagesGatewayIT`: encontra sistemas e integrações (origem e destino) que usam o componente.
- [x] TI-04 — `MongoSystemGatewayIT`: duas inserções concorrentes para o mesmo produto, uma gravada e outra recusada; item sem `stack` gravado sem o campo.
- [x] TI-05 — `MongoSystemGatewayIT`: o mesmo componente em dois produtos com versões de atlante diferentes.
- [x] TI-06 — `MongoIntegrationGatewayIT`: duas inserções concorrentes da mesma integração; `findByProductAndComponent`; `update` só da `description` preserva o restante; trocar o destino para uma ligação existente.
- [x] TI-08 — `MongoSearchCatalogGatewayIT`: `$elemMatch` não casa nome de um item com versão de outro; candidatos de atlante 1 e de jboss; componente sem sistema.
- [x] TI-26 — `MongoSystemGatewayIT`: `update` com a lista de componentes alterada; `update` com lista igual.

## Arquivos relevantes

- `backend/domain/src/main/java/com/nuclea/catalog/usecase/{system,integration,graph,search}/`
- `backend/domain/src/main/java/com/nuclea/catalog/model/{graph,search}/`
- `backend/domain/src/test/java/com/nuclea/catalog/{usecase,model}/{system,integration,graph,search}/`
- `backend/app/src/main/java/com/nuclea/catalog/gateway/mongo/` (`MongoSystemGateway`, `MongoIntegrationGateway`, `MongoComponentUsagesGateway`, `MongoSearchCatalogGateway`, `SystemDocument`, `IntegrationDocument` e os tipos de leitura da busca)
- `backend/app/src/test/java/com/nuclea/catalog/gateway/mongo/`
