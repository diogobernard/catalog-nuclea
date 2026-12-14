# Tarefa 8.0: Fundação do frontend: projeto, tipos, services, componentes compartilhados e autocompletar

## Visão geral

Cria o frontend do zero e tudo o que as telas compartilham: projeto Vite com React, TypeScript, Tailwind, React Router, ESLint e Vitest com cobertura; os tipos do contrato; o cliente HTTP e **todos** os módulos de `services/`; a montagem dos corpos (`withoutEmptyFields` e `toMergePatch`); hooks e componentes compartilhados; layout com navegação; e o autocompletar do dicionário. O frontend depende só do contrato da TechSpec: os testes simulam o `fetch` e os `services/`, então esta tarefa não espera o backend.

- **Onda:** 1. **Depende de:** nenhuma tarefa. **Paralela com:** 1.0.
- **Worktree:** `task/8-fundacao-frontend` em `../catalog-nuclea-worktrees/task-8`.
- **Entrega:** aplicação que abre com o layout e a navegação; `npm run lint`, `npm run typecheck`, `npm run test` (cobertura ≥ 80%) e `npm run build` verdes.
- **Design de UI: uso obrigatório da skill `impeccable`.** Esta tarefa define a identidade visual que as tarefas 9.0, 10.0 e 11.0 vão seguir. Nenhuma interface é desenhada sem a skill: ela é usada antes de escrever a UI (`context`, `init` e `shape`) e no fechamento (`audit` e `polish`).

<skills>
### Conformidade com skills

- **`impeccable` (obrigatória, carregar antes de qualquer código de UI):**
  - execute `.agents/skills/impeccable/scripts/impeccable context` uma vez na worktree;
  - use `init` para criar o `PRODUCT.md` (catálogo interno, perfis de mantenedor e consultor do PRD) e `shape` no modo **Operate** para definir o mundo visual, o `DESIGN.md` e os tokens do `index.css` (tipografia, cores, espaçamento, estados de foco e de erro);
  - leia `reference/craft-floor.md` antes de cada edição de UI;
  - feche com `audit` (acessibilidade WCAG 2.1 AA, teclado, responsividade) e `polish` do layout, da navegação, do `ProblemAlert` e do `DictionaryAutocomplete`, verificando as páginas renderizadas como a skill orienta (`impeccable shot` ou ferramenta de navegador), com o frontend numa porta da faixa `51**`;
  - use `clarify` nos rótulos e nas mensagens de erro em português.
- `react`: componentes e hooks em React 19, Effects só para sincronizar com a API, memoização e testes com Vitest.
- `executar-task`: executa esta tarefa na worktree indicada.
</skills>

<rules>
### Conformidade com o AGENTS.md e as rules

Leitura obrigatória do `AGENTS.md` e de todas as rules em `.agents/rules/`. As mais relevantes para esta tarefa:

- `react.md`: componentes com até 30 linhas e props explícitas, sem spread; backend acessado só em `services/`, chegando às telas por hooks; `useEffect` só para requisições; ARIA adequado e Tailwind.
- `code-standards-frontend.md`: arquivos com até 100 linhas, funções com até 30, até três parâmetros, sem comentários, constantes para valores de regra e nenhum segredo no código.
- `javascript-typescript.md`: sem `any`; `unknown` na leitura do `ProblemDetail`; `const`, `===` e imutabilidade.
- `node.md`: npm com `package-lock.json` versionado; `VITE_API_URL` em `.env`, com `.env.example` versionado.
- `unit-tests-frontend.md` e `tests-frontend.md`: Vitest no bloco `test` do `vite.config.ts` com `jsdom`, `restoreMocks`, `unstubEnvs` e `unstubGlobals`; setup em `src/test/setup.ts`; `npm run test` com cobertura mínima de 80%; `fetch` simulado só nos testes de `services/`; `VITE_API_URL` lida a cada chamada para que `vi.stubEnv` funcione; consultas por papel e nome acessível; `userEvent.setup()` por teste.
- `folder-structure.md`: árvore de `frontend/src/`, com um tipo por arquivo em `types/`.

Desvios: nenhum.
</rules>

<requirements>
- Stack do frontend: React 19, Vite, TypeScript `strict`, Tailwind CSS 4 (`@tailwindcss/vite`), React Router 7, ESLint, Vitest com `@vitest/coverage-v8`, Testing Library e `jsdom` (*Dependências técnicas*).
- Tipos que espelham o contrato snake_case, com os campos omissíveis opcionais (D-17, D-21).
- Cliente HTTP com `VITE_API_URL` lida a cada chamada, JSON no corpo, `application/merge-patch+json` no `PATCH` e `ProblemDetail` convertido em `ApiError` com `status`, `code`, `detail` e extensões.
- Corpos de criação sem campos nulos ou vazios (`withoutEmptyFields`); corpos de alteração só com os campos alterados (`toMergePatch`), com a lista alterada enviada completa (D-22, D-23).
- Autocompletar acessível (combobox com listbox, WAI-ARIA), operável só pelo teclado, com sugestões por categoria a cada tecla, cancelamento da requisição anterior, termo final visível após a normalização e opção "Salvar como termo novo" (RF16, RF19, *Experiência do usuário* do PRD).
- Mensagens de erro da API exibidas com `role="alert"`, dizendo o que impediu a ação e como resolver.
</requirements>

