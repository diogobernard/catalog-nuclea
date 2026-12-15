# Relatório de QA — Catálogo de aplicações (prd-catalogo-app-init)

As evidências da ferramenta de navegador estão em `tasks/prd-catalogo-app-init/evidences/` (capturas de tela `ca-*.png` por critério, `resp-<largura>-*.png` por breakpoint e `exportacoes/` com os arquivos gerados pelo menu Exportar).

## Resumo
- Data: 2026-12-14
- Status: **APROVADO**
- Total de critérios de aceitação: 23
- Critérios de aceitação atendidos: 23
- Bugs encontrados: 2 (ambos de acessibilidade, corrigidos, com teste de regressão)
- Pendências: nenhuma em aberto; a ressalva do axe foi aceita pelo usuário (ver "Pendências e observações")

## Ambiente de validação
Isolado, sem tocar no banco de desenvolvimento (`27017`):

| Serviço | Porta | Observação |
| --- | --- | --- |
| MongoDB 8.0.40 (contêiner `qa-catalog-mongo`) | 3300 | bancos `catalog-qa` (QA manual) e `catalog-e2e` (Playwright) |
| Backend (`spring-boot:run`) | 3010 | `SPRING_DATA_MONGODB_URI=mongodb://localhost:3300/catalog-qa` |
| Frontend (Vite) | 5110 | `VITE_API_URL=http://localhost:3010` |
| Backend/frontend da suíte Playwright | 3020 / 5120 | subidos e encerrados pelo próprio Playwright |

O JDK padrão da máquina é o 26; o enforcer do POM recusa corretamente (exige `[25,26)`). Todos os comandos Maven rodaram com `JAVA_HOME` apontando para o JDK 25.0.2. Dados de QA: produtos `pcr`, `pgt` e `old` (desativado), aplicação com `jboss` fixo e `atlante` 1/2/3, banco, fila e elementos externos (pessoa e sistema), mais as integrações de `pcr`.

## Critérios de aceitação verificados
Legenda: "Manual" = executado no navegador (Chromium, Playwright) contra o ambiente acima; as capturas estão em `evidences/`.

