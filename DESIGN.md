---
name: "Catálogo de aplicações"
description: "Consulta e edição da arquitetura de cada produto em um mapa de linhas urbanas."
colors:
  brand: "#006e61"
  brand-strong: "#005248"
  brand-tint: "#dff7ef"
  mint: "#75ebd1"
  route: "#345bad"
  route-tint: "#e9effc"
  rail: "#102c3a"
  rail-muted: "#9cb9c5"
  rail-text: "#dbeaf1"
  canvas: "#f3f6fa"
  surface: "#ffffff"
  chrome: "#edf2f7"
  line: "#d9e1ea"
  control: "#8999a9"
  ink: "#132b40"
  ink-muted: "#4a5c64"
  danger: "#ab2f37"
  danger-tint: "#ffecef"
  warning: "#814a0d"
  warning-tint: "#fff2d9"
typography:
  page-title: {fontFamily: "Manrope Variable, system-ui, sans-serif", fontSize: "2rem", fontWeight: 800, lineHeight: 1.25, letterSpacing: "-0.025em"}
  page-title-compact: {fontFamily: "Manrope Variable, system-ui, sans-serif", fontSize: "1.75rem", fontWeight: 800, lineHeight: 1.25, letterSpacing: "-0.025em"}
  title: {fontFamily: "Manrope Variable, system-ui, sans-serif", fontSize: "1.125rem", fontWeight: 600, lineHeight: "1.75rem"}
  product: {fontFamily: "Manrope Variable, system-ui, sans-serif", fontSize: "1rem", fontWeight: 700, lineHeight: 1.5}
  body: {fontFamily: "Manrope Variable, system-ui, sans-serif", fontSize: "0.9375rem", fontWeight: 500, lineHeight: 1.428571}
  action: {fontFamily: "Manrope Variable, system-ui, sans-serif", fontSize: "0.9375rem", fontWeight: 700, lineHeight: 1.428571}
  label: {fontFamily: "Manrope Variable, system-ui, sans-serif", fontSize: "0.8125rem", fontWeight: 700, lineHeight: 1.333333}
  identifier: {fontFamily: "ui-monospace, SFMono-Regular, Menlo, Consolas, monospace", fontSize: "0.8125rem", fontWeight: 500, lineHeight: 1.333333}
rounded:
  sm: "0.25rem"
  md: "0.375rem"
  lg: "0.5rem"
  2xl: "1rem"
  full: "9999px"
spacing:
  "1": "0.25rem"
  "2": "0.5rem"
  "3": "0.75rem"
  "4": "1rem"
  "5": "1.25rem"
  "6": "1.5rem"
  "8": "2rem"
  "12": "3rem"
components:
  button-primary: {backgroundColor: "{colors.brand}", textColor: "{colors.surface}", typography: "{typography.action}", rounded: "{rounded.lg}", padding: "0.5rem 1rem"}
  button-primary-hover: {backgroundColor: "{colors.brand-strong}"}
  button-primary-active: {backgroundColor: "{colors.rail}"}
  button-secondary: {backgroundColor: "{colors.surface}", textColor: "{colors.ink}", typography: "{typography.action}", rounded: "{rounded.lg}", padding: "0.5rem 1rem"}
  button-secondary-hover: {backgroundColor: "{colors.chrome}"}
  button-secondary-active: {backgroundColor: "{colors.line}"}
  button-danger: {backgroundColor: "{colors.danger}", textColor: "{colors.surface}", typography: "{typography.action}", rounded: "{rounded.lg}", padding: "0.5rem 1rem"}
  field: {backgroundColor: "{colors.surface}", textColor: "{colors.ink}", typography: "{typography.body}", rounded: "{rounded.lg}", padding: "0.625rem 0.75rem", width: "100%"}
  field-disabled: {backgroundColor: "{colors.chrome}"}
  navigation: {backgroundColor: "{colors.rail}", textColor: "{colors.rail-text}"}
  navigation-current: {backgroundColor: "{colors.mint}", textColor: "{colors.rail}", rounded: "{rounded.lg}"}
  section-current: {backgroundColor: "{colors.rail}", textColor: "{colors.surface}", rounded: "{rounded.lg}"}
  status-active: {backgroundColor: "{colors.brand-tint}", textColor: "{colors.brand}", typography: "{typography.label}", rounded: "{rounded.full}", padding: "0.25rem 0.625rem"}
  status-inactive: {backgroundColor: "{colors.warning-tint}", textColor: "{colors.warning}", typography: "{typography.label}", rounded: "{rounded.full}", padding: "0.25rem 0.625rem"}
  panel: {backgroundColor: "{colors.surface}", rounded: "{rounded.2xl}", padding: "{spacing.5}"}
  panel-wide: {padding: "{spacing.6}"}
  product-row: {backgroundColor: "{colors.surface}", padding: "1rem 1.25rem"}
  product-row-hover: {backgroundColor: "{colors.canvas}"}
  guide: {backgroundColor: "{colors.route-tint}", rounded: "{rounded.2xl}", padding: "1.25rem 1.5rem"}
  station: {backgroundColor: "{colors.surface}", textColor: "{colors.route}", rounded: "{rounded.full}", size: "2.5rem"}
  station-focus: {backgroundColor: "{colors.brand}", textColor: "{colors.surface}"}
