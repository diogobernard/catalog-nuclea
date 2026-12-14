# Regras para testes E2E do frontend — interface do catálogo

## Escopo e ambiente

Os E2E do frontend validam, pelo navegador, os fluxos críticos do [PRD](../../tasks/prd-catalogo-app-init/prd.md) com frontend, backend e MongoDB reais. Seguir também [tests-frontend.md](tests-frontend.md), [javascript-typescript.md](javascript-typescript.md) e [folder-structure.md](folder-structure.md). Não invente telas, rotas ou mensagens: elas vêm do PRD e da TechSpec.

Os testes unitários do frontend seguem [unit-tests-frontend.md](unit-tests-frontend.md); os E2E da API, [e2e-tests.md](e2e-tests.md). Variações de regras de domínio são comprovadas nessas suítes, não aqui.

- Usar Playwright com TypeScript na pasta `e2e/` da raiz, com `package.json` e `playwright.config.ts` próprios, fora de `frontend/` e `backend/`.
- Subir o ambiente pelo `webServer` do `playwright.config.ts`: o backend (`./mvnw -pl app -am spring-boot:run` em `../backend`) e o frontend (em `../frontend`), em portas próprias, diferentes das de desenvolvimento. O `baseURL` é a URL do frontend dos E2E.
- Apontar o backend dos E2E para um MongoDB exclusivo e descartável, por `SPRING_DATA_MONGODB_URI`: um container próprio ou um banco `catalog-e2e` apagado no `globalSetup` antes da execução. Nunca usar o banco de desenvolvimento nem reaproveitar servidores que apontem para ele.
- Apontar o frontend dos E2E para o backend dos E2E por `VITE_API_URL`.
- Usar o Chromium como navegador padrão.

## Jornadas

Cada critério de aceitação de interface do PRD tem ao menos uma jornada:

- **Cadastro (`registration.spec.ts`):** produto, componentes, sistema e integração cadastrados pela interface aparecem nas listas, e é possível ir do produto ao seu sistema (CA-01, CA-02). Ao montar o sistema, a escolha da versão do atlante mostra só as versões disponíveis, e salvar sem escolher indica o campo pendente (CA-07). Nome de componente em uso exibe a mensagem da API (CA-03).
- **Exclusão de componente em uso (`registration.spec.ts`):** a exclusão é impedida e a tela lista os produtos e integrações que usam o componente (CA-04).
- **Dicionário (`dictionary.spec.ts`):** digitar `post` sugere `postgres` (CA-11); informar `POSTGRES` grava e exibe `postgres` (CA-12); um termo sem correspondência pode ser salvo e passa a ser sugerido (CA-14). Ao menos uma dessas jornadas é feita só pelo teclado.
- **Desenho C4 (`c4-diagram.spec.ts`):** cada elemento aparece com a forma C4 do seu tipo, e cada integração mostra descrição, modo e protocolo (CA-15); clicar em um componente abre seu cadastro (CA-16); o link do produto abre o seu desenho (CA-18); a alternativa textual lista os componentes e integrações.
- **Exportação (`export.spec.ts`):** cada formato gera um download com nome e extensão corretos e conteúdo válido (CA-17): assinatura PNG, raiz `<svg>`, JSON que pode ser lido e a estrutura inicial de Mermaid, XML do draw.io, Structurizr DSL e C4-PlantUML.
- **Busca (`search.spec.ts`):** o filtro por atlante na versão 1 mostra só os produtos com atlante 1 (CA-19); o filtro por jboss mostra os produtos e indica que a versão é fixa no componente (CA-20).

Mantenha poucas jornadas, completas e de alto valor. Não use E2E para percorrer combinações que um teste unitário ou de API cobre.

## Localizadores e asserções

- Localizar como a pessoa percebe a tela: `getByRole` com `name`, `getByLabel` e `getByText`. Usar `getByTestId` somente quando não houver alternativa acessível; nunca usar seletores CSS ou XPath, nem classes internas do React Flow (`.react-flow__node`).
- Os nós do desenho expõem um nome acessível com o nome do componente e a forma C4. Os testes usam esse nome, que também atende à acessibilidade.
- Usar asserções que aguardam o estado, como `await expect(locator).toBeVisible()` e `toHaveCount`. Não usar `page.waitForTimeout` nem verificar o estado com `isVisible()` seguido de `expect`.
- Capturar downloads com `page.waitForEvent('download')` e verificar `suggestedFilename()` e o conteúdo do arquivo salvo.

## Dados e isolamento

- Criar pela API do backend os dados que não fazem parte da jornada testada; usar a interface só para o fluxo validado. Nunca gravar diretamente no MongoDB.
- Centralizar a criação de dados em fixtures do Playwright (`test.extend`), em `e2e/fixtures/`, com um `APIRequestContext` cujo `baseURL` é a URL do backend dos E2E.
- Gerar nomes de produto e componente exclusivos por teste e por tentativa, a partir de `testInfo`, já que o nome do componente é seu `_id`. Assim os testes rodam em paralelo e são independentes.
- Usar somente dados sintéticos. Nunca incluir credenciais ou strings de conexão em nomes, mensagens, logs, traces ou relatórios.

## Legibilidade

- Manter um arquivo `*.spec.ts` por funcionalidade, com nomes em inglês, como nos exemplos acima.
- Escrever os títulos dos testes em português, descrevendo a jornada e o resultado. Usar `test.step` para nomear as etapas de jornadas longas.
- Organizar cada teste em Given/When/Then ou Arrange/Act/Assert.

Exemplo, com a rota ilustrativa `/products/:name/diagram`. A fixture `catalog` cria os dados pela API e devolve os nomes exclusivos:

```ts
// e2e/c4-diagram.spec.ts
import { expect, test } from './fixtures/catalog';

test('o link do produto abre o desenho e leva ao cadastro do componente', async ({ page, catalog }) => {
  const component = await catalog.createApplication('connector-cd-plugin');
  const product = await catalog.createProductWith([component]);

  await page.goto(`/products/${product}/diagram`);
  await page.getByLabel(`${component} (Container)`).click();

  await expect(page.getByRole('heading', { name: component })).toBeVisible();
});
```

## Execução e falhas

Executar dentro de `e2e/`:

```sh
npm install
npx playwright install chromium
npm test                       # playwright test
npx playwright test search     # arquivos cujo nome contém "search"
```

- Configurar `trace: 'on-first-retry'` e captura de tela em falhas. Repetições automáticas (`retries`) só no CI; um teste que passa apenas na repetição é instável e deve ser corrigido, não aceito.
- Informar resultado e limitações de ambiente. Uma suíte que descobre zero testes não valida a mudança.

## Referências

- [Playwright: boas práticas](https://playwright.dev/docs/best-practices), [localizadores](https://playwright.dev/docs/locators), [fixtures](https://playwright.dev/docs/test-fixtures), [`webServer`](https://playwright.dev/docs/test-webserver) e [downloads](https://playwright.dev/docs/downloads).
