# Tarefa 3.0: Dicionário, produtos e componentes: casos de uso e gateways MongoDB

## Visão geral

Implementa os casos de uso de dicionário, produtos e componentes no `domain`, com as portas de entrada e as portas de alteração parcial (`ProductPatch` e `ComponentPatch`), e os gateways MongoDB dessas três coleções no `app`, com os documentos e as conversões. Os casos de uso usam fakes das portas criadas na tarefa 2.0, inclusive as implementadas pela tarefa 4.0 (`FindSystemGateway` e `FindComponentUsagesGateway`), e por isso não dependem dela.

- **Onda:** 3. **Depende de:** 2.0. **Paralela com:** 4.0 e com as tarefas de frontend ainda abertas.
- **Worktree:** `task/3-dicionario-produtos-componentes` em `../catalog-nuclea-worktrees/task-3`.
- **Entrega:** casos de uso testados com fakes e gateways comprovados contra o MongoDB do Testcontainers; `./mvnw verify` verde. Controllers e composição ficam na tarefa 5.0.

<skills>
### Conformidade com skills

- `executar-task`: executa esta tarefa na worktree indicada.
- `react`, `impeccable` e `aws-ec2-lab` não se aplicam.
</skills>

<rules>
### Conformidade com o AGENTS.md e as rules

Leitura obrigatória do `AGENTS.md` e de todas as rules em `.agents/rules/`. As mais relevantes para esta tarefa:

- `clean-architecture.md`: porta de entrada e implementação de cada caso de uso no `domain`; um caso de uso não chama outro; o gateway lê e grava, e o domínio decide; unicidade verificada no caso de uso e reforçada pelo índice único, com `DuplicateKeyException` traduzida para a exceção do domínio.
- `code-standards.md`: gateways específicos por operação, sem método genérico; `toDomain`/`fromDomain` nos documentos, sem Mapper; consultas só dos documentos e campos necessários; `Update` só com os caminhos alterados.
- `java.md`: `@Id` no campo `name`, `@Field` em snake_case, nulabilidade tratada na borda (campo ausente lido como lista vazia, `active` ausente lido como `true`), injeção por construtor e `MongoOperations` nas assinaturas.
- `logs.md`: `INFO termo_criado` e `sinonimo_registrado`, `WARN documento_inesperado` na conversão, `falha_banco` pelo tratamento comum da tarefa 1.0 e nenhum `description` ou payload no log.
- `unit-tests.md`: fakes em memória fiéis aos contratos (Liskov); Mockito só para ausência de gravação e propagação de falha; testes `*IT` com a tag `integration`; 100% de linhas e ramificações nos dois módulos.

Desvios: nenhum.
</rules>

<requirements>
- Dicionário: sugestões por categoria e prefixo, com a correspondência exata primeiro e limite; criação explícita de termo; variação enviada à criação devolve o termo existente e registra o sinônimo; chave em uso na categoria ou na categoria-par recusada; chave duplicada concorrente devolve o existente (RF16 a RF20, D-06, D-07).
- Produtos: criação com segmentações normalizadas e sigla única; consulta; listagem sem os desativados por padrão; `PATCH` que altera só os atributos enviados, inclusive `active`, sem gravar quando nada muda; sigla imutável; sem exclusão (RF1, RF2, RF31, D-01, D-02).
- Componentes: criação com valores controlados resolvidos e nome único; consulta; listagem por tipo; `PATCH` com a stack completa comparada com a gravada; versão escolhida por algum produto não pode ser removida (`chosen-version-in-use`); exclusão recusada quando há usos, informando produtos e integrações (RF3 a RF7, RF32, D-03).
- Sinônimos registrados depois da gravação principal, conforme a ordem das escritas.
- Gateways gravando sem campos nulos ou vazios e, no `PATCH`, só os caminhos alterados com `$set` e `$unset` (D-21, D-22).
</requirements>

## Subtarefas

- [ ] 3.1 Criar os casos de uso do dicionário em `usecase/dictionary`: `SuggestTerms` (`TermQuery`), `CreateTerm` (`NewTerm` e `TermCreation` com `created`/`matched`), `FindTerm` e `ListTerms`.
- [ ] 3.2 Criar os casos de uso de produto em `usecase/product`: `CreateProduct`, `UpdateProduct` (com a porta `ProductPatch`), `FindProduct` e `ListProducts`.
- [ ] 3.3 Criar os casos de uso de componente em `usecase/component`: `CreateComponent`, `UpdateComponent` (com a porta `ComponentPatch` e a leitura dos sistemas que usam o componente), `FindComponent`, `ListComponents`, `DeleteComponent` e `FindComponentUsages`.
- [ ] 3.4 Criar `DictionaryTermDocument` e `MongoDictionaryGateway`: busca exata por `match_keys`, sugestão por prefixo escapado, `insert` e `addSynonym` com `$addToSet` e recálculo de `match_keys`.
- [ ] 3.5 Criar `ProductDocument` e `MongoProductGateway`: `insert` com sigla duplicada traduzida para `ProductNameInUseException`, `update(anterior, alterado)` só com os caminhos alterados, `findByName` e `list(includeInactive)`.
- [ ] 3.6 Criar `ComponentDocument`, `StackItemDocument` e `MongoComponentGateway`: `insert` com `_id` duplicado traduzido para `ComponentNameInUseException`, `update` só com os caminhos alterados, `findByName`, `findByNames`, `list(type)` e `delete`.
- [ ] 3.7 Implementar em cada documento `changes(anterior, alterado)`, que monta o `Update` (lista alterada inteira no seu caminho e `$unset` do campo removido ou da lista que ficou vazia), e as conversões sem campos nulos ou vazios.
- [ ] 3.8 Escrever os testes da tarefa e executar `./mvnw verify`, registrando a cobertura por módulo.

