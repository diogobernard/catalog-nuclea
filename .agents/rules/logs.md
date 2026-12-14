# Regras para logs

## Escopo

Aplicar ao criar, revisar ou alterar logs do backend: controllers, handlers de erro, adaptador MongoDB e configuração de logging do módulo `app`. Seguir também [java.md](java.md) e [folder-structure.md](folder-structure.md), preservando a independência do módulo `domain`.

Neste projeto, a única integração do backend é o MongoDB, acessado pelo Spring Data MongoDB. Não há integração HTTP com terceiros; se uma for adicionada, registrar a decisão na TechSpec e estender esta rule.

## Regra obrigatória: proteção de dados sensíveis

> **NUNCA REGISTRE VALORES SENSÍVEIS EM LOGS**, não os inclua em mensagens de erro e nunca confirme senhas ou chaves reais em exemplos ou documentação.

- Nunca registrar senhas, usuários com senha, a URI de conexão do MongoDB, tokens ou chaves.
- Não registrar dumps de variáveis de ambiente, arquivos `.env` ou objetos de configuração inteiros. Uma URI `mongodb://` ou `mongodb+srv://` pode conter usuário e senha.
- Aplicar a mesma proteção a mensagens de exceção, causas encadeadas e stack traces do driver, respostas HTTP de erro, testes, relatórios e evidências. Não passar uma exceção bruta ao logger quando sua mensagem ou suas causas puderem conter a URI de conexão.
- Substituir valores sensíveis integralmente por `[REMOVIDO]`; não revelar prefixos, sufixos, tamanho ou outros fragmentos. Quando não for possível sanitizar com segurança, omitir o conteúdo e registrar o motivo da omissão.
- Usar apenas placeholders explícitos, como `<DB_PASSWORD_FICTICIA>`, em exemplos e documentação.
- O catálogo não guarda dados pessoais nem credenciais, conforme o [PRD](../../tasks/prd-catalogo-app-init/prd.md). Mesmo assim, não registrar payloads completos nem textos livres, como `description`: o recurso, a operação e os identificadores (`product`, nome do componente, `origin_id`, `destination_id`, identificador do termo do dicionário) bastam para investigar.

## Características dos registros

- Registrar eventos com finalidade operacional clara: o que aconteceu, em qual componente e operação, qual foi o resultado e quais dados seguros permitem investigar o problema.
- Usar o mecanismo de logging do `app`, com SLF4J e logger associado à classe. Não usar `println`, `System.out`, `System.err` ou `printStackTrace` como logging da aplicação.
- Preferir mensagens parametrizadas e campos com nomes estáveis. Evitar interpolar objetos inteiros: o `toString` de um record inclui todos os componentes, inclusive textos livres.
- Incluir timestamp com fuso explícito, nível, logger, evento, recurso (`products`, `components`, `systems`, `integrations`, `dictionary`, `graph`, `search`), operação (`criar`, `editar`, `excluir`, `consultar`, `listar`, `buscar`) e os identificadores envolvidos.
- Neutralizar quebras de linha e caracteres de controle de entradas externas, como nomes de componentes, termos digitados no dicionário e filtros da busca, para evitar falsificação de registros.
- Não registrar em `INFO` cada requisição bem-sucedida, cada consulta ao MongoDB ou cada item de uma listagem.
- Não habilitar o log de consultas do Spring Data MongoDB (`MongoTemplate` em `DEBUG`) nem o `DEBUG` do driver fora de diagnóstico local.
- Validações de entrada (`400`), recusas por regra de domínio (versão fora das disponíveis, integração repetida, componente em uso) e ausência legítima de dados (`404`, lista vazia) são respostas previstas no contrato: não geram `ERROR` nem stack trace.

## Níveis de log