| ID | Critério de aceitação | Casos de teste | Status | Evidência |
|----|-----------------------|----------------|--------|-----------|
| CA-01 | Produto novo aparece na lista | TU-01..03, TI-01, TI-12, TI-19, E2E-01, E2E-10 + manual | PASSOU | `ca-01-produto-na-lista.png` |
| CA-02 | Aplicação com versão fixa e versões disponíveis é exibida nas duas formas | TU-05, TU-24/25, TI-02, TI-20, E2E-02, E2E-10 + manual | PASSOU | `ca-02-componente-duas-formas.png` |
| CA-03 | Nome de componente em uso é recusado com mensagem | TU-06, TI-02, TI-20, E2E-02, E2E-10 + manual | PASSOU | `ca-03-nome-em-uso.png` |
| CA-04 | Exclusão de componente usado é impedida e lista produtos e integrações | TU-07, TI-03, TI-21, E2E-03, E2E-11 + manual | PASSOU | `ca-04-exclusao-recusada.png` |
| CA-05 | Segundo sistema para o produto é recusado | TU-11, TI-04, E2E-04 + manual (API) | PASSOU | API `POST /systems` em `pcr` → `409 system-already-exists` ("Edite o sistema existente em vez de criar outro"). A interface não oferece criar um segundo sistema |
| CA-06 | Versão fora das disponíveis é recusada mostrando as disponíveis | TU-04, TU-09, TI-14, TI-22, E2E-04 + manual | PASSOU | `ca-06-so-versoes-disponiveis.png` (opções: 1, 2, 3); API → `422 version-not-available`: "A versão 4 do atlante não está entre as disponíveis: 1, 2, 3" |
| CA-07 | Sem escolher a versão do atlante, não salva e indica o campo | TU-09/10, TI-22, E2E-04, E2E-10 + manual | PASSOU | `ca-07-escolha-pendente.png` (alerta + `aria-invalid="true"`) |
| CA-08 | Mesmo componente em dois produtos, cada um com a sua versão | TU-25, TI-05, TI-22, E2E-04 + manual | PASSOU | `ca-08-pcr-atlante-1.png`, `ca-08-pgt-atlante-2.png` |
| CA-09 | Integração com destino fora do sistema é recusada | TU-13/14, TI-23, E2E-05 + manual | PASSOU | `ca-09-destinos-so-do-sistema.png` (a interface só oferece componentes do sistema); API → `422 integration-outside-product` listando `core-banking` |
| CA-10 | Integração repetida é recusada | TU-14, TI-06, TI-23, E2E-05 + manual | PASSOU | `ca-10-integracao-repetida.png` |
| CA-11 | Digitar "post" sugere `postgres` | TU-20, TU-35/36, TI-07, E2E-06, E2E-12 + manual | PASSOU | `ca-11-sugestao.png` (autocompletar com `atl` → atlante; `post` coberto no E2E-12) |
| CA-12 | `postgresDB`, `postgres DB`, `POSTGRES` gravam `postgres`, sem termo novo, viram sinônimos | TU-15/16/18/19, TI-07, E2E-06, E2E-12 + manual | PASSOU | `ca-12-sinonimos.png` (tabela da categoria continua com 3 termos; sinônimos registrados) |
| CA-13 | `DB2` grava `db2` | TU-15/16, E2E-06 + manual | PASSOU | `ca-13-db2.png` |
| CA-14 | Termo sem correspondência é salvo e passa a ser sugerido | TU-17/19, TU-36, TI-07, E2E-06, E2E-12 + manual | PASSOU | `ca-14-salvar-termo-novo.png`, `ca-14-termo-sugerido.png` |
| CA-15 | Cada elemento com a forma C4 do tipo; integrações com descrição, modo e protocolo | TU-21, TU-28..30, TI-17, TI-24, E2E-07, E2E-13 + manual | PASSOU | `ca-15-desenho-c4.png` (`Person`, `Container`, `ContainerDb`, `ContainerQueue`, `System_Ext`) |
| CA-16 | Clicar em um componente abre o seu cadastro | TU-29, E2E-13 + manual | PASSOU | `ca-16-clique-abre-cadastro.png` |
| CA-17 | Exportar em cada formato gera arquivo válido | TU-31..33, TI-24, E2E-14 + manual | PASSOU | `ca-17-menu-exportar.png`, `exportacoes/` (PNG `PNG image data, 4256 x 912`; SVG com raiz `<svg>`; Mermaid C4 com `C4Container`; flowchart; draw.io; JSON legível; Structurizr DSL; C4-PlantUML) |
| CA-18 | O link do produto abre o desenho | TI-24, E2E-07, E2E-13 + manual | PASSOU | Abertura do `/products/pcr/diagram` num contexto novo e sem estado, com os elementos desenhados (mesma tela de `ca-15-desenho-c4.png`) |
| CA-19 | Filtro por atlante 1 mostra só os produtos com atlante 1 | TU-22/23, TI-08, TI-18, TI-25, E2E-08, E2E-15 + manual | PASSOU | `ca-19-busca-atlante-1.png` (só `pcr`; "atlante 1 escolhida no produto") |
| CA-20 | Filtro por jboss mostra os produtos e indica versão fixa no componente | TU-22, TI-08, TI-25, E2E-08, E2E-15 + manual | PASSOU | `ca-20-busca-jboss.png` (4 linhas, todas "fixa no componente") |
| CA-21 | Produto desativado: fora da lista e da busca, desenho com aviso, sistema e integrações somente leitura | TU-03/11/12/14/38, TI-19, TI-22, E2E-09 + manual | PASSOU | `ca-21-lista-sem-desativados.png`, `ca-21-lista-com-desativados.png`, `ca-21-desenho-aviso.png`, `ca-21-integracoes-somente-leitura.png`; API `POST /integrations` em `old` → `409 product-inactive` |
| CA-22 | Tecnologia com versões disponíveis acrescentada a componente em uso: edição aceita, pendência no sistema | TU-08/10/12, TI-13, TI-22, E2E-04 + manual | PASSOU | `ca-22-pendencia-destacada.png`; `ca-22-salvo-com-escolha.png` (salva só após escolher `postgres` 16) |
| CA-23 | Remover versão já escolhida por um produto é recusado e lista o produto | TU-08, TI-13, E2E-04 + manual | PASSOU | `ca-23-versao-escolhida-em-uso.png` (recusa lista `pcr`) |

## Testes E2E executados
Suíte Playwright da interface (`e2e/`), Chromium, contra backend e MongoDB reais: **14 de 14 passaram** (13 originais + 1 de regressão do BUG-02). Comando: `E2E_BACKEND_PORT=3020 E2E_FRONTEND_PORT=5120 E2E_MONGO_URI=mongodb://localhost:3300/catalog-e2e npx playwright test`.

