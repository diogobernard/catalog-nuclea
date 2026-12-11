# Aplicações, observabilidade e CI/CD

Consultar esta referência conforme os componentes escolhidos. O exemplo invoice não determina o stack de outros projetos.

## Build, publicação e deploy do caso invoice

Os valores abaixo são da sessão de 24/11/2026. Em 25/11/2026 (`assets/examples/invoice-lab/k8s/50-apps.yaml`)
mudaram: banco `notafiscal`, `MANAGEMENT_SERVER_PORT=8081` com probes nessa porta, requests de
768Mi e limite de 1280Mi por app, `NOTA_FISCAL_OUTBOX_POLLING_ENABLED=false` (outbox só por CDC) e
imagem por digest gravada em `app-image`. O agente Java é baixado pelo build na versão de
`apm-java-agent-version` quando falta; uma versão diferente já presente interrompe o build em vez
de ser apagada.

Ler Dockerfile e application.yaml atuais. O Dockerfile usa Eclipse Temurin Java 21 para build Gradle :app:bootJar e runtime. Gerar linux/arm64 com buildx para t4g; verificar image inspect. Uma imagem atende api write/read e worker via configuração, não são três builds obrigatórios.

Registro GHCR privado do exemplo: ghcr.io/diogobernard/invoice-service. Publicar nova tag por commit/digest, sem sobrescrever tags testadas. Login por stdin, token classic apropriado no fluxo manual; somente permissão read:packages no imagePullSecret dos pods. Não tornar público sem escolha do usuário. Para CI preferir GITHUB_TOKEN de escopo do repositório e permissões packages:write.

Secret ghcr-secret tipo kubernetes.io/dockerconfigjson no namespace dos pods. Gerar JSON com base64(user:token) sem enviar prompts para stdout. Não copiar credencial Docker pessoal inteira. Confirmar Secret por metadados, não por conteúdo. imagePullSecrets em spec.template.spec.

Deployments invoice-api-write/read e invoice-worker com labels e nodeSelector definidos no inventário, imagem privada e probes atuais. Configurações do exemplo:

- APP_RUNTIME_ROLE=api nas duas APIs; worker no processamento.
- DB_WRITE_URL=jdbc:postgresql://postgres-primary:5432/saga_db?currentSchema=invoice_service
- DB_READ_URL=jdbc:postgresql://postgres-replica:5432/saga_db?currentSchema=invoice_service
- DB_USER/DB_PASSWORD de Secret; evoluir privilégios separadamente.
- SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092; SPRING_FLYWAY_ENABLED=false após Job de migration.
- APP_DB_WRITE_POOL_SIZE=4 e APP_DB_READ_POOL_SIZE=4 foram pontos iniciais, medir.
- nota-fiscal.outbox.polling-enabled false no projeto; não depender somente de uma env com grafia suposta. Confirmar binding antes de publicar eventos reais.
- Probes startup e readiness em /actuator/health/liveness e /readiness, na porta efetiva de gerenciamento. No deploy testado sem MANAGEMENT_SERVER_PORT estavam em 8080. Projeto Compose usa outras portas explicitamente; não copiar sem conferir.
- APIs requests 512Mi/limite 1Gi; worker requests 384Mi/limite 768Mi foram valores de partida. Medir especialmente no nó compartilhado com Connect. Heap percentual mais APM/nativo precisam caber no limite.

Criar Services ClusterIP somente para consumidores HTTP que precisam deles. Não publicar worker como endpoint de negócio.

Traefik IngressRoute traefik.io/v1alpha1, entryPoint web. Conferir CRD antes de aplicar. Regras validadas no exemplo:

- `Method(\`POST\`) && Path(\`/issuance-requests\`)` → invoice-api-write:8080.
- `Method(\`GET\`) && PathPrefix(\`/issuance-requests/\`)` → invoice-api-read:8080.
- `Method(\`GET\`) && PathPrefix(\`/invoices/\`)` → invoice-api-read:8080.

Não generalizar caminhos para outro projeto. Dois pods com papel api continuam oferecendo ambos os métodos internamente; a regra de borda não cria isolamento de autorização dentro do processo. Usar controles adicionais apenas conforme requisitos.