| Nível | Uso |
| --- | --- |
| `ERROR` | Falha de acesso ao MongoDB, timeout, falha ao criar os índices na inicialização ou erro inesperado que exige investigação. |
| `WARN` | Condição inesperada contornada pela aplicação, como retry observado do driver ou documento persistido fora do formato esperado (por exemplo, item de stack sem `version` nem `available_versions`). |
| `INFO` | Inicialização, encerramento, configuração efetiva sanitizada e eventos de negócio pouco frequentes, como termo novo no dicionário ou variação registrada como sinônimo. |
| `DEBUG` / `TRACE` | Diagnóstico técnico local, desabilitado por padrão, sem payloads ou credenciais. |

## Configuração registrada na inicialização

Registrar em `INFO`, uma vez por inicialização, somente parâmetros seguros e nomeados explicitamente:

- Host, porta e nome do banco do MongoDB, sem usuário, senha ou opções da URI.
- Timeouts configurados no cliente.
- Índices criados ou confirmados pela aplicação, como o único de `systems.product`.

Não serializar o objeto de propriedades inteiro para obter esses valores.

## Health checks

- **NÃO REGISTRAR LOGS DE HEALTH CHECKS.** Quando houver Actuator, excluir `/actuator/health` e seus subcaminhos, incluindo readiness e liveness, de logs de acesso, filtros de requisição, interceptadores e registros automáticos de entrada e saída.
- Não registrar chamadas, respostas, duração ou exceções produzidas exclusivamente por um health check, em nenhum nível. A exclusão deve considerar o caminho mesmo quando houver query string.
- Health checks consultam somente o MongoDB e não fazem parte da API do catálogo.

## Erros de acesso ao banco

- **SEMPRE REGISTRAR FALHAS DE ACESSO AO MONGODB**, incluindo retries observados do driver, na camada do adaptador no `app`. Não adicionar dependência de logging de infraestrutura ao `domain`.
- Registrar recurso, operação, tipo de erro, identificadores afetados e **mensagem original do erro, sanitizada**. Não substituí-la apenas por um texto genérico como `Erro no banco`.
- Uma chave duplicada (`DuplicateKeyException`) gerada por índice único não é falha de banco: é a recusa de uma regra de domínio sob concorrência, como o segundo sistema de um produto. O adaptador a traduz para a exceção do domínio, sem `ERROR`.
- Um timeout após o envio de uma escrita tem resultado desconhecido: não registrá-lo nem respondê-lo como gravação confirmada.
- Registrar o erro uma vez na camada responsável. Ao propagar ou traduzir a exceção, preservar a causa sem repetir o mesmo evento no controller ou handler.
- Não aplicar amostragem ou supressão que elimine o registro de falhas. As respostas HTTP ao cliente usam mensagens seguras do contrato, sem repassar a mensagem do driver.

Exemplos ilustrativos, com valores fictícios:

```text
ERROR evento=falha_banco recurso=systems operacao=criar product=pcr tipoErro=timeout duracaoMs=30000 mensagemOriginal="Timed out after 30000 ms while waiting for a server"
WARN evento=documento_inesperado recurso=components operacao=consultar componente=connector-cd-plugin campo=info.stack[1] mensagem="item sem version nem available_versions"
INFO evento=sinonimo_registrado recurso=dictionary termo=technology:postgres variacao="postgresDB"
```

## Verificação

- Ao implementar ou alterar logging, verificar os registros emitidos nos cenários de falha: mensagem original sanitizada, chave duplicada tratada como recusa e ausência de credenciais e da URI de conexão.
- Verificar que requisições bem-sucedidas e recusas previstas no contrato não geram `ERROR` nem stack trace.
- Usar valores exclusivamente fictícios nos testes e comprovar que dados sensíveis não aparecem nas mensagens, causas, stack traces nem respostas de erro.
- Verificar que chamadas ao health e a seus subcaminhos não geram logs, incluindo respostas de falha e chamadas com query string.
- Executar os testes afetados da camada apropriada conforme [unit-tests.md](unit-tests.md) e [e2e-tests.md](e2e-tests.md). Para alterações apenas nesta documentação, conferir conteúdo, caminhos e links.