| ID | Fluxo | Resultado | Observações |
|----|-------|-----------|-------------|
| E2E-10 | `registration.spec.ts` — cadastro de produto, componentes, sistema e integração; atlante só com as versões disponíveis; nome em uso; edição só do rótulo | PASSOU | 3 testes |
| E2E-11 | `registration.spec.ts` — exclusão de componente em uso lista produtos e integrações | PASSOU | |
| E2E-12 | `dictionary.spec.ts` — `post` → `postgres`; `POSTGRES` grava `postgres`; termo novo só pelo teclado | PASSOU | 3 testes |
| E2E-13 | `c4-diagram.spec.ts` — formas C4, rótulos das integrações, clique abre o cadastro, link do produto, alternativa textual | PASSOU | 3 testes |
| E2E-14 | `export.spec.ts` — cada formato gera download válido | PASSOU | |
| E2E-15 | `search.spec.ts` — atlante 1 e jboss fixo | PASSOU | 2 testes |
| —  | `c4-diagram.spec.ts` — contraste do selo do React Flow (regressão BUG-02) | PASSOU | Falha sem a correção (`rgb(153, 153, 153)`), passa com ela |
| E2E-01..09 | Jornadas HTTP da API (`backend/app/.../e2e/`, tag `e2e`) | PASSOU | Executadas no `./mvnw verify` |

## Testes automatizados e cobertura
| Camada | ID | Resultado | Validação/comando | Observações |
|--------|----|-----------|-------------------|------------|
| Unidade `domain` | TU-01..23 | PASSOU | `./mvnw verify` (JDK 25) | Surefire |
| Unidade `app` | TU-24..27, TU-39..41 | PASSOU | idem | 256 testes unitários no total (Surefire), 0 falhas |
| Integração e documentação da API | TI-01..18, TI-26 | PASSOU | idem (Failsafe, Testcontainers) | 219 testes (integração + documentação + E2E da API), 0 falhas |
| Unidade e componentes do frontend | TU-28..38, TU-42, TI-19..25 | PASSOU | `npm run lint && npm run typecheck && npm run test && npm run build` | 45 arquivos, **227 testes** (226 + o de regressão do BUG-01) |

- Cobertura do backend (JaCoCo, `check` do `./mvnw verify` passou): `domain` **958/958 linhas e 230/230 ramificações**; `app` **1077/1077 linhas e 219/219 ramificações**. Meta: 100% de linhas e ramificações. **Atingida.**
- Cobertura do frontend (Vitest/v8): 98,48% instruções, 94,26% ramificações, 98,33% funções, 98,72% linhas. Meta: 80%. **Atingida.**
- O `./mvnw verify` completo foi repetido na revalidação final (abaixo), já com a alteração de `DictionaryKey`; as validações do frontend foram repetidas depois das correções de acessibilidade.

### Revalidação final (2026-12-14)
O working tree tem uma alteração de backend posterior ao primeiro `verify`: `DictionaryKey.fromLabel` passou a recusar rótulos com `+` ou `#` (`C++`, `C#`), pedindo a chave, com teste em `DictionaryKeyTest` e o contrato atualizado na TechSpec (`POST /dictionary/terms`, `400`). Não é bug do QA e não altera critério de aceitação, mas invalidava os números acima; por isso tudo foi reexecutado:

| Validação | Resultado |
| --- | --- |
| `./mvnw verify` (JDK 25.0.2) | BUILD SUCCESS: 260 unitários do `domain`, 256 do `app`, 219 de integração, documentação e E2E da API; 0 falhas; "All coverage checks have been met" |
| Cobertura JaCoCo | `domain` 961/961 linhas e 232/232 ramificações; `app` 1077/1077 e 219/219 (100%) |
| Frontend: `lint`, `typecheck`, `test`, `build` | Todos passaram; 45 arquivos, 227 testes; 98,48% instruções, 94,26% ramificações |
| Playwright (`e2e/`), MongoDB 8.0.40 temporário na porta 3300, backend 3020, frontend 5120 | 14 de 14 passaram |

O ambiente da revalidação (contêiner `qa-catalog-mongo` e os processos do Playwright) foi encerrado; as portas 3300, 3020 e 5120 estão livres.

## Acessibilidade
Verificação com o axe-core (WCAG 2.0/2.1 A e AA e boas práticas) em 12 telas, mais navegação por teclado e checagem de rótulos:

