# Tarefa 1.0: Fundação do backend: build Maven, infraestrutura do `app` e suporte aos testes

## Visão geral

Cria o backend do zero: reator Maven com os módulos `domain` e `app`, Maven Wrapper, separação das suítes por tag, cobertura com JaCoCo, documentação com REST Docs e Asciidoctor, MongoDB de desenvolvimento pelo `compose.yaml` e a infraestrutura do `app` que todas as funcionalidades usam: configuração, CORS, health sem logs, índices, sanitização de logs, tratamento comum de falha do banco e o algoritmo de JSON Merge Patch.

- **Onda:** 1. **Depende de:** nenhuma tarefa. **Paralela com:** 8.0.
- **Worktree:** `task/1-fundacao-backend` em `../catalog-nuclea-worktrees/task-1`.
- **Entrega:** `./mvnw verify` verde, com as quatro suítes configuradas, 100% de cobertura no `app` e o HTML da documentação gerado a partir do esqueleto. O `domain` termina esta tarefa sem código de produção.

<skills>
### Conformidade com skills

- `executar-task`: executa esta tarefa na worktree indicada.
- `executar-review` e `executar-qa`: aplicadas depois da integração das tarefas.
- `react` e `impeccable` não se aplicam (backend). `aws-ec2-lab` não se aplica: a implantação está fora do escopo (D-18).
</skills>

<rules>
### Conformidade com o AGENTS.md e as rules

Leitura obrigatória do `AGENTS.md` e de todas as rules em `.agents/rules/`. As mais relevantes para esta tarefa:

- `maven.md`: Wrapper `only-script` com `distributionSha256Sum`; Maven 3.10.3; `java.version=25` pelo parent; `modelVersion` 4.0.0; plugins com versão fixada; Surefire e Failsafe separados por tag; nenhum aviso em `./mvnw validate`; enforcer com JDK 25 e Maven 3.10.x.
- `unit-tests.md`: tags `integration` e `e2e`, Mockito como agente Java (`@{argLine}`), `argLine` vazia no POM raiz, JaCoCo com 100% de linhas e ramificações por módulo e `junit-platform.properties` com `ReplaceUnderscores`.
- `spring-rest-docs.md`: `asciidoctor-maven-plugin` com `process-asciidoc` na fase `verify`, `sourceDirectory` em `src/docs/asciidoc` e nenhuma anotação Swagger/OpenAPI.
- `logs.md`: sanitização da URI do MongoDB com `[REMOVIDO]`, `falha_banco` registrada uma vez no adaptador e health sem nenhum log.
- `java.md`, `code-standards.md` e `clean-architecture.md`: propriedades tipadas em `app/config/properties`, índices em `app/config/mongo`, `MongoOperations` nas assinaturas, classes com até 150 linhas e métodos com até 30.
- `folder-structure.md`: árvore de `backend/` e pacote-base `com.nuclea.catalog`.

Desvios: nenhum.
</rules>

<requirements>
- Restrições técnicas do PRD: Java 25 (JDK 25), Spring Boot 4.1.2, Maven pelo Wrapper e MongoDB (D-11, D-19 e D-20).
- Índices de todas as coleções criados pela aplicação na subida, nunca à mão nem pelos testes (`AGENTS.md`; reforço das regras de unicidade de RF8, RF15 e RF17).
- `SPRING_DATA_MONGODB_URI` mapeada para `spring.mongodb.uri`; `CATALOG_CORS_ALLOWED_ORIGINS` com padrão `http://localhost:5173`.
- Campos nulos ou vazios omitidos nas respostas (`NON_EMPTY` global, D-21).
- `PATCH` com JSON Merge Patch aceitando `application/merge-patch+json` (D-22).
- Falha de banco registrada como `ERROR` sanitizado e propagada como exceção de falha, nunca convertida em vazio ou `404`.
- `/actuator/health` exposto sem logs.
</requirements>

## Subtarefas

