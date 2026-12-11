# Laboratório AWS — invoice-lab

Inventário sanitizado do laboratório definido em 25/11/2026. Conta, IP do operador, AMI e
chave SSH ficam em `terraform.tfvars` (fora do Git). Os segredos ficam em `~/.config/invoice-lab/`.

## Rede e máquinas

Região `us-east-2`, uma AZ. VPC `10.0.0.0/16`: a sub-rede pública `10.0.1.0/24` sai pelo IGW e a
privada `10.0.2.0/24` sai pelo NAT Gateway. O mapa de máquinas fica em `nodes.auto.tfvars`.

| Nó (label `funcao`) | Tipo | Sub-rede | IP privado | IP público | Disco | Workloads |
|---|---|---|---|---|---|---|
| server | t4g.small | pública | 10.0.1.10 | sim (22, 80) | 16 GiB | K3s server, Traefik, componentes de cluster do New Relic |
| postgres-primary | t4g.small | pública | 10.0.1.14 | sim (22, 5432) | 20 GiB | PostgreSQL 17.6 primário (`wal_level=logical`) |
| postgres-replica | t4g.small | pública | 10.0.1.15 | sim (22, 5432) | 20 GiB | PostgreSQL 17.6 réplica física assíncrona |
| api-write | t4g.small | privada | 10.0.2.11 | não | 12 GiB | invoice-api-write (POST) |
| worker | t4g.small | privada | 10.0.2.12 | não | 16 GiB | invoice-worker |
| connect | t4g.small | privada | 10.0.2.17 | não | 12 GiB | Kafka Connect/Debezium 3.4 |
| api-read | t4g.small | privada | 10.0.2.13 | não | 12 GiB | invoice-api-read (GETs) |
| kafka | t4g.small | privada | 10.0.2.16 | não | 20 GiB | Kafka 4.0.1 KRaft, JMX 9999 interno |

Todas as portas públicas aceitam somente `my_ip_cidr`. Entre os nós, só ficam abertos 6443, 8472/udp
e 10250. Os nós privados recebem SSH apenas a partir dos nós públicos (ProxyJump pelo server).

A conta está no plano Free, que só aceita t4g/t9g micro e small. Por isso o Connect tem um nó próprio.
Custo estimado com tudo ligado: cerca de US$0,20/h. Ele inclui 8×t4g.small,
NAT Gateway (US$0,045/h mais tráfego), 4 IPv4 públicos e 128 GiB de gp3. Parar as EC2 não zera
NAT, IPs nem discos.

## Dados e mensageria

- Banco `notafiscal`, schema `invoice_service`, usuário `notafiscal` (superusuário do laboratório,
  como no Compose). Os usuários `replicator` (streaming) e `debezium` (REPLICATION, `SELECT` só na
  outbox) completam o acesso.
- O PostgreSQL usa hostPort 5432 nos nós de banco. `pg_hba` exige scram-sha-256 em conexões TCP.
- A retenção de WAL usa `wal_keep_size=1GB` para a réplica (sem slot físico) e
  `max_slot_wal_keep_size=4GB` para o slot lógico. Se o Connect ficar parado por muito tempo, o slot
  é invalidado e o conector precisa ser recriado com uma decisão explícita de snapshot. A réplica
  que perder WAL precisa de novo basebackup.
- As migrations rodam no Job Flyway 12.4.0 (`k8s/30-flyway-job.yaml`), com o arquivo do checkout,
  somente no primário. As apps usam `SPRING_FLYWAY_ENABLED=false`.
- A outbox é publicada por CDC: Debezium com `pgoutput`, publication `invoice_outbox_publication`,
  slot `invoice_outbox_slot` e EventRouter (tópico pela coluna `topic`, chave `key`, header
  `solicitacao-id`). O polling legado fica desligado.

## Observabilidade (New Relic)

- APM Java nas três apps (`invoice-api-write`, `invoice-api-read`, `invoice-worker`), com o
  forwarding de logs desligado.
- O nri-bundle traz infraestrutura de host/K8s, kube-state-metrics e eventos, com `lowDataMode`.
- O nri-kafka traz métricas de broker/tópico via JMX (vazão, bytes, requisições com falha,
  partições sub-replicadas) e lag por consumer group (`KafkaOffsetSample`).
