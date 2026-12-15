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

<!-- impeccable:design-map -->
Name: Catálogo de aplicações
Colors: primary: brand #006e61; secondary: route #345bad; neutral: canvas #f3f6fa; semantic: danger #ab2f37; primary: brand-strong #005248; primary: brand-tint #dff7ef; primary: mint #75ebd1 (+13 more in the sidecar)
Spacing: 1 0.25rem, 2 0.5rem, 3 0.75rem, 4 1rem, 5 1.25rem, 6 1.5rem, 8 2rem, 12 3rem
Radius: sm 0.25rem, md 0.375rem, lg 0.5rem, 2xl 1rem, full 9999px
North Star: "Mapa de linhas urbanas"
Rules:
- The Context Rule. Na barra escura, destaque a página atual em menta.
Elevation:
- Sombra média: 0 4px 6px -1px rgb(0 0 0 / 10%), 0 2px 4px -2px rgb(0 0 0 / 10%)
Don't:
- Don't substitua nomes de ações por ícones isolados nem indique a situação apenas pela cor do ponto de 6 px.
- Don't aplique a sombra dos menus suspensos aos painéis de cadastro e às linhas de dados.
- Don't transforme o guia de cinco destinos em uma sequência obrigatória para chegar ao desenho C4.
Do:
- Do mantenha Sistema, Integrações e Desenho C4 na mesma ordem e inclua a sigla do produto no nome acessível de cada atalho da lista.
- Do preserve o contorno de foco de 3 px com afastamento de 3 px e o acesso direto ao conteúdo pelo teclado.
- Do mantenha a rolagem horizontal das tabelas dentro da região identificada pelo nome da tabela.
Components (15): Navegação, Botões, Campos e mensagens, Linhas e situação, Guia de arquitetura, Foco e movimento, Botão principal, Botão secundário, Botão de exclusão, Campo de texto, Menu principal, Situação do produto, Linha de produto, Painel de cadastro, Trecho do guia
Full: .impeccable/design-full.md (read a section when you need its detail)
