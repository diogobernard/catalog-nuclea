# Tarefa 11.0: Desenho C4 e exportações

## Visão geral

Desenha a arquitetura de um produto no modelo C4 a partir do grafo devolvido pela API e gera no navegador todas as exportações. Inclui a lógica pura de `src/c4/` (formas, rótulos, elementos do React Flow, layout ELK, aliases seguros e conversores), as formas C4 em `src/components/c4/` e a `DiagramView`, com link direto, interação, aviso de produto desativado, alternativa textual e menu de exportação.

- **Onda:** 2. **Depende de:** 8.0. **Paralela com:** 2.0, 9.0 e 10.0 e com as ondas seguintes do backend.
- **Worktree:** `task/11-desenho-c4` em `../catalog-nuclea-worktrees/task-11`.
- **Entrega:** rota `/products/:name/diagram` carregada sob demanda, com desenho interativo e os oito formatos de exportação; validações do frontend verdes.
- **Design de UI: uso obrigatório da skill `impeccable`.** As formas C4, as setas, o menu de exportação e a tela do desenho são planejados com a skill antes do código (`shape`) e fechados com `audit` e `polish`, seguindo o `PRODUCT.md` e o `DESIGN.md` da tarefa 8.0.

<skills>
### Conformidade com skills

- **`impeccable` (obrigatória, carregar antes de qualquer código de UI):**
  - execute `.agents/skills/impeccable/scripts/impeccable context` uma vez na worktree;
  - use `shape` no modo **Operate** para planejar as formas C4 (legíveis e distinguíveis por forma, não só por cor), os rótulos das setas, o menu de exportação, o aviso de produto desativado e a alternativa textual antes de codificar;
  - leia `reference/craft-floor.md` antes de cada edição de UI;
  - aplique `harden` e `onboard` ao produto sem componentes, ao carregamento do layout e às falhas de exportação, e `clarify` aos rótulos;
  - feche com `audit` (acessibilidade WCAG 2.1 AA, teclado e nome acessível dos nós, responsividade) e `polish`, verificando a tela renderizada e uma imagem exportada com o frontend numa porta da faixa `51**`. Se o backend ainda não estiver na `main`, a verificação com dados fica para a `executar-qa`.
  - As formas usam só Tailwind e SVG inline, para que o html-to-image as exporte fielmente (*Riscos conhecidos*).
  - Não edite o `DESIGN.md` nesta tarefa, que roda em paralelo com 9.0 e 10.0. Registre no relatório da tarefa os padrões reutilizáveis novos, para consolidar com `extract` depois do merge da onda.
- `react`: React Flow como sistema externo, hooks `useProductGraph` e `useDiagramLayout`, carregamento sob demanda com `React.lazy`.
- `executar-task`: executa esta tarefa na worktree indicada.
</skills>

<rules>
### Conformidade com o AGENTS.md e as rules

Leitura obrigatória do `AGENTS.md` e de todas as rules em `.agents/rules/`. As mais relevantes para esta tarefa:

- `AGENTS.md` (*Desenho C4*): o backend só devolve o grafo; o frontend desenha e exporta; um produto por vez; mapeamento de cada `type` e `info.kind` para a forma C4.
- `tests-frontend.md` e `unit-tests-frontend.md`: as funções de `c4/` são a lógica crítica do frontend e são testadas primeiro, sem renderizar; o canvas do React Flow não é renderizado no `jsdom`; o texto dos conversores é comparado com o esperado de um grafo pequeno; o html-to-image é simulado.
- `code-standards-frontend.md`: um conversor por arquivo, com funções auxiliares em `c4/exporters/`, arquivos com até 100 linhas e funções com até 30; constantes para formatos e nomes de arquivo.
- `react.md`: nós com nome acessível "nome (Forma)", operação por teclado, Tailwind e SVG inline nas formas.
- `e2e-tests-frontend.md`: o nome acessível dos nós é o que os E2E da tarefa 12.0 usam.

Desvios: nenhum.
</rules>

<requirements>
- Seleção de um produto e desenho do diagrama de containers C4 com os seus componentes e integrações, um produto por vez (RF21, RF24).
- Forma C4 por tipo (container, banco, fila, pessoa, sistema externo) dentro da fronteira do produto; cada integração com descrição, modo e protocolo (RF22).
- Desenho interativo: zoom, reposicionamento e clique em um nó que abre `/components/:name` (RF23).
- Exportação em PNG e SVG (html-to-image `1.11.11`) e em Mermaid C4, Mermaid flowchart, XML do draw.io, JSON do grafo, Structurizr DSL e C4-PlantUML, com os nomes de arquivo da TechSpec (RF25, RF26).
- Link direto `/products/:name/diagram`, com aviso quando o produto está desativado (RF27, RF31).
- Alternativa textual com as tabelas de componentes e integrações (*Experiência do usuário* do PRD); produto sem componentes mostra a fronteira e a mensagem "Este produto ainda não tem componentes".
</requirements>

## Subtarefas

