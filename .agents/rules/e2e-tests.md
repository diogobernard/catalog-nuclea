# Regras para testes E2E — API do benchmark de pagamentos

## Escopo e ambiente

Os E2E validam jornadas HTTP completas dos 12 endpoints funcionais sobre os quatro bancos. Eles comprovam a **correção** exigida antes da carga; não medem desempenho. Leia
`AGENTS.md`, `java.md`, `gradle.md` ou `maven.md`, `logs.md` e `unit-tests.md`. O contrato vem da
[especificação](../../docs/plano_benchmark_bancos.md), do PRD e da TechSpec; não invente
respostas ou regras de negócio.

- Use `@SpringBootTest(webEnvironment = RANDOM_PORT)` e um cliente HTTP real.
- Os E2E usam por Testcontainers as **mesmas imagens e versões fixadas** do Docker Compose:
  MongoDB standalone, Cassandra em um nó com `replication_factor = 1`, DynamoDB Local e
  PostgreSQL. Sem réplicas, sem cache e sem pooler.
- Configure conexões com `@DynamicPropertySource`; não use os containers do benchmark, serviços
  compartilhados da máquina ou dados de execuções medidas.
- Os testes preparam e limpam seus dados somente nos bancos descartáveis. Não altere
  `docker-compose.yml`, `.env`, datasets versionados ou relatórios para preparar E2E.
- A tarefa Gradle é `:app:e2eTest` e seleciona a tag `e2e`. `:app:loadTest` executa uma
  simulação Gatling avulsa contra um ambiente já iniciado. A carga oficial é orquestrada pela
  CLI `benchmark rodada`; não misture essas jornadas na suíte E2E nem use E2E como evidência de
  desempenho.

## Jornadas

O contrato é idêntico entre bancos: parametrize as jornadas pelos quatro bancos (`mongo`,
`cassandra`, `dynamodb`, `postgres`) e, quando aplicável, pelas variantes. Cubra:

- POST retorna `201`, o corpo persistido e `Location`; o GET dessa `Location` devolve o mesmo
  pagamento. Repetição com conteúdo idêntico retorna `200`; mesmo `paymentId` com conteúdo
  diferente retorna `409`.
- GET por ID existente retorna `200` com o objeto completo; inexistente, `404`; ID inválido,
  `400`.
- Listagem com intervalo `[from, to)`: registro exatamente em `from` incluído e exatamente em
  `to` excluído, inclusive em fronteiras de mês. Cubra o `BETWEEN` inclusivo do DynamoDB Local.
- Ordenação `createdAt DESC, paymentId DESC`, com registros de mesmo `createdAt` desempatados
  pela chave normalizada de UUID, igual nos quatro bancos.
- Paginação por cursor sem duplicar nem omitir registros em dados estáticos, atravessando
  meses e buckets; cursor incompatível com outros filtros retorna `400`.
- `limit` padrão 50 e máximo 100; `from >= to`, datas inválidas e `limit` fora da faixa
  retornam `400`; lista vazia é `200`.
- Variantes de buckets `N=1`, `N=4` e `N=16` para Cassandra e DynamoDB Local, com o mesmo
  resultado lógico para a mesma consulta.
- PostgreSQL baseline e particionado, incluindo o `payment_locator` e a unicidade global de
  `payment_id` na variante particionada.
- Cassandra: o POST grava só a tabela principal `payments` (GET por ID já responde); a listagem
  só enxerga o pagamento depois de `POST /admin/cassandra/projection`. Falha da projeção é
  contada, mantém o pagamento `PENDING` e é refeita na próxima execução.
- Mesmo dataset de fixture produz as mesmas respostas nos quatro bancos.

Um teste deve representar uma jornada observável. Verifique resposta pública e estado
persistido pelo cliente do banco somente quando necessário para validar projeções, locator ou
reconciliação. Não use inspeção direta de arquivos como asserção.

## Legibilidade e segurança

- Use nomes de métodos em português, em `snake_case`, conforme `unit-tests.md`,
  Given/When/Then ou Arrange/Act/Assert e `createdAt` fixos gerados pela fixture, nunca o
  horário atual.
- Não use `Thread.sleep`; aguarde estados observáveis, como a visibilidade do GSI no DynamoDB
  Local, com timeout limitado.
- Use somente dados sintéticos e determinísticos. Nunca inclua credenciais ou strings de
  conexão em nomes, mensagens, logs ou relatórios.
- Não exija ordem de conclusão de requisições concorrentes; teste concorrência de IDs
  duplicados separadamente, verificando apenas o resultado garantido pelo contrato.

Execute `./gradlew :app:e2eTest` para as jornadas afetadas. Informe resultado e limitações de
ambiente; uma suíte que descobre zero testes não valida a mudança.