- Dashboard `invoice-lab · Kafka` (`dashboards/kafka.json`). A primeira página, por consumidor, mostra
  fila (lag), processadas (avanço dos offsets confirmados, aproximado: a 1ª mensagem de cada partição
  na janela não entra) e erro definitivo (mensagens que chegaram à DLQ). Retentativas e erros
  transitórios só aparecem nos logs, e o forwarding de logs está desligado. As demais páginas: broker (vazão, latência
  de produce/fetch, requisições com falha, replicação), consumidores (lag por grupo e partição,
  consumidores ativos, métricas do cliente Kafka nas apps) e tópicos (volume e mensagens nas DLQs).
  Publicado em 25/11/2026 com `scripts/08-dashboards.sh`; as 27 consultas retornaram dados.
  Os atributos foram conferidos com a saída do próprio nri-kafka no cluster. O DLQ conta mensagens
  pelo `topic.offset`, que soma os high watermarks e não diminui quando a DLQ é reprocessada.
- Nos eventos do nri-kafka, `clusterName` chega como `invoice-lab` (nome do cluster K8s), e não como o
  `CLUSTER_NAME` da integração. As consultas filtram por `invoice-lab`.
- O agente Java não cria transações para os listeners Spring Kafka: o APM só registra requisições HTTP.
  O dashboard usa as métricas do cliente Kafka (`MessageBroker/Kafka/Internal/...`), que dão consumo
  por tópico, latência de fetch/commit e rebalanceamentos, mas não tempo nem erros por mensagem. Os
  probes do actuator aparecem no APM como `OperationHandler/handle`.
- O grupo `invoice-connect` não aparece no lag: o Connect usa o protocolo de grupo próprio, que o
  nri-kafka não decodifica.
- PostgreSQL: o nri-postgresql roda no agente dos nós de banco (descoberta por `label.app`,
  `label.role` = `postgres-primary`/`postgres-replica`) com o usuário `nr_monitor` (`pg_monitor`,
  `SELECT` só em `issuance_request`, até 5 conexões), criado pelo Job `k8s/32-monitor-grants-job.yaml`.
  A senha vem do Secret `postgres-monitor` (namespace newrelic) por `kubelet.extraEnv` e
  `extraPassthroughEnv`, como `{{NRIA_PG_MONITOR_PASSWORD}}`. As tabelas de `invoice_service` ficam
  listadas em `COLLECTION_LIST`, porque o modo por banco só encontra tabelas legíveis.
- Consultas próprias (`k8s/70-postgres-custom-queries.yaml`): `PostgresqlReplicationSample` (atraso
  da réplica, sem o walsender lógico do Debezium), `PostgresqlSlotSample` (WAL retido e não
  confirmado pelo slot), `PostgresqlIssuanceSample` (solicitações por status), `PostgresqlConnectionSample`
  e, na réplica, `PostgresqlReplicaSample`.
- Dashboard `invoice-lab · PostgreSQL` (`dashboards/postgres.json`): visão geral, replicação e CDC,
  tabelas e solicitações. Publicado em 25/11/2026; das 23 consultas, só a idade da solicitação
  pendente ficou vazia, porque não havia pendentes.
- Sem `tablefunc`, a integração não coleta métricas de locks (`COLLECT_DB_LOCK_METRICS=false`).
  Como o slot não tem heartbeat, o WAL não confirmado só avança com eventos na outbox; escrita em
  outras tabelas sem eventos faz o valor subir sem indicar falha.
- Entrada HTTP: o Traefik publica métricas Prometheus com buckets de latência 0,025 a 10 s (inclui
  3 s) e o Service `traefik-metrics` (porta 9100), ambos em `k8s/05-traefik-config.yaml`. O
  nri-prometheus (no nó postgres-replica, sem descoberta automática) lê só esse alvo e só envia
  métricas `traefik_*`. Dashboard `invoice-lab · Entrada HTTP (Traefik)` (`dashboards/entrada-http.json`):
  percentis por método (POST = api-write, GET = api-read) via `bucketPercentile`, % acima de 3 s, % 5xx,
  requisições/s, conexões abertas e p99 do POST no Traefik comparado ao APM. A latência no Traefik
  inclui rede do cluster, fila do Tomcat e aplicação, sem a internet do cliente. Reiniciar o Traefik
  zera os contadores.
- Ainda não coberto: JMX do Connect.

## Como subir e destruir