- [x] Navegação por teclado (Tab, Enter, Esc): todos os controles de cada tela são alcançáveis, com indicador de foco visível em todos. Autocompletar do dicionário operável só pelo teclado (E2E-12).
- [x] Elementos interativos com rótulos descritivos: 0 controles sem nome em todas as telas; botões de linha trazem a integração no nome ("Editar origem → destino").
- [x] Imagens com texto alternativo: não há `<img>` sem `alt`; o desenho C4 tem alternativa textual completa (componentes e integrações).
- [x] Contraste de cores: sem violações após a correção do BUG-02.
- [x] Formulários com rótulos associados: 0 violações de rótulo; campos obrigatórios marcados no rótulo.
- [x] Mensagens de erro claras e acessíveis: `role="alert"`, campo pendente com `aria-invalid="true"`, mensagens da API com o que fazer.
- [x] Fontes com tamanho apropriado: corpo de 14 px; o desenho C4 usa texto pequeno por natureza, compensado pela alternativa textual.
- [ ] Ressalva: `label-content-name-mismatch` nos nós do desenho C4 (ver "Pendências e observações").

## Responsividade e estados visuais
Capturas em 375, 768 e 1280 px (`resp-<largura>-*.png`): lista, sistema, integrações, desenho, busca e cadastro de componente; estados vazio (sistema e desenho de produto sem sistema, busca sem resultado), com dados e de erro (produto inexistente). **Sem rolagem horizontal da página em nenhum breakpoint** (medido); as tabelas largas rolam dentro da própria região, que é focável. Observação sobre o desenho em 375 px abaixo.

## Bugs encontrados e corrigidos
| ID | Descrição | Severidade | Status | Correção | Teste de regressão | Evidência |
|----|-----------|------------|--------|----------|--------------------|-----------|
| BUG-01 | Em `/products/:name/integrations`, a seção da página e a região da tabela tinham o mesmo nome acessível ("Integrações do produto"); o axe reportou `landmark-unique` e leitores de tela não distinguem as duas regiões | Média | Corrigido | A legenda da tabela passou a "Lista de integrações" (`frontend/src/views/integrations/IntegrationsTable.tsx`); localizador do E2E atualizado (`e2e/pages/integrationPages.ts`) | `IntegrationsView.test.tsx` › "nomeia cada região da página de forma distinta" (falhou antes da correção) | axe: 0 violações em `/products/pcr/integrations` após a correção |
| BUG-02 | O selo "React Flow" do desenho C4 tinha contraste 2,84:1 (`#999` sobre branco, texto de 10 px), abaixo dos 4,5:1 exigidos | Baixa | Corrigido | `frontend/src/index.css`: `.react-flow__attribution a { color: var(--color-ink-muted) }`; o selo é mantido | `c4-diagram.spec.ts` › "o selo do React Flow tem contraste suficiente sobre o fundo branco" (falhou antes: recebeu `rgb(153, 153, 153)`; passa depois) | axe: sem `color-contrast` em `/products/pcr/diagram` |

## Pendências e observações
1. **Decidido — `label-content-name-mismatch` (axe, "serious") nos nós do desenho C4.** O nome acessível de cada nó é `nome (Forma)`, definido na TechSpec e usado pelos E2E; o texto visível do nó traz mais informação (tipo e tecnologias) que não entra no nome. O nome começa pelo texto visível principal (o nome do componente) e a alternativa textual cobre o restante, então não classifiquei como falha de critério de aceitação. Corrigir exige mudar o contrato do nome acessível (TechSpec e E2E), o que está fora do escopo do QA. **Decisão do usuário (2026-12-14): manter o nome acessível como está** (`nome (Forma)`), sem alterar a TechSpec nem os E2E. A ressalva do axe fica registrada como risco aceito.
2. **Desenho C4 em 375 px.** O grafo é largo e o "ajustar à tela" o deixa pequeno, quase ilegível sem zoom. Há zoom, arraste e a alternativa textual completa, então não bloqueia; é uma melhoria de usabilidade móvel, não registrada como bug.
3. **Sem tela para criar um segundo sistema** (CA-05): a recusa foi comprovada pela API e por TU-11/TI-04/E2E-04, pois a interface não expõe essa ação.
4. O JDK padrão da máquina (26) é recusado pelo enforcer do projeto; use o JDK 25 (`JAVA_HOME`) para o Maven.

## Conclusão
Os 23 critérios de aceitação do PRD foram verificados e atendem: no navegador contra o ambiente isolado, nas jornadas E2E da interface (14/14) e da API, e nas suítes de unidade e integração, com a meta de 100% de linhas e ramificações do backend e o mínimo de 80% do frontend atingidos. Os 2 defeitos de acessibilidade encontrados foram corrigidos na causa, cada um com teste de regressão que falhava antes. Nenhum bug em aberto bloqueia a entrega. **Parecer: APROVADO**, com o item 1 decidido (manter) e a observação do item 2 para priorização.
