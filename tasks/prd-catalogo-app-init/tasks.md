# Resumo das tarefas de implementação do Catálogo de aplicações

Fonte: [PRD](prd.md) (RF1 a RF33, CA-01 a CA-23) e [TechSpec](techspec.md) (TU-01 a TU-42, TI-01 a TI-26, E2E-01 a E2E-15).

## Tarefas

- [x] 1.0 Fundação do backend: build Maven, infraestrutura do `app` e suporte aos testes

- [x] 2.0 Núcleo do domínio: modelos, regras, exceções, portas de saída e tradução de erros

- [ ] 3.0 Dicionário, produtos e componentes: casos de uso e gateways MongoDB

- [ ] 4.0 Sistemas, integrações, grafo e busca: casos de uso e gateways MongoDB

- [ ] 5.0 API HTTP de dicionário, produtos e componentes: controllers, composição e documentação

- [ ] 6.0 API HTTP de sistemas, integrações, grafo e busca: controllers, composição e documentação

- [ ] 7.0 Testes E2E da API e build completo do backend

- [x] 8.0 Fundação do frontend: projeto, tipos, services, componentes compartilhados e autocompletar

- [x] 9.0 Telas de produtos, componentes e dicionário

- [x] 10.0 Telas de sistema, integrações e busca

- [ ] 11.0 Desenho C4 e exportações

- [ ] 12.0 Testes E2E da interface

Os itens ficam separados por linha em branco de propósito: duas worktrees que marcam tarefas vizinhas no mesmo período não geram conflito de merge neste arquivo.

## Dependências e ondas

| Onda | Tarefas em paralelo | Dependem de |
| --- | --- | --- |
| 1 | 1.0, 8.0 | — |
| 2 | 2.0, 9.0, 10.0, 11.0 | 2.0 → 1.0; 9.0, 10.0 e 11.0 → 8.0 |
| 3 | 3.0, 4.0 | 2.0 |
| 4 | 5.0, 6.0 | 3.0 e 4.0 |
| 5 | 7.0 | 5.0 e 6.0 |
| 6 | 12.0 | 7.0, 9.0, 10.0 e 11.0 |

```text
1.0 ──► 2.0 ──┬──► 3.0 ──┬──► 5.0 ──┬──► 7.0 ──┐
              └──► 4.0 ──┴──► 6.0 ──┘          │
8.0 ──┬──► 9.0 ─────────────────────────────────┼──► 12.0
      ├──► 10.0 ────────────────────────────────┤
      └──► 11.0 ────────────────────────────────┘
```

- O frontend (8.0 a 11.0) depende só do contrato da TechSpec: os testes simulam `services/`, e as tarefas andam em paralelo com todo o backend.
- O núcleo do domínio (2.0) antecipa os contratos que as áreas compartilham: todas as exceções, todas as portas de saída e a tradução para `ProblemDetail`. Assim, 3.0 e 4.0 testam os seus casos de uso com fakes das portas da outra área, e 5.0 e 6.0 não editam o tratamento de erros.
- 5.0 e 6.0 dependem de 3.0 **e** de 4.0, porque a composição de cada área usa gateways da outra: a edição e a exclusão de componente leem sistemas e usos, e sistemas e integrações leem produtos e componentes.
- Desvio registrado: são 12 tarefas, acima das 10 preferidas pela skill `criar-tasks`. Juntar 3.0 com 4.0 ou 5.0 com 6.0 eliminaria uma onda paralela.

## Execução paralela com git worktree

Cada tarefa é executada numa worktree própria, criada a partir da `main` depois que as suas dependências foram integradas.

| Tarefa | Branch | Worktree |
| --- | --- | --- |
| 1.0 | `task/1-fundacao-backend` | `../catalog-nuclea-worktrees/task-1` |
| 2.0 | `task/2-nucleo-dominio` | `../catalog-nuclea-worktrees/task-2` |
| 3.0 | `task/3-dicionario-produtos-componentes` | `../catalog-nuclea-worktrees/task-3` |
| 4.0 | `task/4-sistemas-integracoes-grafo-busca` | `../catalog-nuclea-worktrees/task-4` |
| 5.0 | `task/5-api-dicionario-produtos-componentes` | `../catalog-nuclea-worktrees/task-5` |
| 6.0 | `task/6-api-sistemas-integracoes-grafo-busca` | `../catalog-nuclea-worktrees/task-6` |
| 7.0 | `task/7-e2e-api` | `../catalog-nuclea-worktrees/task-7` |
| 8.0 | `task/8-fundacao-frontend` | `../catalog-nuclea-worktrees/task-8` |
| 9.0 | `task/9-telas-produtos-componentes-dicionario` | `../catalog-nuclea-worktrees/task-9` |
| 10.0 | `task/10-telas-sistema-integracoes-busca` | `../catalog-nuclea-worktrees/task-10` |
| 11.0 | `task/11-desenho-c4` | `../catalog-nuclea-worktrees/task-11` |
| 12.0 | `task/12-e2e-interface` | `../catalog-nuclea-worktrees/task-12` |

