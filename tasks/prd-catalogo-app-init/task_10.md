# Tarefa 10.0: Telas de sistema, integrações e busca

## Visão geral

Cria as telas de composição do produto (sistema), de integrações e de busca com filtros, sobre a fundação da tarefa 8.0. São as telas que lidam com versões: escolha restrita às versões disponíveis, pendências destacadas e origem da versão no resultado da busca. As telas usam hooks e componentes reais e só os `services/` simulados nos testes.

- **Onda:** 2. **Depende de:** 8.0. **Paralela com:** 2.0, 9.0 e 11.0 e com as ondas seguintes do backend.
- **Worktree:** `task/10-telas-sistema-integracoes-busca` em `../catalog-nuclea-worktrees/task-10`.
- **Entrega:** rotas `/products/:name/system`, `/products/:name/integrations` e `/search` funcionando; validações do frontend verdes.
- **Design de UI: uso obrigatório da skill `impeccable`.** Cada tela é planejada com a skill antes do código (`shape`) e fechada com `audit` e `polish`, seguindo o `PRODUCT.md` e o `DESIGN.md` da tarefa 8.0.

<skills>
### Conformidade com skills

- **`impeccable` (obrigatória, carregar antes de qualquer código de UI):**
  - execute `.agents/skills/impeccable/scripts/impeccable context` uma vez na worktree;
  - use `shape` no modo **Operate** para planejar a composição do sistema (escolha de versões e pendências), o formulário de integrações e a busca, inclusive a distinção visual da origem da versão, antes de codificar;
  - leia `reference/craft-floor.md` antes de cada edição de UI;
  - aplique `harden` e `onboard` aos estados vazio, carregando, erro e somente leitura e aos campos pendentes ou inválidos, e `clarify` aos rótulos e às mensagens;
  - feche com `audit` (acessibilidade WCAG 2.1 AA, teclado, responsividade) e `polish`, verificando as telas renderizadas com o frontend numa porta da faixa `51**`. Se o backend ainda não estiver na `main`, verifique os estados de carregamento, vazio e erro, e a verificação com dados fica para a `executar-qa`.
  - Não edite o `DESIGN.md` nesta tarefa, que roda em paralelo com 9.0 e 11.0. Registre no relatório da tarefa os padrões reutilizáveis novos, para consolidar com `extract` depois do merge da onda.
- `react`: estado da lista de componentes do sistema sem Effects para valores derivados; filtros da busca sincronizados com a query string.
- `executar-task`: executa esta tarefa na worktree indicada.
</skills>

<rules>
### Conformidade com o AGENTS.md e as rules

Leitura obrigatória do `AGENTS.md` e de todas as rules em `.agents/rules/`. As mais relevantes para esta tarefa:

- `react.md`: componentes com até 30 linhas e props explícitas; acesso ao backend só por hooks e `services/`; controles com estado e nome acessível (`aria-invalid` no campo pendente); Tailwind.
- `code-standards-frontend.md`: arquivos com até 100 linhas e funções com até 30.
- `unit-tests-frontend.md`: views com hooks e componentes reais e só `services/` simulado; a escolha restrita às versões disponíveis e a origem da versão são cenários prioritários; as recusas vêm de respostas simuladas, sem reimplementar regras do backend.
- `folder-structure.md`: `views/systems/`, `views/integrations/` e `views/search/`.

Desvios: nenhum.
</rules>

<requirements>
- Sistema: lista todos os componentes do sistema com a versão no produto; escolha da versão de cada tecnologia variável restrita às disponíveis; ao salvar, `POST` quando o produto ainda não tem sistema e `PATCH` com a lista completa quando ela mudou; pendências destacadas; `missing-version-choice` marca o campo pendente; `version-not-available` mostra as disponíveis; somente leitura com o produto desativado (RF8 a RF11, RF31, RF32, RF33).
- Integrações: lista e formulário com origem e destino entre os componentes do sistema, modo, protocolo pelo autocompletar, permissão quando há banco e descrição; edição que envia só os campos alterados; exclusão; recusas exibidas; somente leitura com o produto desativado (RF12 a RF15, RF31).
- Busca: filtros por produto, componente, tecnologia e versão, e "incluir desativados", sincronizados com a query string para a URL ser compartilhável; resultado com a origem da versão ("fixa no componente" ou "escolhida no produto"); estado vazio (RF28 a RF30).
</requirements>

## Subtarefas