- [x] 11.1 Instalar `@xyflow/react`, `elkjs` e `html-to-image@1.11.11` e criar `c4/shapes.ts`, `c4/relLabel.ts` e `c4/identifiers.ts`.
- [x] 11.2 Criar `c4/toFlowElements.ts` (nós com nome acessível "nome (Forma)" e fronteira do produto) e `c4/layout.ts` (ELK `layered` com roteamento ortogonal, usando `elk.bundled.js` só nesta rota).
- [x] 11.3 Criar os conversores em `c4/exporters/`, um por formato: `toMermaidC4`, `toMermaidFlowchart`, `toDrawioXml` (com as posições do layout), `toGraphJson`, `toStructurizrDsl` e `toC4PlantUml`.
- [x] 11.4 Criar `c4/exportImage.ts` (`exportPng` e `exportSvg` com os limites dos nós) e o download pelo navegador (`URL.createObjectURL` com `<a download>`).
- [x] 11.5 **Com a skill `impeccable`**: executar `context` e planejar com `shape` (modo Operate) as formas C4, as setas, o menu de exportação e a tela do desenho, seguindo o `DESIGN.md` da tarefa 8.0.
- [x] 11.6 Criar as formas em `components/c4/`: `ContainerNode`, `ContainerDbNode`, `ContainerQueueNode`, `PersonNode`, `SystemExtNode`, `SoftwareSystemBoundary` e `RelEdge`.
- [x] 11.7 Criar os hooks `useProductGraph` e `useDiagramLayout` e `views/diagram/DiagramView`, com o menu de exportação, o aviso de produto desativado e a alternativa textual.
- [x] 11.8 Registrar a rota do desenho em `App.tsx` com `React.lazy`. Em conflito com 9.0 ou 10.0, manter as rotas das duas tarefas.
- [x] 11.9 **Com a skill `impeccable`**: `harden`, `clarify`, `audit` e `polish` do desenho e da tela, com verificação da página renderizada e de uma imagem exportada.
- [x] 11.10 Escrever os testes da tarefa e executar `npm run lint`, `npm run typecheck`, `npm run test` e `npm run build`, conferindo que o `elkjs` ficou no chunk da rota do desenho.

## Detalhes de implementação

- Mapeamento das formas e sintaxe de cada formato: TechSpec, seção *Modelos de dados*, *Mapeamento das formas C4 (frontend)*.
- Nomes e conteúdo dos arquivos exportados: *Arquivos exportados (frontend)*.
- Formato do grafo de entrada: `ProductGraph` — grafo do produto, inclusive o produto sem sistema.
- Fluxo do desenho e assinaturas de `c4/`: seções *Visão dos componentes* (*Fluxo do desenho*) e *Principais interfaces* (bloco do frontend).
- Decisão D-09 e riscos do Mermaid C4, do html-to-image e do tamanho do `elkjs`: seções *Principais decisões* e *Riscos conhecidos*.

## Critérios de aceitação relacionados

- CA-15
- CA-16
- CA-17
- CA-18
- CA-21

## Testes da tarefa

### Testes de unidade

- [x] TU-28 — `shapes.test.ts`: cada `type`/`kind` mapeia para a forma C4.
- [x] TU-29 — `relLabel.test.ts` e `toFlowElements.test.ts`: rótulo com descrição, modo e protocolo; nós com nome acessível "nome (Forma)"; fronteira do produto.
- [x] TU-30 — `layout.test.ts`: todos os nós recebem posição; grafo vazio não falha.
- [x] TU-31 — `identifiers.test.ts`: aliases seguros e únicos (`atl.client.batch.01`, colisões, início numérico).
- [x] TU-32 — `exporters/*.test.ts` (um por formato): grafo pequeno com container, banco, fila, pessoa e sistema externo comparado ao texto esperado.
- [x] TU-33 — `exportImage.test.ts`: calcula limites e viewport e chama o html-to-image com dimensões e fundo.

### Testes de integração

- [x] TI-24 — `DiagramView.test.tsx`: alternativa textual lista componentes e integrações; aviso de produto desativado; menu de exportação aciona cada conversor.

## Arquivos relevantes

- `frontend/src/c4/{shapes,relLabel,toFlowElements,layout,identifiers,exportImage}.ts`
- `frontend/src/c4/exporters/`
- `frontend/src/components/c4/`
- `frontend/src/views/diagram/`
- `frontend/src/hooks/{useProductGraph,useDiagramLayout}.ts`
- `frontend/src/App.tsx` (rota carregada sob demanda)
- `frontend/package.json` e `package-lock.json` (novas dependências)

## Relatório da execução

**Validações (`frontend/`):** `npm run lint`, `npm run typecheck`, `npm run test` (150 testes; cobertura global: linhas 98,9%, ramificações 95,4%) e `npm run build` passam. O `elkjs` ficou só no chunk da rota `DiagramView`.

**Verificação visual (frontend na porta 5102, backend simulado na 3002, ambos encerrados):**
- Desktop (1280x900) e mobile (390x844, com zoom): o nome da fila cabe em uma linha e não toca a tampa do cilindro. A primeira captura mostrou a sobreposição; o recuo da fila (`pr-9`) e a quebra de palavra (`break-words`) a corrigiram.
- Os oito downloads têm os nomes da TechSpec, o PNG exportado reproduz o desenho (3368x912) e o clique em um nó abre `/components/:name`.
- Em 390 px o desenho ajustado à tela fica pequeno; o zoom e o botão de ajuste atendem o uso, e o conteúdo completo está na alternativa textual.
- O backend real ainda não está na `main`; a verificação com dados reais fica para a `executar-qa`.

**Padrões novos para consolidar com `extract` depois do merge da onda:**
- Formas C4 distintas por silhueta: container (retângulo arredondado), banco (cilindro), fila (cilindro horizontal), pessoa (ícone sobre `brand-tint`) e sistema externo (retângulo cinza `chrome`).
- Fronteira do produto com borda tracejada e título.
- Etiqueta de seta: descrição em destaque e `modo · protocolo` em mono, em caixa com borda.
- Menu de exportação: botão com `aria-expanded` e lista agrupada (Imagem e Texto), que fecha com Escape.
- Alerta de falha de exportação com `role="alert"`, no padrão do `ProblemAlert`.
- `ariaLabelConfig` do React Flow com os controles em português.
