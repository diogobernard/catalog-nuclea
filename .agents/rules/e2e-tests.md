# Regras para testes E2E do backend — API do catálogo

## Escopo e ambiente

Os E2E do backend validam jornadas HTTP completas da API do catálogo, da requisição até o MongoDB, e comprovam as [regras de domínio](../../AGENTS.md#regras-de-domínio) pela interface pública. Leia `AGENTS.md`, `java.md`, `maven.md`, `logs.md` e `unit-tests.md`. O contrato vem do [PRD](../../tasks/prd-catalogo-app-init/prd.md) e da TechSpec; não invente rotas, status, respostas ou regras de negócio.

Os testes E2E da interface, com Playwright, seguem [e2e-tests-frontend.md](e2e-tests-frontend.md). Esta rule trata somente da API.

- Use `@SpringBootTest(webEnvironment = RANDOM_PORT)` e um cliente HTTP real.
- Suba o MongoDB por Testcontainers, com a imagem em versão fixada. Conecte a aplicação com `@ServiceConnection` ou `@DynamicPropertySource`; não use o MongoDB de desenvolvimento, serviços compartilhados da máquina nem dados reais.
- Os índices, como o único de `systems.product`, devem ser criados pela própria configuração da aplicação, como em produção, e não pelo teste.
- Os testes preparam e limpam seus dados somente no banco descartável. Não altere `.env` nem arquivos versionados para preparar E2E.
- Os testes ficam em `backend/app/src/test/java/<pacote-base>/e2e/`, conforme [folder-structure.md](folder-structure.md). Marque cada classe com `@Tag("e2e")`: o Failsafe executa esses testes, o Surefire os exclui e a suíte de integração (tag `integration`) não os executa, conforme [unit-tests.md](unit-tests.md). Sem a tag, o teste não roda na suíte E2E.

## Jornadas

Cubra, pela API:

- **Produtos:** a criação retorna `201` com `Location`, e o GET dessa `Location` devolve o produto; a listagem inclui o produto criado; consulta de produto inexistente retorna `404`; edição e exclusão refletem nas consultas seguintes. Segmentação e subsegmentação gravam o termo do dicionário.
- **Componentes:** uma aplicação com uma tecnologia de versão fixa e outra com `available_versions` é gravada e devolvida nas duas formas; bancos e mensageria gravam `technology`, `kind` e `version`; o `_id` aparece como `name` no JSON; nome já existente é recusado.
- **Exclusão de componente em uso:** a exclusão é recusada, e a resposta lista os produtos e as integrações que usam o componente.
- **Sistemas:** um segundo sistema para o mesmo produto é recusado; componente inexistente é recusado; versão escolhida fora das disponíveis é recusada, e a resposta mostra as versões disponíveis; item com `available_versions` sem versão escolhida é recusado, indicando o campo pendente; o mesmo componente em dois produtos mantém a versão escolhida em cada um.
- **Integrações:** origem ou destino fora do sistema do produto é recusado; a mesma integração (produto, origem e destino) não é gravada duas vezes; integração com banco aceita só `read` ou `write`.
- **Dicionário:** as sugestões filtram pela categoria e pelo prefixo digitado (`post` sugere `postgres`); `postgresDB`, `postgres DB` e `POSTGRES` gravam `postgres`, não criam termo novo e passam a ser sinônimos; `DB2` grava `db2`; `postgis` não é associado a `postgres`; um termo novo passa a aparecer nas sugestões da sua categoria.
- **Grafo do produto:** os nós trazem os componentes do sistema com `type` e `info.kind`, e as arestas trazem as integrações com `description`, `mode` e `protocol`; produto inexistente retorna `404`.
- **Busca:** o filtro por atlante na versão 1 devolve só os produtos com atlante 1; o filtro por jboss devolve os produtos dos componentes com jboss em versão fixa e indica que a versão é fixa no componente; filtros combinados restringem o resultado.

Toda recusa por regra de domínio devolve o status definido na TechSpec e um `ProblemDetail` cujo `detail` diz o que impediu a ação e como resolver.

Um teste deve representar uma jornada observável. Verifique a resposta pública e, somente quando ela não bastar, o estado persistido pelo cliente do MongoDB, como os campos em snake_case ou os sinônimos gravados. Não use inspeção direta de arquivos como asserção.

## Legibilidade e segurança

- Use nomes de métodos em português, em `snake_case`, conforme `unit-tests.md`, e Given/When/Then ou Arrange/Act/Assert.
- Prepare os dados de cada teste pela própria API ou por fixtures do teste, com nomes de produto e componente exclusivos, já que o nome do componente é seu `_id`. Um teste não depende de dados criados por outro.
- Não use `Thread.sleep`; aguarde estados observáveis com timeout limitado.
- Use somente dados sintéticos e determinísticos. Nunca inclua credenciais ou strings de conexão em nomes, mensagens, logs ou relatórios.
- Não exija ordem de conclusão de requisições concorrentes. Ao testar duas gravações simultâneas da mesma integração ou do mesmo sistema, verifique apenas o resultado garantido pelo contrato: uma é gravada e a outra é recusada.

Execute `./mvnw -pl app -am verify -Dit.groups=e2e -Djacoco.haltOnFailure=false` dentro de `backend/` para as jornadas afetadas e, antes de concluir, o `./mvnw verify` completo, que executa todas as suítes e verifica a cobertura. Os dois exigem Docker. Informe resultado e limitações de ambiente; uma suíte que descobre zero testes não valida a mudança.
