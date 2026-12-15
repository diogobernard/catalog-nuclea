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

### Gerenciar o ambiente em segundo plano

No macOS ou Linux, com Bash e curl instalados, execute na raiz do projeto o comando abaixo. No Red Hat Enterprise Linux e derivados, use o [script próprio](#no-red-hat-enterprise-linux), que confere os pré-requisitos e registra cada etapa em log.

```sh
./run-app.sh iniciar
```

O [script](run-app.sh) instala as dependências da interface quando necessário, aguarda o MongoDB, sobe a API e o Vite e verifica se ambos respondem. Quando aparecer **Catálogo pronto!**, abra **[http://localhost:5173](http://localhost:5173)**. O terminal fica livre e pode ser fechado.

| Comando | Efeito |
| --- | --- |
| `./run-app.sh` ou `./run-app.sh iniciar` | Inicia os serviços em segundo plano. |
| `./run-app.sh parar` | Encerra a interface e a API do script. Para o MongoDB apenas se o script o iniciou. Preserva os dados. |
| `./run-app.sh reiniciar` | Para e inicia o ambiente com as variáveis do terminal atual. |
| `./run-app.sh zerar --confirmar` | Apaga os dados locais das cinco coleções do catálogo. |
| `./run-app.sh --help` | Mostra os comandos disponíveis. |

Se a versão anterior do script ainda estiver rodando, encerre-a uma vez com `Ctrl+C` antes de iniciar. O script guarda os identificadores dos processos e os logs em `.catalog/`. Os logs são substituídos a cada inicialização. Para acompanhá-los, execute

```sh
tail -f .catalog/backend.log .catalog/frontend.log
```

`Ctrl+C` encerra apenas o acompanhamento dos logs. Para ver os logs do banco, use `docker compose -f backend/compose.yaml logs -f mongo`.

No macOS, o script seleciona o JDK 25 automaticamente. No Linux, configure `JAVA_HOME` se o JDK padrão for outro. O script ajusta `VITE_API_URL` e `CATALOG_CORS_ALLOWED_ORIGINS` sem alterar `frontend/.env`. Para usar outras portas, informe-as ao iniciar ou reiniciar.

```sh
SERVER_PORT=8081 FRONTEND_PORT=5174 ./run-app.sh reiniciar
```

Nesse caso, acesse [http://localhost:5174](http://localhost:5174) e use `API=http://localhost:8081` nos exemplos de curl.

### Zerar o banco local

**A exclusão é permanente.** Faça backup se precisar dos dados. Evite gravações durante a limpeza. O comando abaixo remove os documentos de `products`, `components`, `systems`, `integrations` e `dictionary` no banco `catalog` do serviço local `mongo` do Compose. Preserva índices, volume e outros bancos.

```sh
./run-app.sh zerar --confirmar
```

A limpeza exige `--confirmar` e um Docker local. Se definir `SPRING_DATA_MONGODB_URI`, use `localhost` ou `127.0.0.1`, a porta publicada pelo Compose e o banco `catalog`. Com a aplicação ativa, atualize a página após a limpeza. Se o ambiente estiver parado, o script inicia somente o MongoDB e volta a pará-lo ao terminar.

### No Red Hat Enterprise Linux

No RHEL e derivados (Rocky Linux, AlmaLinux e CentOS Stream), use o [`run-app-rhel.sh`](run-app-rhel.sh). Os comandos `iniciar`, `parar`, `reiniciar` e `zerar --confirmar` e as variáveis `SERVER_PORT`, `FRONTEND_PORT` e `SPRING_DATA_MONGODB_URI` funcionam como no `run-app.sh`. Antes de iniciar, o script confere os pré-requisitos e, se faltar algum, informa o comando `dnf` que resolve.

| Comando | Efeito |
| --- | --- |
| `./run-app-rhel.sh` ou `./run-app-rhel.sh iniciar` | Confere os pré-requisitos e inicia os serviços em segundo plano. |
| `./run-app-rhel.sh parar` | Encerra a interface e a API. Para o MongoDB apenas se o script o iniciou. Preserva os dados. |
| `./run-app-rhel.sh reiniciar` | Para e inicia o ambiente com as variáveis do terminal atual. |
| `./run-app-rhel.sh zerar --confirmar` | Apaga os dados locais das cinco coleções do catálogo. |
| `./run-app-rhel.sh diagnostico` | Mostra sistema, versões das ferramentas, situação dos serviços e uso das portas, sem alterar nada. |
| `DEBUG=1 ./run-app-rhel.sh <comando>` | Executa o comando, mostra o log no terminal e grava o rastreio de cada linha executada. |
| `./run-app-rhel.sh --help` | Mostra os comandos disponíveis. |

Instale os pré-requisitos uma vez:

```sh
sudo dnf install -y curl unzip procps-ng iproute java-25-openjdk-devel
sudo dnf module install -y nodejs:22/common   # RHEL 8 e 9; no RHEL 10: sudo dnf install -y nodejs nodejs-npm
```

Instale também o Docker Engine com o plugin Compose pelo [guia oficial para RHEL](https://docs.docker.com/engine/install/rhel/). O Podman que acompanha o RHEL, mesmo com o pacote `podman-docker`, não é aceito. Depois, ative o serviço e dê ao seu usuário acesso ao Docker; a permissão vale a partir do próximo login.

```sh
sudo systemctl enable --now docker
sudo gpasswd -a "$USER" docker
```

- O `unzip` é obrigatório. Sem ele, o Maven Wrapper baixa o Maven em `.tar.gz`, mas confere o arquivo com o checksum do `.zip`, e a API não sobe.
- O script procura o JDK 25 em `JAVA_HOME`, no `javac` do `PATH` e em `/usr/lib/jvm/`. Se `JAVA_HOME` apontar para outra versão, ele avisa e usa o JDK 25 encontrado.
- O Node.js precisa ser da versão 22.12 ou mais recente, exigida pelo Vite do projeto. Não use o Node.js do snap: no RHEL 8 ele exige uma glibc mais nova que a do sistema (`GLIBC_2.29 not found`) e, executado como root, falha com `permanently dropping privs did not work`. Remova-o com `sudo snap remove node` e instale o do `dnf`.
- Execute o script com o seu usuário, sem `sudo` nem `pbrun`. Privilégio só é necessário na instalação acima. Executado como root, o script deixa em `.catalog/`, `frontend/node_modules` e `backend/` arquivos que o seu usuário não consegue alterar. Para devolvê-los, use `sudo chown -R "$USER": .catalog frontend/node_modules backend`.

Para investigar um problema, use `diagnostico` ou repita o comando com `DEBUG=1`, como na tabela acima, e acompanhe o log do script:

```sh
tail -f .catalog/run-app-rhel.log
```

O `.catalog/run-app-rhel.log` registra cada etapa com data, nível e função: comandos executados com código de saída e duração, versões encontradas, a situação HTTP da API e da interface durante a espera e as falhas inesperadas com linha e comando. Se a API ou a interface cair, o terminal mostra as últimas 40 linhas do log do serviço. Ao chegar a 5 MiB, o log do script passa para `run-app-rhel.log.1`. Os logs da API e da interface da execução anterior ficam em `.catalog/backend.log.1` e `.catalog/frontend.log.1`. O valor de `SPRING_DATA_MONGODB_URI`, que pode conter senha, nunca é gravado, nem com `DEBUG=1`.

Os dois scripts compartilham a pasta `.catalog/`: os serviços iniciados por um podem ser parados pelo outro, e os dois não executam ao mesmo tempo.

### Navegação Java no IntelliJ IDEA

Abra a raiz `catalog-nuclea/` e selecione o **JDK 25** em **File → Project Structure → Project → SDK**. A configuração do projeto vincula o [POM agregador](backend/pom.xml). Aguarde a sincronização do Maven e a indexação.

Se os arquivos aparecerem como *Java file outside source root*, clique com o botão direito em `backend/pom.xml` e escolha **Add as Maven Project**. Se o projeto já estiver vinculado, use **Reload All Maven Projects** na janela Maven. Confira se aparecem os módulos `app` e `domain`. Para testar, abra `ProductController.java` e use `⌘B` no macOS ou `Ctrl+B` no Linux/Windows sobre `FindProduct` para abrir a interface no módulo `domain`.

Se o IntelliJ marcar imports do Spring como inválidos e o log mostrar `NoClassDefFoundError: org/apache/maven/project/ProjectUtils`, use **Settings → Build, Execution, Deployment → Build Tools → Maven → Maven home path → Bundled (Maven 3)**. Confirme com **OK** e execute **Reload All Maven Projects** em **Find Action**. A preferência é local. No IntelliJ IDEA 2026.3.1, o Maven integrado 3.9.16 resolveu a importação. Para executar os builds e testes, use `./mvnw` em `backend/`, pois o projeto exige Maven 3.10.x.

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

Se usou o script, execute `./run-app.sh parar` (ou `./run-app-rhel.sh parar`) na raiz do repositório.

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

Na raiz, execute `./scripts/testar-inicio.sh` com as portas `37137`, `39020` e `39021` livres. O teste usa uma cópia temporária da interface e um projeto Compose isolado. Verifica a API, o CORS, a interface, o bloqueio de início duplicado, a persistência no reinício, a limpeza com confirmação, a preservação de outro banco e a parada com MongoDB novo ou já ativo.

Para testar o script do RHEL, execute `./scripts/testar-inicio.sh run-app-rhel.sh` numa máquina RHEL ou derivada. Além do mesmo roteiro, o teste confere o log e o comando `diagnostico`.
