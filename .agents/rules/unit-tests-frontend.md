# Regras para testes unitários do frontend

## Escopo

Aplicar ao criar, revisar ou alterar testes unitários e de componentes em `frontend/src/`. Seguir também [tests-frontend.md](tests-frontend.md) (cobertura mínima, princípio FIRST, pirâmide e ordem de criação), [react.md](react.md), [javascript-typescript.md](javascript-typescript.md) e [folder-structure.md](folder-structure.md).

Os testes do backend seguem [unit-tests.md](unit-tests.md); os testes E2E da interface, [e2e-tests-frontend.md](e2e-tests-frontend.md).

Os exemplos são ilustrativos: rotas, nomes de funções e propriedades de componentes devem ser adaptados ao código real e ao contrato da TechSpec.

## Organização e ferramentas

- Usar Vitest com Testing Library (`@testing-library/react`, `@testing-library/user-event` e `@testing-library/jest-dom`) no ambiente `jsdom`.
- Manter cada teste ao lado do arquivo testado, como `src/c4/shapes.test.ts` ou `src/components/DictionaryAutocomplete.test.tsx`.
- Manter em `src/test/` somente o suporte aos testes: o arquivo de setup do Vitest e as fixtures compartilhadas. Fixtures usadas por um único arquivo ficam nele.
- Configurar o Vitest no bloco `test` do `vite.config.ts`, com `restoreMocks`, `unstubEnvs` e `unstubGlobals` ativos para que nenhum mock, variável ou global simulado vaze entre testes.
- Fazer o script `npm run test` executar `vitest run --coverage`, para que a suíte falhe quando a cobertura ficar abaixo do mínimo.
- Não adicionar bibliotecas de teste sem necessidade nem misturar bibliotecas com o mesmo papel.

```ts
// vite.config.ts
import react from '@vitejs/plugin-react';
import { defineConfig } from 'vitest/config';

export default defineConfig({
  plugins: [react() /* demais plugins do projeto */],
  test: {
    environment: 'jsdom',
    setupFiles: ['./src/test/setup.ts'],
    restoreMocks: true,
    unstubEnvs: true,
    unstubGlobals: true,
    coverage: {
      provider: 'v8',
      include: ['src/**/*.{ts,tsx}'],
      exclude: ['src/**/*.test.{ts,tsx}', 'src/test/**', 'src/types/**', 'src/main.tsx'],
      thresholds: { lines: 80, branches: 80, functions: 80, statements: 80 },
    },
  },
});
```

Sem `globals: true`, a Testing Library não desmonta os componentes sozinha; o setup faz isso e registra os matchers do jest-dom:

```ts
// src/test/setup.ts
import '@testing-library/jest-dom/vitest';
import { cleanup } from '@testing-library/react';
import { afterEach } from 'vitest';

afterEach(() => {
  cleanup();
});
```

## O que testar em cada pasta

| Pasta | O que comprovar | Como |
| --- | --- | --- |
| `c4/` | Mapeamento de cada `type` e `info.kind` para a forma C4, rótulo das integrações com `description`, `mode` e `protocol`, layout com posição para todos os nós e saída de cada conversor de exportação. | Funções puras, sem renderizar. |
| `services/` | URL montada a partir de `VITE_API_URL`, método, corpo enviado, conversão da resposta e erro com o `detail` do `ProblemDetail` quando a API recusa. | `fetch` simulado com `vi.stubGlobal` e a URL com `vi.stubEnv`. |
| `hooks/` | Estados de carregamento, sucesso e erro e as sugestões do autocompletar conforme a pessoa digita. | `renderHook` com o módulo de `services/` simulado. |
| `components/` | Comportamento visível e acessível: sugestões do autocompletar, operação por teclado, opção de salvar termo novo, termo final após a normalização e mensagens de erro. | `render` e `userEvent`. |
| `views/` | Coordenação da tela: envio do formulário, exibição do erro devolvido pela API, escolha de versão restrita às disponíveis, origem da versão no resultado da busca e alternativa textual do desenho C4. | `render` e `userEvent`, com hooks e componentes reais e só `services/` simulado. |