---

# Design System: Catálogo de aplicações

## Overview

**Creative North Star: "Mapa de linhas urbanas"**

Cada produto dá acesso direto ao sistema, às integrações e ao desenho C4. Quem parte de uma dessas áreas escolhe o produto na lista. Quem já abriu um produto pode trocar de seção sem perder a seleção.

O mapa orienta o percurso entre os cadastros. A barra em azul petróleo mostra onde a pessoa está. No guia, uma linha liga as cinco etapas e ganha cor quando a pessoa percorre os links pelo teclado. Na lista, o nome do produto, a sigla e as ações têm posições previsíveis para facilitar a comparação entre linhas.

**Key Characteristics:**

- O menu agrupa os destinos em Catálogo, Arquitetura e Consulta.
- As mesmas três ações de arquitetura aparecem na lista e nas seções do produto.
- Ícones lineares acompanham os nomes das ações.
- Superfícies claras e divisórias finas separam dados, controles e orientações.

## Colors

O azul petróleo delimita a navegação, o verde destaca ações e o azul identifica destinos e foco na área de trabalho.

### Primary

- **Verde profundo** (#006e61) dá cor à ação principal e aos atalhos de arquitetura. O botão escurece para **verde intenso** (#005248) sob o ponteiro. **Verde claro** (#dff7ef) acolhe os atalhos sob o ponteiro e a situação ativa.
- **Menta** (#75ebd1) destaca o destino atual e o foco na barra lateral. Também marca a seleção de texto.

### Secondary

- **Azul de rota** (#345bad) identifica links de produto, estações do guia e o contorno de foco sobre fundos claros. **Azul suave** (#e9effc) reúne as etapas do guia.
- **Azul petróleo** (#102c3a) preenche a barra e a seção atual do produto. **Névoa** (#dbeaf1) dá contraste aos links da barra e **azul acinzentado** (#9cb9c5) identifica os grupos.

### Neutral

- **Gelo** (#f3f6fa) é o fundo de trabalho. **Branco** (#ffffff) delimita superfícies de leitura e edição. **Cinza frio** (#edf2f7) reúne cabeçalhos de tabela e indica campos somente para leitura ou desabilitados.
- **Linha** (#d9e1ea) separa registros. **Aço** (#8999a9) reforça o contorno dos campos.
- **Tinta** (#132b40) sustenta os dados principais. **Ardósia** (#4a5c64) diferencia descrições, siglas e instruções.

### Situações e avisos

- **Vermelho** (#ab2f37) marca erros e ações de exclusão. **Rosa claro** (#ffecef) é o fundo do alerta de erro.
- **Âmbar** (#814a0d) sobre **creme** (#fff2d9) identifica produtos desativados. O mesmo par diferencia avisos e pendências.

### Named Rules

**The Context Rule.** Na barra escura, destaque a página atual em menta. Nas seções do produto, destaque a seção atual em azul petróleo. Nos dois casos, marque o link com `aria-current="page"`.

## Typography

**Display / Body / Label-Mono Fonts:** Manrope Variable, system-ui, sans-serif. Identificadores usam ui-monospace, SFMono-Regular, Menlo, Consolas, monospace. Os algarismos tabulares ajudam a comparar valores em colunas. A escala tem passos menores entre dados, rótulos e títulos de seção e um salto maior para o título da página.

### Hierarchy

- **Página** em peso 800, entrelinha de 1,25 e espaçamento de −0,025 em. O tamanho passa de 28 para 32 px a partir de 40 rem. Nomes técnicos podem ocupar o título em fonte monoespaçada.
- **Seção** em 18/28 px e peso 600. O título do guia usa peso 800.
- **Produto** em 16/24 px e peso 700, sobre a sigla monoespaçada de 13 px e peso 500.
- **Corpo** em 15 px, entrelinha de aproximadamente 21,43 px e peso 500. As ações usam peso 700.
- **Rótulo** em 13 px, entrelinha de aproximadamente 17,33 px e peso 700 em cabeçalhos de tabela e indicadores de situação.

## Layout

O espaçamento parte de 4 px. Ícones e rótulos de ação ficam a 6 ou 8 px entre si. A lista agrupa filtro, registros e contagem no mesmo painel. A ação de criação fica ao lado do título enquanto houver espaço.

A área principal tem largura máxima de 90 rem e margens automáticas. Na menor largura, o conteúdo tem 16 px de respiro horizontal e 28 px vertical. O botão Menu expande os destinos. As seções do produto ocupam duas colunas. Na lista, nome e situação dividem a primeira linha, seguidos da segmentação e dos acessos.

- A partir de 40 rem, a área principal usa 32 px nas laterais e 40 px na vertical. O menu aberto tem três colunas e as seções do produto podem quebrar em várias linhas.
- A partir de 48 rem, o guia vertical passa a cinco colunas ligadas por uma linha horizontal.
- A partir de 64 rem, uma barra lateral de 15,5 rem acompanha a rolagem. O menu fica visível e o mapa de linhas ocupa a base da barra.
- A partir de 1220 px, a lista de produtos usa quatro colunas (`1.1fr 1fr 7rem 23rem`) para produto, segmentação, situação e acessos.
- A partir de 80 rem, o conteúdo principal ganha 48 px de respiro nos quatro lados.

## Elevation & Depth

Painéis, listas e formulários se separam por fundo e borda de 1 px. As linhas de tabela recebem o fundo da página sob o ponteiro ou com foco em um controle interno.

**Shadow Vocabulary**

- **Sombra média** (`0 4px 6px -1px rgb(0 0 0 / 10%), 0 2px 4px -2px rgb(0 0 0 / 10%)`) separa a lista de sugestões e o menu de exportação do conteúdo que cobrem.

## Shapes

Painéis e listas têm raio de 16 px. Campos, botões e links de navegação usam 8 px. Avisos e menus suspensos têm raio de 6 px. As estações do guia são círculos de 40 px unidos por uma linha de 2 px. Indicadores de situação envolvem o texto e um ponto de 6 px em uma cápsula.

## Components

### Navegação

A barra mostra os destinos principais em links de pelo menos 44 px de altura, com ícones de 19 px e 12 px de respiro lateral. Sob o ponteiro, os links recebem uma camada branca a 10%. O destino atual mantém o fundo menta e ganha uma seta à direita. Dentro do produto, os links de seção têm ícones de 18 px e ficam sobre cinza frio sob o ponteiro. A seção atual preserva o fundo escuro.

### Botões

As ações têm altura mínima de 44 px, com 8 px de respiro vertical e 16 px horizontal. O botão principal passa de verde profundo a verde intenso sob o ponteiro e a azul petróleo durante a pressão. O secundário usa borda fina sobre branco, depois cinza frio e por fim a cor da divisória. O botão de exclusão é vermelho e passa a 90% de opacidade sob o ponteiro. Ações desabilitadas têm 50% de opacidade e cursor de indisponibilidade.

### Campos e mensagens

O campo ocupa a largura disponível, com 10 px de respiro vertical e 12 px horizontal. A borda fica verde sob o ponteiro e ao receber foco. Um campo inválido usa borda e mensagem vermelhas. Associe a mensagem ao controle por `aria-describedby` e indique a falha com `aria-invalid`. O filtro de produtos reserva 40 px à esquerda para a lupa. Ao filtrar sem resultados, a lista oferece a ação Limpar filtro.

### Linhas e situação

O nome do produto é um link azul. Sob o ponteiro, fica verde e sublinhado. Cada linha tem 16 px de respiro vertical e 20 px horizontal. Na lista geral, exiba os três acessos de arquitetura. Na lista de uma área, mantenha o acesso específico com o verbo Abrir e uma seta. O indicador Ativo ou Desativado tem 4 px de respiro vertical e 10 px horizontal. Mantenha o texto visível junto ao ponto colorido.

### Guia de arquitetura

O guia recolhível começa aberto, com 20 px de respiro vertical e 24 px horizontal. Produto, Componentes, Sistema, Integrações e Desenho C4 são links independentes. Sob o ponteiro ou com foco, a estação e o trecho seguinte ficam verdes. O ícone passa a branco em uma transição de 200 ms. O último destino encerra a linha.

### Foco e movimento

O foco visível usa contorno sólido de 3 px, afastado 3 px do controle. Use azul de rota na área clara e menta na barra escura. As transições comuns de cor duram 150 ms. Com a preferência por movimento reduzido, a duração cai para 0,01 ms.

## Do's and Don'ts

### Do:

- **Do** mantenha Sistema, Integrações e Desenho C4 na mesma ordem e inclua a sigla do produto no nome acessível de cada atalho da lista.
- **Do** preserve o contorno de foco de 3 px com afastamento de 3 px e o acesso direto ao conteúdo pelo teclado.
- **Do** mantenha a rolagem horizontal das tabelas dentro da região identificada pelo nome da tabela.

### Don't:

- **Don't** substitua nomes de ações por ícones isolados nem indique a situação apenas pela cor do ponto de 6 px.
- **Don't** aplique a sombra dos menus suspensos aos painéis de cadastro e às linhas de dados.
- **Don't** transforme o guia de cinco destinos em uma sequência obrigatória para chegar ao desenho C4.