Validar rollout, endpoints prontos, logs sem segredos e rotas externas. Fazer POST de exemplo atual do README com X-Client-Id e Idempotency-Key UUID. Esperar 202/Location, acompanhar GET até EMITIDA e consultar nota/efeitos esperados. Reenvio com mesma chave deve manter idempotência. Falhas reais e duplicatas de CDC precisam ser tratadas pelos consumidores. Não confundir resposta 404 da aplicação com 404 de rota Traefik.

## Cobertura de observabilidade por camada

Primeiro registrar o que o usuário quer ver e como isso consome memória, tráfego NAT e ingestão. New Relic é opção do caso histórico, não requisito global.

| Camada | Coleta | O que comprovar |
|---|---|---|
| EC2 básica | CloudWatch AWS/EC2 sem detailed monitoring | CPUUtilization, rede, status, CPUCreditBalance |
| Host e Kubernetes | Agente/integração Kubernetes ou exporter escolhido | Memória/disco de host, uso de pod, restarts e estado de nós |
| Aplicações Java | New Relic Java Agent ou alternativa escolhida | Requisições, erros, JVM, consultas e traces realmente suportados |
| PostgreSQL | Integração postgres/exporter + consultas específicas | Conexões, atividade, replication lag e WAL retido por slots |
| Kafka | Integração broker JMX + coleta de consumer groups | Estado, throughput, partições, consumer lag por grupo |
| Connect/Debezium | REST status e métricas JMX da versão usada | Task failed, reinícios, snapshot/streaming, atraso e falhas de publicação |

CloudWatch básico EC2 é automático, geralmente 5 min; não inclui memória de SO. Métricas do CloudWatch Agent são adicionais e podem gerar custo. Detailed monitoring, alarmes/dashboards e integrações não devem ser tratados como gratuitos sem verificar limites/preços. CloudWatch básico não requer instalar agente nos nós.

kubectl top fornece uma fotografia, não histórico ou painel persistente. O APM Java não fornece automaticamente consumer lag, WAL retido ou memória total de todas as EC2. Distinguir o que foi visto do que se pretende coletar.

## New Relic Java — procedimento do caso

Conta Free/ingest license key fornecida por canal seguro; verificar limites atuais, região da conta e conectividade endpoints HTTPS via NAT. A oferta conhecida era 100GB/mês e 1 usuário completo, mas reconferir antes de recomendar. Nada de chave literal no Dockerfile, newrelic.yml versionado ou GitHub.

1. Baixar agente oficial compatível com Java/Spring atuais. Fixar versão e integridade na automação; não usar current de forma silenciosa para builds reproduzíveis. newrelic/ contém jar e yml padrão; arquivo zip/binário local no gitignore se não versionados.
2. Dockerfile runtime copia newrelic/ para /opt/newrelic/. Agente pode ser ativado por JAVA_TOOL_OPTIONS=-javaagent:/opt/newrelic/newrelic.jar. Não combinar agentes APM concorrentes. Conferir flags já existentes e não sobrescrever JAVA_TOOL_OPTIONS necessário ao projeto.
3. Build ARM64, verificar agente com java -jar newrelic.jar -v e publicar tag/digest novo. Não ativar env javaagent numa imagem antiga que ainda não contém o jar.
4. Criar newrelic-secret/license-key com credencial não exposta. Atualizar imagem e env juntos no mesmo manifesto e rollout. NEW_RELIC_LICENSE_KEY via secretKeyRef; NEW_RELIC_APP_NAME distinto para write/read/worker. NEW_RELIC_APPLICATION_LOGGING_FORWARDING_ENABLED=false inicialmente para limitar ingestão e evitar dupla coleta.
5. Aplicar primeiro a uma API, gerar tráfego, esperar dados em APM & Services e verificar memória/erros. Em 25/11/2026 as três apps do invoice (agente 9.5.0) reportaram (`Reporting to` no log). Aplicar aos demais somente com verificação por entidade.
6. Confirmar instrumentação real de JDBC/Kafka/traces. Os listeners Spring Kafka (inclusive assíncronos, retornando CompletableFuture) não viraram transações no agente 9.5.0: o APM só mostrou HTTP e as métricas internas do cliente (`MessageBroker/Kafka/Internal/...`: consumo por tópico, fetch/commit, rebalanceamentos). Os probes do actuator aparecem como `OperationHandler/handle`. Não prometer trace contínuo através de WAL/Debezium sem propagação de contexto explícita na outbox e configuração compatível. Métricas financeiras/negócio podem exigir instrumentação adicional.