O módulo de `services/` lê `import.meta.env.VITE_API_URL` ao montar a URL, e não ao ser importado, para que `vi.stubEnv` tenha efeito.

## Limites do teste unitário

- Não renderizar o canvas do React Flow no `jsdom`, que não calcula layout nem dimensões. Testar as funções de `c4/` e a alternativa textual do desenho; o desenho na tela, o clique em um nó e os downloads de exportação são comprovados em [e2e-tests-frontend.md](e2e-tests-frontend.md).
- Não chamar o backend real nem exigir que ele esteja em execução; a rede é substituída na fronteira de `services/`.
- Não reimplementar nos testes as regras de domínio do backend. O frontend exibe a recusa da API; o teste comprova que a mensagem aparece a partir de uma resposta simulada, e a regra em si é testada no backend.
- Não verificar classes do Tailwind, estrutura interna do DOM nem snapshots de componentes inteiros.

## Consultas e interações

- Localizar elementos como a pessoa os percebe, nesta ordem: `getByRole` com `name`, `getByLabelText` e `getByText`. Usar `getByTestId` somente quando não houver alternativa acessível; nunca localizar por classe CSS.
- Usar `userEvent`, criado com `userEvent.setup()` em cada teste, em vez de `fireEvent`.
- Aguardar resultados assíncronos com `findBy*` ou `waitFor`, nunca com esperas fixas.
- Verificar com os matchers do jest-dom, como `toBeVisible`, `toHaveValue`, `toHaveAccessibleName` e `toBeDisabled`.
- Comprovar a operação por teclado nos fluxos que a exigem, como o autocompletar do dicionário, conforme a acessibilidade definida no PRD.

## Cenários e legibilidade

- Usar `describe` com o nome da unidade testada e títulos de `it` em português que descrevam a condição e o resultado, como `it('oferece salvar como termo novo quando não há sugestões')`.
- Organizar cada teste em preparação, ação e verificação, separadas por linhas em branco. Manter um comportamento por teste.
- Usar funções de fixture tipadas, como `makeCatalogComponent(overrides)`, com dados sintéticos do domínio (`pcr`, `connector-cd-plugin`, `atlante`). Nunca usar `any`.
- Priorizar pelo risco: conversores de exportação e mapeamento C4, tratamento de erros em `services/`, autocompletar do dicionário, escolha de versões por produto e origem da versão na busca.
- Para saídas textuais longas dos conversores de exportação, comparar com o texto esperado de um grafo pequeno. Snapshot em arquivo só é aceito nesses casos; revisar cada diferença e nunca atualizar snapshots com `-u` sem entender a mudança.
- Ao corrigir um defeito, adicionar o cenário que reproduz a regressão.

## Mocks e determinismo

- Simular apenas as fronteiras: `fetch` nos testes de `services/` e o módulo de `services/` (com `vi.mock` e `vi.mocked`) nos testes de hooks e views.
- Não simular hooks em testes de views sem necessidade; isso esconderia a integração que o teste deve verificar.
- Controlar o tempo com `vi.useFakeTimers()` e `vi.setSystemTime`. Com timers simulados, criar o `userEvent` com `advanceTimers: vi.advanceTimersByTime`.
- Não depender de ordem de execução, horário real, rede ou dados compartilhados mutáveis.

## Exemplos

Função pura de `c4/`, com um caso por mapeamento do `AGENTS.md`:

```ts
// src/c4/shapes.test.ts
import { describe, expect, it } from 'vitest';
import { toC4Shape } from './shapes';

describe('toC4Shape', () => {
  it.each([
    { type: 'application', kind: undefined, shape: 'Container' },
    { type: 'database', kind: 'relational', shape: 'ContainerDb' },
    { type: 'database', kind: 'non-relational', shape: 'ContainerDb' },
    { type: 'messaging', kind: 'queue', shape: 'ContainerQueue' },
    { type: 'messaging', kind: 'topic', shape: 'ContainerQueue' },
    { type: 'external', kind: 'person', shape: 'Person' },
    { type: 'external', kind: 'system', shape: 'System_Ext' },
  ] as const)('mapeia $type/$kind para $shape', ({ type, kind, shape }) => {
    expect(toC4Shape({ type, kind })).toBe(shape);
  });
});
```

