# Catálogo de aplicações

O catálogo registra produtos, componentes, tecnologias e integrações. Pela interface, você pode consultar a arquitetura C4 de um produto e buscar componentes por tecnologia e versão.

| Serviço | Endereço local |
| --- | --- |
| **Página web** | **[http://localhost:5173](http://localhost:5173)** |
| API REST | `http://localhost:8080` · [Produtos em JSON](http://localhost:8080/products) · [Saúde da API](http://localhost:8080/actuator/health) |
| MongoDB | `mongodb://localhost:27017/catalog` |

[Iniciar o ambiente](#como-iniciar-localmente) · [Exemplos de curl](#api-do-backend-com-curl) · [Parar os serviços](#como-parar) · [Alterar portas](#como-alterar-portas-e-conexões)

## Como iniciar localmente

Você precisa do **Docker com Docker Compose** em execução, do **JDK 25** e do **Node.js com npm** (recomendamos a série 24 a partir da versão 24.15). O projeto inclui o Maven Wrapper, que baixa o Maven na primeira execução.

### Com um único comando

No macOS ou Linux, com Bash e curl instalados, execute na raiz do projeto

```sh
./iniciar.sh
```

O [script](iniciar.sh) instala as dependências da interface quando necessário, inicia o MongoDB pelo Docker Compose e aguarda o banco responder antes de subir a API e a interface. No macOS, ele seleciona o JDK 25 automaticamente. No Linux, configure `JAVA_HOME` se o JDK padrão for outro.

Quando aparecer **Catálogo pronto!**, abra **[http://localhost:5173](http://localhost:5173)**. Mantenha o terminal aberto para acompanhar os logs. Use outro terminal para executar os [exemplos de curl](#api-do-backend-com-curl).

Para encerrar, pressione **Ctrl+C**. O script para a interface, a API e o MongoDB que ele iniciou, preservando os dados. Se o MongoDB do projeto já estava em execução, ele continua ligado.

O script configura `VITE_API_URL` e `CATALOG_CORS_ALLOWED_ORIGINS` apenas para a execução atual e preserva o arquivo `frontend/.env`. Para usar outras portas, por exemplo, execute

```sh
SERVER_PORT=8081 FRONTEND_PORT=5174 ./iniciar.sh
```

Nesse caso, acesse [http://localhost:5174](http://localhost:5174) e use `API=http://localhost:8081` nos exemplos de curl.

### Inicialização manual

Abra dois terminais na raiz do repositório. O Docker Compose sobe o MongoDB em segundo plano. A API e a interface rodam em primeiro plano, cada uma em seu terminal.

#### Terminal 1 — MongoDB e API

O Maven exige o JDK 25. Se houver várias versões instaladas no macOS, selecione o JDK 25 neste terminal com `export JAVA_HOME=$(/usr/libexec/java_home -v 25)`.

```sh
cd backend
./mvnw -v
docker compose up -d mongo
docker compose ps
./mvnw -pl app -am spring-boot:run
```

Confira se `./mvnw -v` mostra Java 25 e se o serviço `mongo` aparece em execução. A API cria os índices do banco automaticamente ao iniciar.

Quando a API estiver pronta, [abra a verificação de saúde](http://localhost:8080/actuator/health). A resposta deve conter `"status":"UP"`. Para conferir a leitura do banco, acesse [a lista de produtos](http://localhost:8080/products). Em um banco vazio, a resposta é `[]`.

#### Terminal 2 — Interface web

Na primeira execução, crie o arquivo de configuração a partir do [exemplo](frontend/.env.example) e instale as dependências. O comando abaixo preserva um `.env` existente.

```sh
cd frontend
test -f .env || cp .env.example .env
npm ci
npm run dev -- --strictPort
```

Abra **[http://localhost:5173](http://localhost:5173)**. A página inicial leva à [lista de produtos](http://localhost:5173/products). Você também pode abrir [Componentes](http://localhost:5173/components), [Dicionário](http://localhost:5173/dictionary) ou [Busca](http://localhost:5173/search).

A opção `--strictPort` impede que o Vite troque de porta automaticamente e use uma origem que a API não permite.

Nas próximas execuções, repita os comandos do terminal 1 e rode apenas `npm run dev -- --strictPort` dentro de `frontend/`. Repita `npm ci` se as dependências mudarem.

## API do backend com curl

Com o MongoDB e a API em execução, abra outro terminal. Os exemplos usam a mesma variável `API` e dispensam autenticação.

### Verificar a API e consultar o catálogo

```sh
API=http://localhost:8080

curl -i "$API/actuator/health"
curl -i "$API/products"
curl -i "$API/products?include_inactive=true"
curl -i "$API/components?type=application"
curl -i "$API/dictionary/terms?category=language"
curl -i "$API/search"
```

### Criar um produto de exemplo com uma aplicação e um banco

Execute os blocos na ordem indicada em um banco local vazio. Os dados ficam gravados. Repetir um cadastro pode retornar `409 Conflict`.

**1. Cadastre os termos do dicionário.** O produto, os componentes e a integração usam essas chaves. Se um termo estiver ausente, a API retorna `422 unknown-term`.

```sh
curl -i "$API/dictionary/terms" -H 'Content-Type: application/json' \
  -d '{"category":"segmentation","key":"pagamentos","label":"Pagamentos"}'
curl -i "$API/dictionary/terms" -H 'Content-Type: application/json' \
  -d '{"category":"sub-segmentation","key":"cartoes","label":"Cartões"}'
curl -i "$API/dictionary/terms" -H 'Content-Type: application/json' \
  -d '{"category":"language","key":"java","label":"Java"}'
curl -i "$API/dictionary/terms" -H 'Content-Type: application/json' \
  -d '{"category":"technology","key":"postgres","label":"PostgreSQL"}'
curl -i "$API/dictionary/terms" -H 'Content-Type: application/json' \
  -d '{"category":"protocol","key":"jdbc","label":"JDBC"}'
```

**2. Crie o produto e os dois componentes.** O parâmetro `-d` faz o curl enviar uma requisição `POST`. Cada criação bem-sucedida retorna `201 Created`.

```sh
curl -i "$API/products" -H 'Content-Type: application/json' \
  -d '{
    "name":"pcr", "label":"Pagamentos com Cartão",
    "segmentation":"pagamentos", "sub_segmentation":"cartoes"
  }'

curl -i "$API/components" -H 'Content-Type: application/json' \
  -d '{
    "name":"pcr-api", "type":"application",
    "info":{"language":{"name":"java","version":"25"}}
  }'

curl -i "$API/components" -H 'Content-Type: application/json' \
  -d '{
    "name":"pcr-db", "type":"database",
    "info":{"technology":"postgres","kind":"relational","version":"16"}
  }'
```

**3. Monte o sistema e crie a integração.** Os dois componentes precisam pertencer ao sistema do produto antes de serem conectados.

```sh
curl -i "$API/systems" -H 'Content-Type: application/json' \
  -d '{
    "product":"pcr",
    "components":[{"component":"pcr-api","version":"1.0"},{"component":"pcr-db"}]
  }'

curl -i "$API/integrations" -H 'Content-Type: application/json' \
  -d '{
    "product":"pcr", "origin_id":"pcr-api", "destination_id":"pcr-db",
    "mode":"sync", "protocol":"jdbc", "permission":"write",
    "description":"Grava pagamentos"
  }'
```

### Conferir o resultado

Abra o [desenho C4 do produto](http://localhost:5173/products/pcr/diagram). A seta deve sair de `pcr-api` e chegar a `pcr-db`. Para conferir os mesmos dados pela API, use os comandos abaixo.

```sh
curl -i "$API/products/pcr"
curl -i "$API/components/pcr-api"
curl -i "$API/components/pcr-db/usages"
curl -i "$API/systems/pcr"
curl -i "$API/integrations?product=pcr"
curl -i "$API/products/pcr/graph"
curl -i "$API/search?product=pcr&technology=postgres&version=16"
```

### Alterar o nome de exibição do produto

Use `PATCH` com JSON Merge Patch. Os campos omitidos permanecem como estão.

```sh
curl -i -X PATCH "$API/products/pcr" \
  -H 'Content-Type: application/merge-patch+json' \
  -d '{"label":"Pagamentos com Cartão de Crédito"}'
```

Para gerar a documentação completa da API com exemplos de requisições, respostas e erros, execute `./mvnw verify` em `backend/` com o Docker ativo. Abra `backend/app/target/generated-docs/index.html` no navegador.

## Como parar

Se usou `./iniciar.sh`, pressione `Ctrl+C` no terminal do script.

Se iniciou os serviços manualmente, pressione `Ctrl+C` no terminal da interface e depois no da API. No terminal da API, ainda em `backend/`, execute o comando abaixo para parar o MongoDB e preservar os dados no volume `catalog-mongo-data`.

```sh
docker compose stop mongo
```

## Como alterar portas e conexões

| Configuração | Onde definir | Valor para uso local |
| --- | --- | --- |
| Conexão da API com o MongoDB | Variável de ambiente `SPRING_DATA_MONGODB_URI` no terminal 1 | `mongodb://localhost:27017/catalog` |
| Porta da API | Variável de ambiente `SERVER_PORT` no terminal 1 | `8080` |
| Origem da interface permitida pela API | Variável de ambiente `CATALOG_CORS_ALLOWED_ORIGINS` no terminal 1 | `http://localhost:5173` |
| Endereço da API usado pela interface | `VITE_API_URL` em `frontend/.env` | `http://localhost:8080` |

Se a porta `8080` estiver ocupada, inicie a API com `SERVER_PORT=8081 ./mvnw -pl app -am spring-boot:run` em `backend/`. Defina `VITE_API_URL=http://localhost:8081` em `frontend/.env` e reinicie o Vite.

Se precisar mudar a porta da interface, rode `npm run dev -- --port 5174 --strictPort` em `frontend/` e reinicie a API com `CATALOG_CORS_ALLOWED_ORIGINS=http://localhost:5174` no ambiente.

## Como testar o script de inicialização

Na raiz, execute `./scripts/testar-inicio.sh` com as portas `37137`, `39020` e `39021` livres. O teste usa um MongoDB temporário, verifica o acesso à interface e à API e simula `Ctrl+C` em dois cenários. No primeiro, o script inicia os três serviços. No segundo, o MongoDB já está ativo e deve continuar rodando até o fim do teste.
