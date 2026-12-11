# Regras para logs

## Escopo

Aplicar ao criar, revisar ou alterar logs da aplicação, dos adaptadores de banco, da configuração de observabilidade, do gerador de datasets, das simulações Gatling e dos scripts de execução. Seguir também [kotlin.md](kotlin.md) e [folder-structure.md](folder-structure.md), preservando a independência do módulo `domain`.

Neste projeto, as integrações são os quatro bancos acessados pelos drivers (MongoDB, Cassandra, DynamoDB Local e PostgreSQL). Não há integração HTTP com terceiros; se uma for adicionada, registrar a decisão na TechSpec e estender esta rule.

## Regra obrigatória: proteção de dados sensíveis

> **NUNCA REGISTRE VALORES SENSÍVEIS EM LOGS**, não os inclua em mensagens de erro e nunca confirme senhas ou chaves reais em exemplos ou documentação.

- Nunca registrar senhas, usuários com senha, strings de conexão completas, tokens ou chaves. Isso inclui as credenciais do PostgreSQL, MongoDB e Cassandra e as credenciais fictícias exigidas pelo SDK para o DynamoDB Local (`aws.accessKeyId`, `aws.secretAccessKey`).
- Não registrar dumps de variáveis de ambiente, arquivos `.env` ou objetos de configuração inteiros. Strings de conexão (`jdbc:`, `mongodb://`) podem conter credenciais.
- Aplicar a mesma proteção a mensagens de exceção, causas encadeadas e stack traces dos drivers, respostas HTTP de erro, testes, relatórios e evidências. Não passar uma exceção bruta ao logger quando sua mensagem ou suas causas puderem conter a string de conexão.
- Substituir valores sensíveis integralmente por `[REMOVIDO]`; não revelar prefixos, sufixos, tamanho ou outros fragmentos. Quando não for possível sanitizar com segurança, omitir o conteúdo e registrar o motivo da omissão.
- Usar apenas placeholders explícitos, como `<DB_PASSWORD_FICTICIA>`, em exemplos e documentação.
- Os pagamentos são sintéticos. Mesmo assim, não registrar payloads completos: `paymentId`, `sellerId`, banco, operação e `runId` bastam para investigar.

## Regra obrigatória: logs não distorcem o benchmark

> **O LOG FAZ PARTE DO CUSTO MEDIDO.** A configuração de logging deve ser idêntica para os quatro adaptadores e registrada em cada execução.

- Não registrar em `INFO` cada requisição bem-sucedida, cada consulta ao banco ou cada item de uma listagem. Durante a carga medida, sucesso é contado por métricas e pelo relatório do Gatling, não por log.
- Não habilitar logging de queries, wire logging ou `DEBUG` dos drivers durante execuções medidas. Diagnóstico detalhado só em execução separada, marcada como não comparável.
- Usar o mesmo nível, formato, appender e política síncrona/assíncrona em todos os bancos. Um adaptador não pode ter logs extras que os demais não têm.
- Registrar o volume de logs gerado em cada execução quando houver diferença relevante entre bancos, por exemplo, por falhas concentradas em um deles.
- Logs não substituem as métricas exigidas pelo relatório (latência, throughput, erros, consultas internas, tempo de merge) e não devem alterar o resultado da operação.

## Características dos registros

- Registrar eventos com finalidade operacional clara: o que aconteceu, em qual componente e operação, qual foi o resultado e quais dados seguros permitem investigar o problema.
- Usar o mecanismo de logging do `app`, com SLF4J e logger associado à classe. Não usar `println`, `System.out`, `System.err` ou `printStackTrace` como logging da aplicação; nos scripts e no gerador, manter mensagens controladas e sem credenciais.
- Preferir mensagens parametrizadas e campos com nomes estáveis. Evitar interpolação de objetos inteiros e chamadas a `toString()` que possam expor dados ou executar trabalho desnecessário no caminho medido.
- Incluir timestamp com fuso explícito, nível, logger, evento, banco (`mongo`, `cassandra`, `dynamodb`, `postgres`), operação (`gravar`, `buscar_por_id`, `listar`) e `runId` quando disponível.
- Neutralizar quebras de linha e caracteres de controle de entradas externas, como `sellerId` e `cursor`, para evitar falsificação de registros.
- Validações esperadas de entrada (`400`) e ausência legítima de dados (`404`, lista vazia) não geram `ERROR` nem stack trace.

## Níveis de log