```bash
cd infra
scripts/subir-lab.sh            # tudo, na ordem; pede confirmação antes do terraform apply
scripts/subir-lab.sh --a-partir-de 7   # retoma de uma etapa (0 a 10) depois de uma falha
scripts/09-carga.sh 10000 300   # carga remota: requisições e conexões keep-alive
scripts/atualizar-ip.sh         # quando o laboratório parar de responder: IP do operador mudou
scripts/destruir-lab.sh         # mostra conta, região e instâncias; pede 'destruir invoice-lab'
```

Na primeira vez, `scripts/00-preparar.sh` (etapa 0) pede o que falta e valida cada item:

| Item | Onde fica | Observação |
|---|---|---|
| Sessão AWS | perfil local | `aws login` antes |
| `ghcr-token` | `~/.config/invoice-lab/` | read:packages; write:packages para `--build-imagem` |
| `newrelic-license-key` | `~/.config/invoice-lab/` | ingest license (40 caracteres) |
| `newrelic-user-api-key` | `~/.config/invoice-lab/` | User key `NRAK-`, para os dashboards |
| `newrelic-account-id` | `~/.config/invoice-lab/` | número da conta New Relic |
| `terraform.tfvars` | `infra/` (fora do Git) | chave SSH, AMI fixada e `my_ip_cidr`, atualizado a cada subida |

As senhas do banco são geradas uma vez em `~/.config/invoice-lab/` e reutilizadas nas recriações.
Nada disso vai para o Git.

Etapas do `subir-lab.sh`: 0 preparar, 1 Terraform (renova o `known_hosts` do laboratório quando as
instâncias mudam e espera o SSH), 2 `01-k3s.sh`, 3 `02-segredos.sh`, 4 `03-dados.sh`,
5 `04-connect.sh`, 6 imagem (reutiliza o digest de `app-image`; `--build-imagem` gera outra com
`05-imagem.sh`), 7 `06-apps.sh`, 8 `07-observabilidade.sh`, 9 `08-dashboards.sh` (atualiza os
dashboards pelo nome, sem duplicar), 10 `smoke.sh`.

Versões fixadas: `k3s-version` (o Traefik vem com ele), `nri-bundle-version`, Helm 3.19.0 no `07`,
`apm-java-agent-version` (agente Java baixado pelo `05` se faltar), `app-image` e `debezium-image` por
digest, e PostgreSQL, Kafka e Flyway por digest nos manifests. A AMI fica no `terraform.tfvars`
local; se a AWS a retirar, apague a linha `ami_id` e o `00` resolve a atual.

Para consultar o New Relic pelo terminal: `scripts/nr-consulta.sh "<NRQL>"`.

## Acesso

- SSH: `ssh -i <chave> ec2-user@<ip público>` (server e bancos); nós privados com
  `-J ec2-user@<ip do server>`.
- PostgreSQL: `psql "host=<ip público do primário ou da réplica> port=5432 dbname=notafiscal user=notafiscal sslmode=disable"`,
  com a senha de `~/.config/invoice-lab/db-password`.
- API: `http://<ip público do server>` (POST `/issuance-requests`, GET `/issuance-requests/{id}`,
  GET `/invoices/{number}`).

## Destruição

`scripts/destruir-lab.sh`. Apaga os discos e, portanto, todos os dados do banco e do Kafka.
Continuam existindo: dashboards e dados no New Relic, a imagem no GHCR, os segredos locais e o
`terraform.tfvars`. A destruição não revoga os tokens do GitHub nem as chaves do New Relic.

## Registro da sessão de 25/11/2026

Versões fixadas: K3s `v1.37.2+k3s1` (`k3s-version`), imagem da app por digest (`app-image`,
tag `lab-9f5fdb2d7a71`, agente New Relic Java 9.5.0), Debezium Connect 3.4 por digest
(`debezium-image`, Kafka clients 4.1.1), nri-bundle `8.0.40` (`nri-bundle-version`), Helm 3.19.0.

Verificado nesta sessão:

- 8 nós Ready, com labels `funcao`. O DNS do cluster resolve a partir de um nó privado. O Traefik
  roda no server.
- O Flyway aplicou a V1 com sucesso. A réplica está em `streaming/async` e em recovery, com as 7
  tabelas, e recusa escrita. `wal_level=logical`.
- Acesso pelo IP público na porta 5432 a partir do IP do operador: o primário e a réplica conectam,
  e uma senha errada é rejeitada.