Fluxo de uma tarefa, a partir do repositório principal:

```sh
git switch main && git pull --ff-only                     # main com as dependências já integradas
git worktree add -b task/3-dicionario-produtos-componentes ../catalog-nuclea-worktrees/task-3 main
cd ../catalog-nuclea-worktrees/task-3                     # executar /executar-task --prd prd-catalogo-app-init indicando a tarefa 3.0
```

Integração, depois que a tarefa passou nas validações dentro da worktree:

```sh
cd <repositório principal>
git switch main
git merge --no-ff task/3-dicionario-produtos-componentes
git worktree remove ../catalog-nuclea-worktrees/task-3
git branch -d task/3-dicionario-produtos-componentes
```

Regras de execução:

- **Uma tarefa por worktree.** Ao chamar a skill `executar-task` dentro da worktree, informe o número da tarefa: com várias tarefas abertas, "a próxima não concluída" é ambígua.
- **Validação antes do merge.** Backend: `./mvnw verify` dentro de `backend/`, com a cobertura de 100% por módulo. Frontend: `npm run lint`, `npm run typecheck`, `npm run test` e `npm run build` dentro de `frontend/`. E2E da interface: `npm test` dentro de `e2e/`. Uma tarefa só é integrada com a validação completa passando na worktree.
- **Ordem de merge.** Integre uma onda inteira antes de criar as worktrees da onda seguinte. Dentro da mesma onda, a ordem é livre. Se a `main` mudou depois da criação da worktree, faça `git merge main` na branch da tarefa e repita a validação antes de integrá-la.
- **Arquivos locais.** Worktrees contêm só arquivos versionados: crie `frontend/.env` e `e2e/.env` a partir dos `.env.example` em cada worktree que precisar deles, e rode `npm install` em cada uma (`node_modules/` não é compartilhado).
- **Portas e recursos.** Para subir a aplicação manualmente numa worktree, use as faixas da skill `executar-task` (backend em `30**`, frontend em `51**`). Os testes de integração e E2E da API usam Testcontainers com portas aleatórias e podem rodar em várias worktrees ao mesmo tempo, desde que o Docker tenha memória para vários containers. O repositório Maven local (`~/.m2`) é compartilhado; a primeira execução da tarefa 1.0 baixa as dependências. Só a tarefa 12.0 usa as portas fixas `18080` e `15173` e o banco `catalog-e2e`.
- **Arquivos compartilhados.** As tarefas 1.0 e 2.0 criam os pontos que as demais só consomem: `application.yml`, índices, tratamento de erros, `index.adoc` com um arquivo por recurso. A tarefa 8.0 cria tipos, services e navegação. O único conflito esperado está no registro de rotas em `frontend/src/App.tsx`, entre 9.0, 10.0 e 11.0: mantenha as rotas das duas tarefas.
- **Design de UI com a skill `impeccable`.** Nas tarefas de interface (8.0, 9.0, 10.0 e 11.0), o uso da skill `impeccable` é obrigatório. Ela é carregada antes de qualquer código de UI (`context` e `shape`, no modo Operate) e usada no fechamento (`harden`, `clarify`, `audit` e `polish`, com verificação das páginas renderizadas). A tarefa 8.0 cria o `PRODUCT.md` e o `DESIGN.md`. As tarefas 9.0, 10.0 e 11.0 seguem esses arquivos sem editá-los em paralelo. Os padrões novos ficam registrados no relatório da tarefa e são consolidados com `extract` depois do merge da onda.
- **Marcação.** Cada worktree marca as subtarefas e os testes no seu `task_[num].md` e a sua linha neste arquivo; os demais arquivos de `tasks/` não são alterados pelas tarefas.