## Observabilidade de serviços validada no caso (25/11/2026, nri-bundle 8.0.40)

Arquivos de referência em `assets/examples/invoice-lab/` (`helm/`, `k8s/05-…`, `k8s/32-…`,
`k8s/70-…`, `dashboards/`). Conferir versões e documentação vigentes antes de repetir.

### Kubernetes (nri-bundle)

- Secret próprio da license key (`global.customSecretName`/`customSecretLicenseKey`), `lowDataMode`.
  Desligar o que não foi pedido (logging, prometheus-agent, pixie, operator, metrics-adapter).
- K8s ≥ 1.33: `rbac.kubeletFineGrainedAuth: true`; K3s sem control plane coletável:
  `controlPlane.enabled: false`.
- Os componentes de cluster foram para os nós com mais folga; o server do K3s já estava em ~70% de
  memória. Medir antes de fixar `nodeSelector`.

### Kafka (nri-kafka no agente do nó)

- Duas instâncias com descoberta por label: broker/tópicos (`TOPIC_MODE: all`,
  `COLLECT_TOPIC_OFFSET`) e offsets (`CONSUMER_OFFSET: true`, `CONSUMER_GROUP_REGEX`,
  `INACTIVE_CONSUMER_GROUP_OFFSET`, `CONSUMER_GROUP_OFFSET_BY_TOPIC`). JMX com hostname do Service.
- Antes de montar consultas, rodar o binário uma vez dentro do pod do agente
  (`/var/db/newrelic-infra/newrelic-integrations/bin/nri-kafka` com as mesmas variáveis) e usar os
  atributos reais da saída JSON.
- `clusterName` dos eventos chega como o nome do cluster K8s, não o `CLUSTER_NAME` da integração.
- `offset` é palavra reservada no NRQL: usar crases em `` `topic.offset` `` e `` `consumer.offset` ``.
- `topic.offset` soma os high watermarks: serve para contar mensagens em DLQ (não diminui ao
  reprocessar). Eventos `KafkaOffsetSample` sem `topic` são os totais do grupo.
- Processadas por consumidor: avanço do offset confirmado por partição (aninhado:
  `max - min` ou `derivative` por grupo/tópico/partição, somado por grupo). É aproximado: a primeira
  mensagem de cada partição na janela não entra. Erro definitivo: crescimento da DLQ do consumidor.
  Retentativas só aparecem em logs ou métricas próprias.
- O grupo do Kafka Connect não aparece (protocolo de grupo próprio).
- Métricas JMX inúteis no Kafka 4: `request.handlerIdle` (~2,0) e latência de Offsets/UpdateMetadata
  (MBeans ausentes).

### PostgreSQL (nri-postgresql)

- Usuário próprio (`pg_monitor`, CONNECT, USAGE no schema, limite de conexões) criado por Job
  idempotente; SELECT só nas tabelas usadas por consultas de negócio.
- Senha: Secret → `kubelet.extraEnv` com `secretKeyRef` + `kubelet.extraPassthroughEnv`, e
  `PASSWORD: "{{VAR}}"` na configuração da integração. Nada de senha nos values versionados.
- **Em erro de configuração, o nri-postgresql imprime a configuração inteira, com a senha.** Ao
  rodar à mão, redigir a saída antes de exibi-la; se vazar, trocar a senha na hora.
- `COLLECTION_LIST` por banco (`["db"]`) só encontra tabelas que o usuário pode ler. Listar as
  tabelas explicitamente (`{"db":{"schema":{"tabela":[]}}}`) coleta estatísticas sem ler dados.
- Locks exigem a extensão `tablefunc`; sem ela, `COLLECT_DB_LOCK_METRICS: false`.
- Consultas próprias por `CUSTOM_METRICS_CONFIG` (ConfigMap montado com `kubelet.extraVolumes`):
  atraso da réplica em `pg_stat_replication` (excluir o walsender lógico do Debezium, que aparece
  ali com "atraso" sem sentido), WAL retido e não confirmado em `pg_replication_slots`, contagens de
  negócio. Testar cada consulta com o usuário de monitoração antes de ligar.
