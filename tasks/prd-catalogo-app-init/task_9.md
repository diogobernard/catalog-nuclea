# Tarefa 9.0: Telas de produtos, componentes e dicionário

## Visão geral

Cria as telas de cadastro de produtos, componentes e dicionário sobre a fundação da tarefa 8.0: listas, formulários com autocompletar, detalhes com edição que envia só os campos alterados, ativação e desativação de produto, usos e exclusão de componente e criação de termos. As telas usam hooks e componentes reais e só os `services/` simulados nos testes.

- **Onda:** 2. **Depende de:** 8.0. **Paralela com:** 2.0, 10.0 e 11.0 e com as ondas seguintes do backend.
- **Worktree:** `task/9-telas-produtos-componentes-dicionario` em `../catalog-nuclea-worktrees/task-9`.
- **Entrega:** rotas `/products`, `/products/new`, `/products/:name`, `/components`, `/components/new`, `/components/:name` e `/dictionary` funcionando; validações do frontend verdes.
- **Design de UI: uso obrigatório da skill `impeccable`.** Cada tela é planejada com a skill antes do código (`shape`) e fechada com `audit` e `polish`, seguindo o `PRODUCT.md` e o `DESIGN.md` da tarefa 8.0.

<skills>
### Conformidade com skills

- **`impeccable` (obrigatória, carregar antes de qualquer código de UI):**
  - execute `.agents/skills/impeccable/scripts/impeccable context` uma vez na worktree;
  - use `shape` no modo **Operate** para planejar as listas, os formulários (inclusive o editor de stack nas duas formas) e os detalhes antes de codificar;
  - leia `reference/craft-floor.md` antes de cada edição de UI;
  - aplique `harden` e `onboard` aos estados vazio, carregando e de erro, à confirmação da desativação e à exclusão recusada, e `clarify` aos rótulos e às mensagens;
  - feche com `audit` (acessibilidade WCAG 2.1 AA, teclado, responsividade) e `polish`, verificando as telas renderizadas com o frontend numa porta da faixa `51**`. Se o backend ainda não estiver na `main`, verifique os estados de carregamento, vazio e erro, e a verificação com dados fica para a `executar-qa`.
  - Não edite o `DESIGN.md` nesta tarefa, que roda em paralelo com 10.0 e 11.0. Registre no relatório da tarefa os padrões reutilizáveis novos, para consolidar com `extract` depois do merge da onda.
- `react`: componentes pequenos, hooks por recurso, estado de formulário sem Effects para valores derivados.
- `executar-task`: executa esta tarefa na worktree indicada.
</skills>

<rules>
### Conformidade com o AGENTS.md e as rules

Leitura obrigatória do `AGENTS.md` e de todas as rules em `.agents/rules/`. As mais relevantes para esta tarefa:

- `react.md`: componentes com até 30 linhas e props explícitas; acesso ao backend só por hooks e `services/`; formulários acessíveis, operáveis por teclado; Tailwind.
- `code-standards-frontend.md`: arquivos com até 100 linhas e funções com até 30; subcomponentes por tela.
- `unit-tests-frontend.md`: testes de views com hooks e componentes reais e só `services/` simulado; sem reimplementar regras do backend (a recusa vem da resposta simulada); sem verificar classes do Tailwind nem snapshots.
- `folder-structure.md`: `views/products/`, `views/components/` e `views/dictionary/`; o frontend não reimplementa regras de domínio.
- `CLAUDE.md`/`AGENTS.md`: usar "aplicação", nunca "microsserviço", nos textos da interface.

Desvios: nenhum.
</rules>

<requirements>
- Produto: lista com filtro "incluir desativados" e botão "Novo produto"; criação com sigla, rótulo e segmentações pelo autocompletar; detalhe com edição que envia só os campos alterados, ativar e desativar com confirmação e links para sistema, integrações e desenho (RF1, RF2, RF31).
- Componente: lista com filtro por tipo; formulário por tipo com linguagem, editor de stack nas duas formas (versão fixa ou versões disponíveis) e tecnologia, subtipo e versão para banco e mensageria; edição que envia só os campos alterados, com a stack completa quando ela muda; usos; exclusão que mostra produtos e integrações quando é recusada (RF3 a RF7, RF32).
- Dicionário: termos por categoria e criação de termo (RF19).
- Navegação do produto aos relacionados e do componente aos produtos que o usam (*Experiência do usuário* do PRD).
- Mensagens de erro da API exibidas pelo `ProblemAlert`; listas ausentes lidas como vazias (`?? []`).
</requirements>

## Subtarefas

- [ ] 9.1 **Com a skill `impeccable`**: executar `context` e planejar com `shape` (modo Operate) as telas de produto, componente e dicionário, seguindo o `DESIGN.md` da tarefa 8.0.
- [ ] 9.2 Criar `views/products/ProductListView`, `ProductFormView` e `ProductDetailView` e os seus subcomponentes.
- [ ] 9.3 Criar `views/components/ComponentListView`, `ComponentFormView` e `ComponentDetailView`, o `StackItemEditor` (duas formas de item) e o `UsageList`.
- [ ] 9.4 Criar o hook `useComponent` e os demais hooks de componente necessários às telas.
- [ ] 9.5 Criar `views/dictionary/DictionaryView`, com termos por categoria e criação de termo.
- [ ] 9.6 Registrar as rotas desta tarefa em `App.tsx`. Em conflito com 10.0 ou 11.0, manter as rotas das duas tarefas.
- [ ] 9.7 **Com a skill `impeccable`**: `harden`, `clarify`, `audit` e `polish` das telas, com verificação das páginas renderizadas.
- [ ] 9.8 Escrever os testes da tarefa e executar `npm run lint`, `npm run typecheck`, `npm run test` e `npm run build`, registrando a cobertura.

## Detalhes de implementação

- Rotas e conteúdo de cada tela: TechSpec, seção *Telas e rotas do frontend*.
- Corpos enviados: `withoutEmptyFields` na criação e `toMergePatch` na edição (tarefa 8.0); semântica em *Alteração parcial (`PATCH`)*.
- Formatos e recusas: seção *Endpoints da API* (`/products`, `/components` e `/dictionary`) e `ProblemDetail` — envelope de erro (extensão `usages` em `component-in-use`).
- As telas que não têm caso de teste próprio na TechSpec (`DictionaryView`, `ProductListView`, `ComponentListView`, `StackItemEditor`) recebem testes de comportamento para manter a cobertura mínima.

## Critérios de aceitação relacionados

- CA-01
- CA-02
- CA-03
- CA-04
- CA-12
- CA-14
- CA-21
- CA-23

## Testes da tarefa

### Testes de integração

- [ ] TI-19 — `ProductFormView.test.tsx` e `ProductDetailView.test.tsx`: preenche com autocompletar, envia e navega para o produto; exibe o `detail` de um `409`; editar só o rótulo envia `PATCH` com `{ "label": ... }`; desativar pede confirmação e mostra o produto como desativado.
- [ ] TI-20 — `ComponentFormView.test.tsx`: aplicação com item fixo e item variável enviada corretamente; edição envia só os campos alterados; exibe nome em uso.
- [ ] TI-21 — `ComponentDetailView.test.tsx`: exclusão recusada mostra produtos e integrações.

## Arquivos relevantes

- `frontend/src/views/products/`
- `frontend/src/views/components/`
- `frontend/src/views/dictionary/`
- `frontend/src/components/{StackItemEditor,UsageList}.tsx`
- `frontend/src/hooks/useComponent.ts`
- `frontend/src/App.tsx` (rotas)
