# Design

Mode: Operate. World: ferramenta interna da Núclea, sala de arquitetura em luz de escritório. Sóbrio e denso.

## Color

Restrained. Neutros levemente frios; o verde Núclea é o único acento, só em ação primária, seleção e foco.

| Token | Valor | Uso |
| --- | --- | --- |
| `--color-canvas` | `#f6f8f9` | Fundo da página |
| `--color-surface` | `#ffffff` | Painéis, tabelas, formulários |
| `--color-chrome` | `#e9eef0` | Barra de navegação e cabeçalhos de tabela |
| `--color-line` | `#cfd8dc` | Bordas |
| `--color-ink` | `#1c2a30` | Texto principal (≥ 12:1 no canvas) |
| `--color-ink-muted` | `#4a5c64` | Texto secundário (≥ 6:1) |
| `--color-brand` | `#00704f` | Ação primária e foco (branco sobre ele ≥ 6:1) |
| `--color-brand-strong` | `#005a40` | Hover da ação primária |
| `--color-brand-tint` | `#e3f3ed` | Seleção e opção ativa |
| `--color-danger` / `-tint` | `#a8201a` / `#fdecea` | Erro |
| `--color-warning` / `-tint` | `#7a4b00` / `#fff4e0` | Aviso, produto desativado, pendência |

## Typography

Uma família: pilha do sistema (`ui-sans-serif`, `system-ui`). Escala fixa em rem, razão ≈ 1,125: 0,8125 / 0,875 (corpo e tabelas) / 1 / 1,125 / 1,375. Pesos 400, 500 e 600. Monoespaçada só para nomes de componentes, siglas e versões. Algarismos tabulares nas tabelas.

## Layout

Barra superior com a marca e a navegação (Produtos, Componentes, Dicionário, Busca), com o item atual marcado por `aria-current="page"`. Conteúdo com largura máxima de 80rem. Espaçamento em passos de 0,25rem; grupos de campos a 0,75rem, seções a 1,5rem. Em telas estreitas, a navegação quebra em linhas e as tabelas rolam na horizontal dentro do próprio contêiner.

## Components

- Botão primário (verde), secundário (borda) e perigo (vermelho), raio 6px, altura mínima de 2,25rem.
- Campos com rótulo visível acima, ajuda e erro ligados por `aria-describedby`. Erro com texto e ícone, nunca só cor.
- Foco: anel de 2px em `--color-brand` com deslocamento de 2px, sempre visível.
- `ProblemAlert`: faixa com `role="alert"`, título curto e detalhe da API.
- Tabela: cabeçalho em `--color-chrome`, linhas de 2,25rem, hover discreto, legenda acessível.
- Combobox: lista abaixo do campo, opção ativa em `--color-brand-tint`, linha de apoio ("Será gravado como postgres").
- Elevação: só borda; sombra apenas na lista do combobox.

## Motion

Transições de 150 ms em cor e borda. Nada decorativo; respeita `prefers-reduced-motion`.