- [ ] 1.1 Criar o `backend/pom.xml` agregador (parent `spring-boot-starter-parent` 4.1.2, `java.version=25`, módulos `domain` e `app`, `spring-boot.run.skip` em `true` na raiz e `false` no `app`), `domain/pom.xml` (biblioteca, sem `spring-boot-maven-plugin`) e `app/pom.xml` (executável, dependência do `domain` por `${project.version}`).
- [ ] 1.2 Gerar o Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`, tipo `only-script`, Maven 3.10.3 com `distributionSha256Sum`), criar `.mvn/maven.config` e configurar o `maven-enforcer-plugin` (JDK 25, Maven 3.10.x).
- [ ] 1.3 Configurar as suítes: Surefire excluindo `integration,e2e`; Failsafe com `**/*IT.java` e `**/*Test.java` e grupos pela propriedade `it.groups` (padrão `integration,e2e`); Mockito como agente pelo goal `properties` do `maven-dependency-plugin`; JaCoCo por módulo (`prepare-agent`, `prepare-agent-integration` na fase `package`, `merge`, `report` e `check` na fase `verify`, com `COVEREDRATIO` 1.00 para `LINE` e `BRANCH`); `junit-platform.properties` nos dois módulos.
- [ ] 1.4 Configurar REST Docs e Asciidoctor: `spring-restdocs-mockmvc` em `test`, `asciidoctor-maven-plugin` com `spring-restdocs-asciidoctor` e `process-asciidoc` na fase `verify`. Criar `app/src/docs/asciidoc/index.adoc` incluindo um arquivo por recurso (`products.adoc`, `components.adoc`, `systems.adoc`, `integrations.adoc`, `dictionary.adoc`, `graph.adoc`, `search.adoc` e `errors.adoc`), cada um só com o título e o texto introdutório escrito à mão. As tarefas 5.0 e 6.0 preenchem esses arquivos, sem editar o índice.
- [ ] 1.5 Criar `backend/compose.yaml` (`mongo:8.0.<patch>` com a tag de patch vigente conferida no Docker Hub, porta 27017 e volume `catalog-mongo-data`), `Application.java` e `application.yml` (`spring.mongodb.uri: ${SPRING_DATA_MONGODB_URI:mongodb://localhost:27017/catalog}`, inclusão `non_empty` do Jackson com o nome da propriedade conferido na referência do Spring Boot 4.1, Actuator só com `health`, formato de log com timestamp e fuso, `DEBUG` do driver desligado).
- [ ] 1.6 Criar as propriedades tipadas (`CatalogProperties`, `MongoClientProperties` com `connect-timeout`, `server-selection-timeout` e `socket-timeout`, e `CorsProperties`), `MongoClientConfiguration` (timeouts por `MongoClientSettingsBuilderCustomizer` e log `INFO configuracao_mongo` sanitizado) e `WebConfiguration` (CORS para `GET`, `POST`, `PATCH` e `DELETE`, `Content-Type` com `application/merge-patch+json` e `Location` exposto).
- [ ] 1.7 Criar `MongoIndexConfiguration` com todos os índices de `components`, `systems`, `integrations` e `dictionary` (com `unique` onde especificado), log `INFO indices_confirmados` e `ERROR falha_indices` interrompendo a subida.
- [ ] 1.8 Criar `LogSanitizer` e o tratamento comum de falhas do driver para os gateways das tarefas 3.0 e 4.0: registra `ERROR falha_banco` uma vez, com recurso, operação, identificadores, `tipoErro`, `duracaoMs` e a mensagem original sanitizada, e lança a exceção de falha de banco preservando a causa. `DuplicateKeyException` fica fora desse tratamento: cada gateway a traduz para a exceção do domínio.
- [ ] 1.9 Garantir que chamadas a `/actuator/health` e aos seus subcaminhos, com ou sem query string, não gerem log em nenhum nível.
- [ ] 1.10 Criar `JsonMergePatch` (RFC 7396 sobre a árvore JSON; lista ou texto vazio remove o campo) em `entrypoint/model/patch` e registrar o tipo `application/merge-patch+json` na conversão de mensagens.
- [ ] 1.11 Criar o suporte de testes compartilhado no `app`: `MongoDBContainer` único por suíte, com a mesma imagem e tag do `compose.yaml` e `@ServiceConnection`; limpeza das coleções entre testes; configuração comum do REST Docs (`prettyPrint` e remoção de headers sem valor documental); descritores reutilizáveis do `ProblemDetail`.
- [ ] 1.12 Atualizar o `.gitignore` (`target/`, `node_modules/`, `dist/`, `coverage/`, `test-results/`, `playwright-report/` e `e2e/.env`) e conferir se os comandos e caminhos do `AGENTS.md` correspondem ao build criado.
- [ ] 1.13 Executar `./mvnw validate` (sem avisos), `./mvnw -pl app -am verify -Dit.groups=integration -Djacoco.haltOnFailure=false` e `./mvnw verify`, registrando os percentuais de cobertura por módulo.

## Detalhes de implementação

- Build, plugins e versões: TechSpec, seções *Abordagem de testes*, *Sequenciamento do desenvolvimento* (item 1 de *Ordem de construção*) e *Dependências técnicas*; decisões D-14, D-19 e D-20.
- MongoDB, timeouts, modos de falha, índices e CORS: seção *Pontos de integração* e coleções em *Modelos de dados* (`components`, `systems`, `integrations` e `dictionary`).
- Logs e health: seção *Monitoramento e observabilidade*.
- Omissão de campos vazios e semântica do `PATCH`: seções *Modelos de dados* (introdução) e *Alteração parcial (`PATCH`)*.
- A tradução das exceções para `ProblemDetail`, inclusive a falha de banco (`503 database-unavailable`), fica na tarefa 2.0, que mapeia a exceção de falha criada aqui.

## Critérios de aceitação relacionados

- CA-05
- CA-10
- CA-12

## Testes da tarefa

### Testes de unidade

- [ ] TU-27 — `LogSanitizerTest`: remove URIs `mongodb://usuario:<DB_PASSWORD_FICTICIA>@...` e `mongodb+srv://` e neutraliza quebras de linha.
- [ ] TU-39 — `JsonMergePatchTest`: os casos do apêndice A da RFC 7396 (campo ausente preserva, valor substitui, objeto mescla, lista substitui, `null` remove) e lista ou texto vazio removendo o campo.

### Testes de integração

- [ ] TI-09 — `MongoIndexConfigurationIT`: os índices da seção de coleções são criados na subida, com `unique` onde especificado.
- [ ] TI-10 — `MongoFailureIT`: com o container pausado, uma operação feita pelo tratamento comum de falhas gera `ERROR` sanitizado e lança a exceção de falha, sem virar vazio ou `404`.
- [ ] TI-11 — `HealthLoggingIT`: `GET /actuator/health`, com e sem query string, não gera log.

## Arquivos relevantes

- `backend/pom.xml`, `backend/domain/pom.xml`, `backend/app/pom.xml`
- `backend/mvnw`, `backend/mvnw.cmd`, `backend/.mvn/wrapper/maven-wrapper.properties`, `backend/.mvn/maven.config`
- `backend/compose.yaml`
- `backend/{domain,app}/src/test/resources/junit-platform.properties`
- `backend/app/src/main/java/com/nuclea/catalog/Application.java`
- `backend/app/src/main/java/com/nuclea/catalog/config/{WebConfiguration.java,properties/,mongo/}`
- `backend/app/src/main/java/com/nuclea/catalog/gateway/mongo/LogSanitizer.java` e o tratamento comum de falhas
- `backend/app/src/main/java/com/nuclea/catalog/entrypoint/model/patch/JsonMergePatch.java`
- `backend/app/src/main/resources/application.yml`
- `backend/app/src/docs/asciidoc/index.adoc` e os arquivos por recurso
- `backend/app/src/test/java/com/nuclea/catalog/{config,gateway/mongo,entrypoint}/` (suporte e testes)
- `.gitignore`, `AGENTS.md`