- Sem heartbeat no conector, o WAL não confirmado do slot só avança com eventos capturados; o sinal
  de falha é o WAL retido crescer sem parar. Na réplica, o tempo desde a última transação aplicada
  cresce sem escrita no primário.

### Entrada HTTP (Traefik + nri-prometheus)

- Traefik do K3s via `HelmChartConfig`: `metrics.prometheus.buckets` incluindo o limite da meta
  (ex.: `…,2,3,5,10`) e `metrics.prometheus.service.enabled: true` (Service `traefik-metrics`, 9100).
  Aplicar reinicia o Traefik e zera os contadores.
- `nri-prometheus` com `disable_autodiscovery: true`, alvo fixo no Service e
  `ignore_metrics: [{except: [traefik_]}]`; poucos recursos (64–256 Mi).
- Percentis com `bucketPercentile(<métrica>_bucket, 50, 95, 99)`; % acima do limite por
  `filter(sum(bucket), WHERE le='3')` sobre `le='+Inf'`. Separar por `method` quando os serviços
  gerados têm nomes com hash.
- `traefik_open_connections` é amostrado a cada 30 s e perde rajadas curtas.

### Dashboards

- JSON versionado sem `accountIds`; publicar com `assets/scripts/publicar-dashboards.sh` (cria ou
  atualiza pelo nome e testa cada consulta). User API key (`NRAK-`) e ID da conta ficam fora do Git;
  a license key de ingestão não cria dashboards. O operador pode confundir as chaves: validar o
  prefixo e testar com NerdGraph antes de usar.
- Gráficos de linha com rajadas curtas: `rawConfiguration.nullValues.nullValue: "zero"`, senão um
  único ponto cercado de nulos não aparece. Avisar no título que 0 significa sem tráfego.
- Billboards com thresholds coloram todos os valores do widget juntos (contagem e percentual).
- Consultas de métricas de timeslice do APM (`newrelic.timeslice.value`) exigem filtro por `appName`;
  `latest()` retorna nulo, usar `average()`/`max()`.

### Ainda não coberto

Connect/Debezium por JMX (atraso, falhas de task), logs e alertas. Para alertas, partir dos
limites observados: lag por grupo, mensagem nova em DLQ, WAL retido, atraso da réplica,
consumidores ativos zerados, % acima da meta de latência no proxy.

Aceite por integração: dados chegaram à entidade esperada, atualização recente, origem rotulada
corretamente e um teste controlado/consulta confirma a métrica. No destroy do cluster, dados e
dashboards remotos permanecem; não excluir entidades históricas ou revogar credenciais sem pedido.

## CI/CD, somente quando solicitado

Primeiro automatizar o procedimento local idempotente e validar recriação em uma sessão autorizada. Depois gerar workflow_dispatch para GitHub Actions com build ARM64, testes do projeto, publicação por digest, plan, apply autorizado, bootstrap, migration, deploy, smoke e relatório. Usar OIDC para AWS quando permitido pela conta/SCP; não mudar IAM/Organizations sem escopo. GITHUB_TOKEN para push e credencial de pull limitada aos nós.

Estado remoto precisa de armazenamento/locking compatível e orçamento revisado antes de criar. Nunca commitar state/tfvars/plan. Usar concurrency por ambiente para impedir apply/destroy concorrentes. Em falha/cancelamento, relatar recursos restantes; limpeza automática só quando previamente autorizada para ambiente descartável. Deploy blue-green/canário precisa de capacidade extra, rotas adequadas e estratégia para consumidores Kafka: peso HTTP não controla partições Kafka. Não manter múltiplos consumidores incompatíveis ou executar migrations destrutivas durante rollout.

## Fontes oficiais

- https://docs.newrelic.com/docs/apm/agents/java-agent/additional-installation/install-new-relic-java-agent-docker/
- https://docs.newrelic.com/docs/apm/agents/java-agent/getting-started/compatibility-requirements-java-agent/
- https://docs.newrelic.com/install/kubernetes/
- https://docs.newrelic.com/docs/infrastructure/host-integrations/host-integrations-list/postgresql-monitoring-integration/
- https://docs.newrelic.com/docs/infrastructure/host-integrations/host-integrations-list/kafka-monitoring-integration/
- https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/manage-detailed-monitoring.html
- https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-container-registry