- [x] 10.1 **Com a skill `impeccable`**: executar `context` e planejar com `shape` (modo Operate) as telas de sistema, integrações e busca, seguindo o `DESIGN.md` da tarefa 8.0.
- [x] 10.2 Criar `components/VersionChoiceSelect` e `components/VersionSourceBadge`.
- [x] 10.3 Criar o hook `useSystem` e `views/systems/SystemView` com os seus subcomponentes.
- [x] 10.4 Criar o hook `useIntegrations` e `views/integrations/IntegrationsView` com os seus subcomponentes.
- [x] 10.5 Criar o hook `useSearch` e `views/search/SearchView` com os seus subcomponentes.
- [x] 10.6 Registrar as rotas desta tarefa em `App.tsx`. Em conflito com 9.0 ou 11.0, manter as rotas das duas tarefas.
- [x] 10.7 **Com a skill `impeccable`**: `harden`, `clarify`, `audit` e `polish` das telas, com verificação das páginas renderizadas.
- [x] 10.8 Escrever os testes da tarefa e executar `npm run lint`, `npm run typecheck`, `npm run test` e `npm run build`, registrando a cobertura.

## Detalhes de implementação

- Rotas e conteúdo de cada tela: TechSpec, seção *Telas e rotas do frontend*.
- Lista completa do sistema no `PATCH` e pendências: seções *Alteração parcial (`PATCH`)* e *Modelos de dados* (`ProductSystem`); decisão D-23.
- Formatos e recusas: seção *Endpoints da API* (`/systems`, `/integrations` e `/search`) e `ProblemDetail` — envelope de erro (extensões `pending`, `available_versions`, `components` e `integrations`).
- Origem da versão: seção *Modelos de dados* (`SearchResult`, campo `source`).

## Critérios de aceitação relacionados

- CA-06
- CA-07
- CA-08
- CA-09
- CA-10
- CA-19
- CA-20
- CA-21
- CA-22

## Testes da tarefa

### Testes de unidade

- [x] TU-37 — `VersionChoiceSelect.test.tsx` e `VersionSourceBadge.test.tsx`: só versões disponíveis; campo pendente com `aria-invalid`; rótulos de origem.

### Testes de integração

- [x] TI-22 — `SystemView.test.tsx`: mostra todos os componentes; escolha restrita às disponíveis; salvar envia `PATCH` com a lista completa, inclusive os componentes não alterados; `422 missing-version-choice` marca o campo; `422 version-not-available` mostra as disponíveis; somente leitura com produto desativado; pendência após edição do componente destacada.
- [x] TI-23 — `IntegrationsView.test.tsx`: origem e destino listam só componentes do sistema; edição envia só os campos alterados; recusas exibidas.
- [x] TI-25 — `SearchView.test.tsx`: filtros na query string, resultado com origem da versão e estado vazio.

## Arquivos relevantes

- `frontend/src/views/systems/`
- `frontend/src/views/integrations/`
- `frontend/src/views/search/`
- `frontend/src/components/{VersionChoiceSelect,VersionSourceBadge}.tsx`
- `frontend/src/hooks/{useSystem,useIntegrations,useSearch}.ts`
- `frontend/src/App.tsx` (rotas)

## Relatório da tarefa

**Validações (em `frontend/`):** `npm run lint`, `npm run typecheck`, `npm run test` (20 arquivos, 126 testes; cobertura 98,6% linhas, 95,5% ramificações) e `npm run build` passaram. A verificação visual usou o frontend na porta 5101 e uma API simulada na 3101 (o backend ainda não expõe esses endpoints); a verificação com o backend real fica para a `executar-qa`.

**Decisões:**
- A pendência de versão é marcada por `pending_choices` (ao carregar) e por `pending[]`/`version-not-available` (ao salvar). O campo fica inválido enquanto mantiver o valor recusado; a tela não reimplementa a regra.
- O sistema grava com `POST` quando o produto não tem sistema e com `PATCH` da lista completa quando ela muda; o botão só habilita com mudança.
- Filtros da busca vivem na query string (`useSearchParams`); o formulário é reiniciado quando a URL muda.

**Padrões reutilizáveis novos, para consolidar com `extract` depois do merge da onda (sem edição do `DESIGN.md`):**
- `ActionButton` (primário, secundário e perigo; rótulo visível curto com `accessibleName` completo).
- `ChoiceField` e `TextInputField`: campos com `FormField`; campo inválido com borda e fundo de perigo e `aria-invalid`.
- `VersionSourceBadge`: selo de texto, verde para "escolhida no produto" e neutro para "fixa no componente".
- `ProductPageHeader`: título, sigla e navegação do produto (Produto, Sistema, Integrações, Desenho C4) com `aria-current`.
- `LoadingMessage` e `RetryAlert`: estados de carregamento e de erro com "Tentar novamente".
- Faixa de aviso de pendência (`PendingNotice`, tom de aviso) e exclusão com confirmação em linha.
- Possíveis colisões no merge com 9.0 e 11.0: nenhum arquivo compartilhado foi alterado além de `App.tsx` (rotas de 10.0 registradas) e `App.test.tsx`.