## Detalhes de implementação

- Portas de entrada e de alteração parcial: TechSpec, seção *Principais interfaces*.
- Fluxo de gravação e de alteração parcial: seção *Visão dos componentes* (*Fluxo de dados de uma gravação* e *Fluxo de uma alteração parcial*).
- Ordem das escritas e tratamento da concorrência na criação de termo: seção *Ordem das escritas*.
- Contratos e respostas esperadas: seção *Endpoints da API* (`/products`, `/components` e `/dictionary`) e *Modelos de dados* (coleções `products`, `components` e `dictionary`).
- Os gateways usam o tratamento comum de falhas da tarefa 1.0, e os índices já existem pela `MongoIndexConfiguration`.
- Os testes `*IT` usam o suporte de Testcontainers da tarefa 1.0 e não criam índices.

## Critérios de aceitação relacionados

- CA-01
- CA-02
- CA-03
- CA-04
- CA-08
- CA-11
- CA-12
- CA-14
- CA-21
- CA-22
- CA-23

## Testes da tarefa

### Testes de unidade

- [ ] TU-02 — `CreateProductUseCaseTest`: grava produto com segmentações normalizadas e recusa sigla em uso.
- [ ] TU-03 — `UpdateProductUseCaseTest`: altera só o `label`; `PATCH` sem mudança não grava; desativa e reativa; recusa produto inexistente.
- [ ] TU-06 — `CreateComponentUseCaseTest`: recusa nome em uso e resolve valores controlados antes de gravar.
- [ ] TU-07 — `DeleteComponentUseCaseTest`: recusa componente em sistema ou integração, informando os usos; exclui componente livre.
- [ ] TU-08 — `UpdateComponentUseCaseTest`: altera só a `description`; stack completa com uma versão a mais no atlante preserva o `jboss`; recusa stack sem uma versão escolhida; aceita tecnologia a mais com `available_versions`; aceita mudar versão fixa.
- [ ] TU-19 — `CreateTermUseCaseTest`: cria termo; variação devolve o existente e registra sinônimo; chave em uso na categoria-par; chave duplicada concorrente devolve o existente.
- [ ] TU-20 — `SuggestTermsUseCaseTest`: prefixo pela forma compacta, exato primeiro, limite respeitado.
- [ ] TU-25 (parte desta tarefa) — `ComponentDocument`, `StackItemDocument`, `ProductDocument` e `DictionaryTermDocument`: conversões, `active` ausente lido como `true`, lista vazia convertida em campo ausente e campo ausente lido como lista vazia.
- [ ] TU-41 (parte desta tarefa) — `changes(anterior, alterado)` de `ProductDocument` e `ComponentDocument`: só os caminhos alterados entram no `Update`.

### Testes de integração

- [ ] TI-01 — `MongoProductGatewayIT`: insere, consulta e altera; `update` só do `label` preserva uma `segmentation` alterada direto no banco entre a leitura e a gravação; sigla duplicada vira `ProductNameInUseException`; lista sem desativados por padrão.
- [ ] TI-02 — `MongoComponentGatewayIT`: grava e lê as duas formas de stack e os três formatos de `info`; `update` só de `info.language.version` preserva o restante do documento; `$unset` de `description`; stack vazia não gravada; `_id` duplicado vira `ComponentNameInUseException`.
- [ ] TI-07 — `MongoDictionaryGatewayIT`: busca exata por `match_keys`, prefixo escapado (`c++`), `addSynonym` idempotente com atualização de `match_keys`, índice único entre termos.

## Arquivos relevantes

- `backend/domain/src/main/java/com/nuclea/catalog/usecase/{dictionary,product,component}/`
- `backend/domain/src/test/java/com/nuclea/catalog/usecase/{dictionary,product,component}/`
- `backend/app/src/main/java/com/nuclea/catalog/gateway/mongo/` (`MongoDictionaryGateway`, `MongoProductGateway`, `MongoComponentGateway` e os documentos `DictionaryTermDocument`, `ProductDocument`, `ComponentDocument` e `StackItemDocument`)
- `backend/app/src/test/java/com/nuclea/catalog/gateway/mongo/`