| Nível | Uso |
| --- | --- |
| `ERROR` | Falha definitiva de acesso ao banco, falha parcial de escrita, timeout com resultado desconhecido ou erro inesperado que exige investigação. |
| `WARN` | Retry inevitável do driver/SDK observado, condição degradada ou projeção/reconciliação executada (por exemplo, `projecao_executada` no Cassandra). |
| `INFO` | Inicialização, encerramento, configuração efetiva sanitizada e eventos de fase da execução (início/fim de warm-up, medição, validação). |
| `DEBUG` / `TRACE` | Diagnóstico técnico controlado, desabilitado em execuções medidas, sem payloads ou credenciais. |

## Configuração registrada na inicialização

A especificação exige registrar a configuração de cada execução. Registrar em `INFO`, uma vez por inicialização, somente parâmetros seguros e nomeados explicitamente:

- Banco e versão do driver; host e porta sem credenciais; tamanho do pool; timeouts de conexão e de requisição; política de retry do driver.
- Consistência configurada: write concern do MongoDB, consistency level do Cassandra, leitura forte do DynamoDB Local, isolamento do PostgreSQL.
- Variante e modelagem: `N` de buckets, PostgreSQL baseline ou particionado.

Não serializar o objeto de propriedades inteiro para obter esses valores.

## Health checks

- **NÃO REGISTRAR LOGS DE HEALTH CHECKS.** Excluir `/actuator/health` e seus subcaminhos, incluindo readiness e liveness, de logs de acesso, filtros de requisição, interceptadores e registros automáticos de entrada e saída.
- Não registrar chamadas, respostas, duração ou exceções produzidas exclusivamente por um health check, em nenhum nível. A exclusão deve considerar o caminho mesmo quando houver query string.
- Health checks consultam somente o banco do próprio adaptador e não fazem parte dos 12 endpoints funcionais.

## Erros de acesso aos bancos

- **SEMPRE REGISTRAR FALHAS DE ACESSO AO BANCO**, incluindo retries do driver e falhas parciais, na camada do adaptador no `app`. Não adicionar dependência de logging de infraestrutura ao `domain`.
- Registrar banco, operação, tipo de erro, `runId` quando disponível, `paymentId` ou consulta afetada e **mensagem original do erro, sanitizada**. Não substituí-la apenas por um texto genérico como `Erro no banco`.
- Diferenciar falha confirmada de **resultado desconhecido** (timeout após envio da escrita). O resultado desconhecido nunca é registrado nem contado como persistência confirmada; o `paymentId` vai para a lista de verificação e reconciliação da execução.
- No Cassandra, uma falha ao gravar a projeção `payments_by_seller_period` a partir da tabela principal `payments` é registrada em `ERROR` por pagamento. O log não é o mecanismo de reparo: o estado `PENDING` fica persistido em `payments` e o resultado da projeção vai para o relatório da execução.
- Registrar o erro uma vez na camada responsável. Ao propagar ou traduzir a exceção, preservar a causa sem repetir o mesmo evento no controller ou handler.
- Não aplicar amostragem ou supressão que elimine o registro de falhas. As respostas HTTP ao cliente usam mensagens seguras do contrato, sem repassar a mensagem do driver.

Exemplos ilustrativos, com valores fictícios:

```text
ERROR evento=falha_banco banco=cassandra operacao=gravar runId=run-0001 paymentId=018f58e4-7c61-7a7d-9f71-6f0661023e5b tipoErro=falha_parcial projecaoPorId=gravada projecaoPorSeller=falhou mensagemOriginal="Operation timed out"
ERROR evento=falha_banco banco=postgres operacao=gravar runId=run-0001 paymentId=018f58e4-7c61-7a7d-9f71-6f0661023e5c tipoErro=resultado_desconhecido duracaoMs=2000 mensagemOriginal="Read timed out"
WARN evento=retry_driver banco=dynamodb operacao=listar runId=run-0001 tentativa=2 mensagemOriginal="Unable to execute HTTP request"
```

## Verificação

- Ao implementar ou alterar logging, verificar os registros emitidos nos cenários de falha: mensagem original sanitizada, distinção entre falha e resultado desconhecido e ausência de credenciais e strings de conexão.
- Verificar que a configuração de logging é igual para os quatro adaptadores e que execuções medidas não emitem logs por requisição bem-sucedida.
- Usar valores exclusivamente fictícios nos testes e comprovar que dados sensíveis não aparecem nas mensagens, causas, stack traces nem respostas de erro.
- Verificar que chamadas ao health e a seus subcaminhos não geram logs, incluindo respostas de falha e chamadas com query string.
- Executar os testes afetados da camada apropriada conforme [unit-tests.md](unit-tests.md) e [e2e-tests.md](e2e-tests.md). Para alterações apenas nesta documentação, conferir conteúdo, caminhos e links.