## Subtarefas

- [ ] 8.1 Criar o projeto em `frontend/` com npm: `package.json` (scripts `dev`, `lint`, `typecheck`, `test` com `vitest run --coverage` e `build`), `package-lock.json`, `vite.config.ts` (com o bloco `test`, os limites de cobertura e o plugin do Tailwind), `tsconfig.json` em modo `strict`, `eslint.config.js`, `index.html`, `.env.example` (`VITE_API_URL=http://localhost:8080`) e `src/test/setup.ts`.
- [ ] 8.2 **Com a skill `impeccable`**: executar `context`, criar o `PRODUCT.md` com `init` e definir com `shape` (modo Operate) a identidade visual do catálogo, registrada no `DESIGN.md` e nos tokens do `index.css`. Este é o padrão que as tarefas 9.0, 10.0 e 11.0 seguem.
- [ ] 8.3 Criar os tipos de `src/types/`, um por arquivo, espelhando o contrato: produto, componente e suas formas de `info` e stack, usos, sistema e pendências, integração, termo e sugestão, grafo, resultado da busca e `ProblemDetail`.
- [ ] 8.4 Criar `services/httpClient.ts` com `ApiError` e `services/requestBody.ts` com `withoutEmptyFields` e `toMergePatch`.
- [ ] 8.5 Criar os módulos de recurso `services/{products,components,systems,integrations,dictionary,graph,search}.ts`, uma função por endpoint, conforme as assinaturas da TechSpec.
- [ ] 8.6 Criar os hooks compartilhados: `useDictionarySuggestions` (a cada tecla, com `AbortController`, ignorando resposta obsoleta), `useSubmit`, `useProducts` e `useProduct`.
- [ ] 8.7 Criar os componentes compartilhados seguindo o `DESIGN.md`: `FormField`, `ProblemAlert`, `DataTable`, `InactiveProductNotice` e `DictionaryAutocomplete`.
- [ ] 8.8 Criar `main.tsx` e o `App.tsx`, com o layout, a navegação (Produtos, Componentes, Dicionário e Busca) e o redirecionamento de `/` para `/products`. As tarefas 9.0, 10.0 e 11.0 registram as suas rotas neste arquivo.
- [ ] 8.9 **Com a skill `impeccable`**: `audit` e `polish` do layout, da navegação, do `ProblemAlert` e do `DictionaryAutocomplete`, com verificação das páginas renderizadas, e `clarify` nos rótulos e nas mensagens.
- [ ] 8.10 Escrever os testes da tarefa e executar `npm run lint`, `npm run typecheck`, `npm run test` e `npm run build`, registrando a cobertura.

## Detalhes de implementação

- Componentes, local e função de cada peça: TechSpec, seção *Visão dos componentes* (tabela do frontend).
- Assinaturas dos services: seção *Principais interfaces*, bloco *Frontend — serviços e lógica do desenho*.
- Contrato dos corpos e respostas: seções *Modelos de dados*, *Alteração parcial (`PATCH`)* e *Endpoints da API*; códigos e extensões em `ProblemDetail` — envelope de erro.
- Rotas que as próximas tarefas registram: seção *Telas e rotas do frontend*.
- Versões e bibliotecas: seção *Dependências técnicas*.
- Os componentes compartilhados sem caso de teste próprio na TechSpec recebem testes de comportamento e acessibilidade para manter a cobertura mínima.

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
- CA-11
- CA-12
- CA-14

## Testes da tarefa

### Testes de unidade

- [ ] TU-34 — `services/*.test.ts`: URL a partir de `VITE_API_URL`, método, corpo e conversão; `PATCH` com `application/merge-patch+json`; `ApiError` com `code`, `detail` e extensões do `ProblemDetail`.
- [ ] TU-35 — `useDictionarySuggestions.test.ts`: busca a cada tecla, cancela a requisição anterior e ignora resposta obsoleta.
- [ ] TU-36 — `DictionaryAutocomplete.test.tsx`: seleção por teclado, "Será gravado como postgres" com `exact`, opção "Salvar como termo novo" sem correspondência, `Escape` fecha.
- [ ] TU-42 — `requestBody.test.ts`: `toMergePatch` só com o campo alterado; objeto aninhado só com o subcampo alterado; lista alterada enviada completa, com os elementos que não mudaram; lista sem mudança fora do corpo; campo removido como `null`; troca de tipo remove os campos do tipo anterior; sem alteração, `{}`; `withoutEmptyFields` retira `null`, `undefined`, texto vazio e lista vazia e mantém `false` e `0`.

## Arquivos relevantes

- `frontend/package.json`, `package-lock.json`, `vite.config.ts`, `tsconfig.json`, `eslint.config.js`, `index.html`, `.env.example`
- `frontend/src/{App.tsx,main.tsx,index.css}`
- `frontend/src/types/`
- `frontend/src/services/`
- `frontend/src/hooks/{useDictionarySuggestions,useSubmit,useProducts,useProduct}.ts`
- `frontend/src/components/{FormField,ProblemAlert,DataTable,InactiveProductNotice,DictionaryAutocomplete}.tsx`
- `frontend/src/test/setup.ts`
- `PRODUCT.md` e `DESIGN.md` da skill `impeccable`, no local que ela indicar
