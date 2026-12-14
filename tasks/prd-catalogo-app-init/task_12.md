# Tarefa 12.0: Testes E2E da interface

## Visão geral

Comprova pelo navegador, com frontend, backend e MongoDB reais, os fluxos críticos do PRD: cadastro, dicionário, desenho C4, exportação e busca. Cria o projeto `e2e/` com Playwright, o `webServer` que sobe backend e frontend em portas próprias, o `globalSetup` que apaga o banco `catalog-e2e` e as fixtures que criam os dados pela API.

- **Onda:** 6. **Depende de:** 7.0, 9.0, 10.0 e 11.0. **Paralela com:** nenhuma.
- **Worktree:** `task/12-e2e-interface` em `../catalog-nuclea-worktrees/task-12`.
- **Entrega:** as seis jornadas (`E2E-10` a `E2E-15`) passando no Chromium, sem repetição. É a única tarefa que usa as portas fixas `18080` e `15173` e o banco `catalog-e2e`.

<skills>
### Conformidade com skills

- `executar-task`: executa esta tarefa na worktree indicada.
- `executar-qa`: aplicada depois desta tarefa, valida CA-01 a CA-23 no navegador, inclusive acessibilidade e as metas de desempenho medidas manualmente.
- `react` e `impeccable` não se aplicam: a tarefa não altera a interface. Defeitos de acessibilidade encontrados pelos localizadores são corrigidos na tela correspondente, seguindo `react.md`.
</skills>

<rules>
### Conformidade com o AGENTS.md e as rules

Leitura obrigatória do `AGENTS.md` e de todas as rules em `.agents/rules/`. As mais relevantes para esta tarefa:

- `e2e-tests-frontend.md`: Playwright com TypeScript em `e2e/`, com `package.json` próprio; `webServer` com backend (`./mvnw -pl app -am spring-boot:run`) e frontend em portas próprias; banco `catalog-e2e` apagado no `globalSetup`, nunca o de desenvolvimento; dados criados pela API em fixtures (`test.extend`), com nomes exclusivos a partir de `testInfo`; localizadores por papel, rótulo e texto, nunca por classes do React Flow; sem `waitForTimeout`; downloads por `page.waitForEvent('download')`; `trace: 'on-first-retry'` e captura de tela em falhas; `retries` só no CI.
- `node.md`: npm com `package-lock.json` próprio; `dotenv` para `e2e/.env`, com `e2e/.env.example` versionado.
- `javascript-typescript.md` e `code-standards-frontend.md`: sem `any`, arquivos com até 100 linhas e funções com até 30.
- `tests-frontend.md`: poucas jornadas completas e de alto valor; nada de percorrer combinações já cobertas por testes de unidade ou de API.

Desvios: nenhum.
</rules>

<requirements>
- MongoDB do `backend/compose.yaml` em execução; backend na porta `18080` com `SPRING_DATA_MONGODB_URI=mongodb://localhost:27017/catalog-e2e` e `CATALOG_CORS_ALLOWED_ORIGINS=http://localhost:15173`; frontend na porta `15173` com `VITE_API_URL=http://localhost:18080`.
- Cadastro pela interface na ordem dicionário, produto, componentes, sistema e integrações (D-24).
- Cada critério de aceitação de interface tem ao menos uma jornada; ao menos uma jornada do dicionário é feita só pelo teclado.
- Somente dados sintéticos; nenhuma credencial ou string de conexão em nomes, logs, traces ou relatórios.
</requirements>

## Subtarefas

- [ ] 12.1 Criar o projeto `e2e/` com npm: `package.json` (script `test` com `playwright test`), `package-lock.json`, `playwright.config.ts` (Chromium, `baseURL` do frontend dos E2E, `webServer` do backend e do frontend, `trace: 'on-first-retry'`, captura de tela em falhas e `retries` só no CI), `global-setup.ts` (apaga `catalog-e2e`) e `.env.example` com as portas e a URI.
- [ ] 12.2 Criar `e2e/fixtures/catalog.ts` com um `APIRequestContext` apontado para o backend dos E2E, criando termos, produtos, componentes, sistemas e integrações com nomes derivados de `testInfo`.
- [ ] 12.3 Implementar `registration.spec.ts` (E2E-10 e E2E-11), com `test.step` nas etapas da jornada longa.
- [ ] 12.4 Implementar `dictionary.spec.ts` (E2E-12), com uma jornada só pelo teclado.
- [ ] 12.5 Implementar `c4-diagram.spec.ts` (E2E-13) e `export.spec.ts` (E2E-14), validando o conteúdo de cada arquivo baixado.
- [ ] 12.6 Implementar `search.spec.ts` (E2E-15).
- [ ] 12.7 Executar `npx playwright install chromium` e `npm test` dentro de `e2e/` com o MongoDB do compose em execução, registrando o resultado e confirmando que nenhum teste passou só numa repetição.

## Detalhes de implementação

- Jornadas e verificações: TechSpec, seção *Abordagem de testes*, *Testes E2E* (`E2E-10` a `E2E-15`) e a nota sobre os E2E da interface.
- Portas, banco e variáveis: seção *Pontos de integração* (linha *E2E da interface* e CORS) e `AGENTS.md` (*Testes E2E da interface*).
- Nomes e conteúdo esperados dos downloads: seção *Modelos de dados*, *Arquivos exportados (frontend)*.
- Ordem de cadastro das fixtures: seção *Ordem de cadastro*.
- Rotas e textos das telas: seção *Telas e rotas do frontend*; nomes acessíveis dos nós definidos na tarefa 11.0.

## Critérios de aceitação relacionados

- CA-01
- CA-02
- CA-03
- CA-04
- CA-07
- CA-11
- CA-12
- CA-14
- CA-15
- CA-16
- CA-17
- CA-18
- CA-19
- CA-20

## Testes da tarefa

### Testes E2E

- [ ] E2E-10 — UI `registration.spec.ts`: cadastra produto, componentes, sistema e integração pela interface, nessa ordem, e navega do produto ao sistema; a escolha de atlante mostra só as disponíveis, e salvar sem escolher indica o campo; nome em uso exibe a mensagem; editar só o rótulo do produto mantém as segmentações.
- [ ] E2E-11 — UI `registration.spec.ts`: exclusão de componente em uso exibe produtos e integrações.
- [ ] E2E-12 — UI `dictionary.spec.ts`: `post` sugere `postgres`; `POSTGRES` grava e exibe `postgres`; termo novo salvo passa a ser sugerido; uma jornada só pelo teclado.
- [ ] E2E-13 — UI `c4-diagram.spec.ts`: cada elemento com a forma C4 do tipo (nome acessível "nome (Forma)"); integração mostra descrição, modo e protocolo; clique abre o cadastro; link do produto abre o desenho; alternativa textual.
- [ ] E2E-14 — UI `export.spec.ts`: cada formato gera download com nome e extensão; assinatura PNG, raiz `<svg>`, JSON legível, `C4Container`, `flowchart`, `<mxfile>`, `workspace`, `@startuml`.
- [ ] E2E-15 — UI `search.spec.ts`: atlante 1 só produtos com 1; jboss indica "fixa no componente".

## Arquivos relevantes

- `e2e/package.json`, `e2e/package-lock.json`, `e2e/playwright.config.ts`, `e2e/global-setup.ts`, `e2e/.env.example`
- `e2e/fixtures/catalog.ts`
- `e2e/{registration,dictionary,c4-diagram,export,search}.spec.ts`
- `backend/compose.yaml` (MongoDB usado pelos E2E)