- O Kafka produz e consome. O conector `invoice-outbox-connector` e sua task estão RUNNING, e o slot
  `invoice_outbox_slot` está ativo.
- Smoke `scripts/smoke.sh`: POST 202 → EMITIDA em cerca de 2 s. As mensagens nos tópicos
  `notafiscal.solicitacoes.v1` e `notafiscal.notas.v1` têm chave = id da solicitação, headers
  `solicitacao-id` e `id`, e corpo JSON cru. Os 4 consumidores registraram a nota. O GET
  `/invoices/1` pela api-read retornou 200.
- New Relic: os 3 APMs conectados (`Reporting to`). O agente de infraestrutura conectado nos 8 nós.
  As duas instâncias do nri-kafka passaram no health check e não registram erros.

Observações:

- Os componentes de cluster do New Relic (kube-state-metrics, eventos, webhook) ficaram nos nós de
  banco, que têm mais folga de memória. O server já opera em torno de 68%.
- O Flyway avisa que "1 migration não segue a convenção de nome". O aviso vem dos links internos
  (`..data`) do ConfigMap montado e não indica arquivo extra.
- As ferramentas CLI dentro do pod do Kafka precisam rodar com `env -u KAFKA_JMX_OPTS`, senão
  tentam abrir a porta JMX 9999 do broker.
- O SSH do laboratório usa `~/.config/invoice-lab/known_hosts`, porque os IPs privados se repetem
  entre recriações.

Carga remota (Gatling `PostIngressLoadSimulation`, 1.000 req/s a partir da rede do operador):

- 10K com uma conexão por POST: 793 aceitos (7,9%). Os pacotes das demais conexões não chegaram
  à AWS: o iptables do server contou 944 SYNs para 3.000 conexões e a ENA não registrou descarte.
  O teto de ~800 conexões vem do roteador ou do provedor, e as rajadas trocaram o IP público do
  operador (o `my_ip_cidr` precisou ser atualizado).
- 10K com `-Dload.compartilharConexoes=true` (keep-alive): 6.241 aceitos (62%), mediana de 261 ms nos
  aceitos e 3.759 timeouts de conexão, porque o pool do Gatling não tem limite e cresce na rajada.
  A api-write chegou a 96% de CPU e o worker a 97%. Tudo o que foi aceito foi emitido e registrado
  pelos 4 consumidores, sem DLQ, com lag zerado em cerca de 1 min.

- 10K com no máximo 300 conexões keep-alive (`PostIngressPooledLoadSimulation`, modelo fechado com
  vazão limitada a 1.000 req/s, `-Dload.maxConexoes=300`): 10.000 aceitos (100%), mediana de
  214 ms, p95 de 1,0 s, p99 de 2,9 s e máximo de 8,6 s (meta de 3 s não atendida). A vazão média
  foi de 500 req/s, porque no modelo fechado ela cai quando a resposta demora. Dentro da api-write o
  POST levou no máximo 188 ms. A api-write chegou a 90% de CPU, o primário a 81% e o worker a 83%.
  O worker emitiu as 10K e os 4 consumidores registraram tudo cerca de 45 s depois do fim da carga
  (cerca de 64 s no total).

- A cauda da latência medida pelo Gatling está na internet entre o operador e a AWS. Pelo histograma
  do Traefik (entrypoint `web`, porta 9100 do pod), nenhum dos 19.468 POSTs aceitos em todas as
  rodadas passou de 1,2 s entre a entrada no server e a resposta; 98% ficaram abaixo de 300 ms. O
  APM da api-write registrou máximo de 519 ms. Na série por segundo do Gatling, a cauda some quando
  a carga diminui (p99 de ~230 ms, a ida e volta até us-east-2).

- Repetição dos 10K com 300 conexões, já com as métricas do Traefik no New Relic: 10.000 aceitos,
  625 req/s, Gatling com p95 de 757 ms, p99 de 1,4 s e máximo de 8,7 s. No Traefik, os 10.000 POSTs
  ficaram em até 200 ms (p50 40 ms, p95 139 ms, p99 188 ms). No APM, média de 37 ms e máximo de 190 ms.
  Picos de CPU de 15 s: primário 81%, api-write 77%, worker 74%. Última notificação registrada cerca de
  66 s depois do início da carga.

Pendente: alertas no New Relic e JMX do Connect.