Módulo de `services/`, com a rota ilustrativa `/products`:

```ts
// src/services/products.test.ts
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { createProduct } from './products';

const product = { name: 'pcr', segmentation: 'pagamentos', sub_segmentation: 'cartoes' };

describe('createProduct', () => {
  beforeEach(() => {
    vi.stubEnv('VITE_API_URL', 'http://api.test');
  });

  it('envia o produto para a API e devolve o produto criado', async () => {
    const fetchMock = vi.fn().mockResolvedValue(Response.json(product, { status: 201 }));
    vi.stubGlobal('fetch', fetchMock);

    const created = await createProduct(product);

    expect(created).toEqual(product);
    expect(fetchMock).toHaveBeenCalledWith(
      'http://api.test/products',
      expect.objectContaining({ method: 'POST', body: JSON.stringify(product) }),
    );
  });

  it('lança o detalhe do ProblemDetail quando a API recusa', async () => {
    const problem = { status: 409, detail: 'O produto pcr já existe' };
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(Response.json(problem, { status: 409 })));

    await expect(createProduct(product)).rejects.toThrow('O produto pcr já existe');
  });
});
```

Componente operado só pelo teclado. `DictionaryAutocomplete` é ilustrativo: recebe as sugestões já filtradas pelo hook e avisa a seleção ou a criação de um termo novo:

```tsx
// src/components/DictionaryAutocomplete.test.tsx
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import { DictionaryAutocomplete } from './DictionaryAutocomplete';

describe('DictionaryAutocomplete', () => {
  it('seleciona uma sugestão pelo teclado', async () => {
    const user = userEvent.setup();
    const onSelect = vi.fn();
    render(
      <DictionaryAutocomplete label="Tecnologia" suggestions={['postgres']}
        onInputChange={vi.fn()} onSelect={onSelect} onCreateTerm={vi.fn()} />,
    );

    await user.type(screen.getByRole('combobox', { name: 'Tecnologia' }), 'post');
    await user.keyboard('{ArrowDown}{Enter}');

    expect(onSelect).toHaveBeenCalledWith('postgres');
  });

  it('oferece salvar como termo novo quando não há sugestões', async () => {
    const user = userEvent.setup();
    const onCreateTerm = vi.fn();
    render(
      <DictionaryAutocomplete label="Tecnologia" suggestions={[]}
        onInputChange={vi.fn()} onSelect={vi.fn()} onCreateTerm={onCreateTerm} />,
    );

    await user.type(screen.getByRole('combobox', { name: 'Tecnologia' }), 'kafka');
    await user.keyboard('{ArrowDown}{Enter}');

    expect(onCreateTerm).toHaveBeenCalledWith('kafka');
  });
});
```

## Execução e revisão

Executar dentro de `frontend/`:

```sh
npx vitest run src/c4/shapes.test.ts   # um arquivo
npm run test                           # suíte completa, com cobertura
```

- Antes de concluir, executar também `npm run lint`, `npm run typecheck` e `npm run build`, conforme o `AGENTS.md`.
- Comprovar a cobertura mínima pelo relatório do Vitest; uma suíte passando ou a contagem de testes não comprova a meta.
- Informar comandos executados, resultados e limitações. Uma suíte que descobre zero testes não valida a mudança.

## Referências

- [Vitest: configuração](https://vitest.dev/config/), [mocks](https://vitest.dev/guide/mocking) e [cobertura](https://vitest.dev/guide/coverage).
- [Testing Library: prioridade das consultas](https://testing-library.com/docs/queries/about#priority) e [user-event](https://testing-library.com/docs/user-event/intro).
- [jest-dom](https://github.com/testing-library/jest-dom).
