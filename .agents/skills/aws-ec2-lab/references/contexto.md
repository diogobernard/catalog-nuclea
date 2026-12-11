# Caso histórico invoice-service

Usar somente quando o invoice-service for o alvo ou o usuário pedir esse caso como base. Conta,
IPs e chaves nunca entram aqui; conferir a identidade AWS a cada operação.

## Sessão de 25/11/2026 (referência atual)

Arquivos completos em `assets/examples/invoice-lab/` (fotografia do commit `70e2631`) e inventário
com resultados em `assets/examples/invoice-lab/LAB.md`.

- **Conta no plano Free**: só tipos elegíveis. São **8 EC2 t4g.small** (ARM64, 2 vCPU/2 GiB),
  us-east-2, uma AZ, ~US$0,20/h com NAT, 4 IPv4 públicos e 128 GiB gp3.
- **Rede**: pública 10.0.1.0/24 (server com Traefik; `postgres-primary` e `postgres-replica` com IP
  público e 22/5432 só do operador), privada 10.0.2.0/24 via NAT (`api-write`, `api-read`, `worker`,
  `kafka`, `connect`). O mapa de nós está em `nodes.auto.tfvars`, com `for_each` e validações.
- **Cluster**: K3s v1.37.2+k3s1, Traefik fixado no server, ServiceLB só no server, labels `funcao`.
- **Dados**: PostgreSQL 17.6 primário (`wal_level=logical`) e réplica física; Kafka 4.0.1 KRaft;
  Flyway em Job; Debezium 3.4 com EventRouter da outbox (o polling legado fica desligado).
- **Apps**: uma imagem arm64 no GHCR privado (por digest) para `invoice-api-write`, `invoice-api-read`
  e `invoice-worker`, com agente New Relic Java 9.5.0; rotas Traefik separam POST e GET.
- **Observabilidade**: nri-bundle 8.0.40 com nri-kafka (broker e offsets), nri-postgresql (primário e
  réplica, consultas próprias), nri-prometheus só para o Traefik; dashboards de Kafka, PostgreSQL e
  entrada HTTP publicados por script.
- **Reprodução**: `scripts/subir-lab.sh` (etapas 0–10) e `scripts/destruir-lab.sh`; segredos em
  `~/.config/invoice-lab`, fora do Git.

Resultados medidos:

- Fluxo de ponta a ponta: POST 202 → EMITIDA em ~2 s; mensagens com chave, header
  `solicitacao-id` e JSON cru; os 4 consumidores registram a nota.
- Carga remota de 10K POST a partir da rede do operador: ver `carga-remota.md`. Com 300 conexões
  keep-alive, 100% aceitos, 625 req/s, todos os POSTs até 200 ms no Traefik, CPU de pico (15 s) de
  primário 81%, api-write 77% e worker 74%.

Problemas encontrados e correções, para não repetir:

| Sintoma | Causa | Correção |
|---|---|---|
| t4g.medium recusado | Plano Free | Só tipos elegíveis; mais nós small |
| SSH recusado em nós recriados | Chaves de host novas nos mesmos IPs | `known_hosts` do laboratório, renovado por conjunto de instâncias |
| Laboratório inteiro sem resposta | IP do operador mudou | `atualizar-ip.sh` |
| JSON, SQL e headers quebrados no SSH | Argumentos perdem aspas | String única e dados por stdin |
| CLI do Kafka: "Port already in use: 9999" | Herdou `KAFKA_JMX_OPTS` | `env -u KAFKA_JMX_OPTS` |
| Connect não lê a senha | Secret 0400 de root, processo uid 1001 | `fsGroup: 1001`, `defaultMode: 0440` |
| Dashboard Kafka sem dados | `clusterName` era o do K8s; `offset` reservado | Filtro pelo nome do cluster K8s; crases |
| Senha impressa em erro do nri-postgresql | Integração imprime a configuração | Redigir saídas; senha trocada |
| Carga de 1.000 conexões novas/s falha | Limite de conexões da rede doméstica | Modelo fechado com 300 conexões keep-alive |
| CPU de 9% na AWS e 90% no New Relic | CloudWatch básico tira média de 5 min | Usar a amostra de 15 s do agente |
| Gráfico de latência vazio após rajada | Ponto isolado entre nulos | `nullValue: "zero"` |

## Sessão de 24/11/2026 (anterior)

### Arquitetura acordada

Conta usada na sessão: `<ACCOUNT_ID_DO_LABORATORIO>` (confirmar a identidade a cada operação). A interface AWS Projects usa uma conta gerencial diferente da conta do projeto; entrar no Console da AWS do projeto, conferir Account ID e Ohio para localizar EC2/VPC. A tag Project não cria um projeto na interface.

VPC `10.0.0.0/16`; pública `10.0.1.0/24`; privada `10.0.2.0/24`, ambas em uma única AZ disponível de `us-east-2`. NAT Gateway na pública com Elastic IP e rota para IGW; privada com rota default para NAT. Tráfego entre os nós fica na VPC.

| Nome lógico | IP privado planejado | Label funcao |
|---|---|---|
| K3s Server e entrada HTTP | 10.0.1.10 | server (opcional) |
| orchestrator-write | 10.0.2.11 | orchestrator-write |
| orchestrator-worker | 10.0.2.12 | orchestrator-worker |
| orchestrator-read | 10.0.2.13 | orchestrator-read |
| postgres-primary | 10.0.2.14 | postgres-primary |
| postgres-replica | 10.0.2.15 | postgres-replica |
| kafka | 10.0.2.16 | kafka |

São **sete EC2**, todas t4g.small ARM64, 2 vCPU/2 GiB. Disco raiz gp3 de 12 GiB por máquina (84 GiB total); excluir no encerramento. CPU standard evita excedente financeiro de créditos CPU, mas pode limitar desempenho. K3s usa containerd, não exige Docker Engine nos nós.

Kafka Connect/Debezium foi colocado em orchestrator-worker, compartilhando memória com a aplicação. A leitura medida antes da implantação de todas as aplicações já indicava 62% de memória nesse nó. Não somar limites JVM sem considerar processo nativo, agente APM e K3s.

### Aplicação

Kotlin/Spring Boot, Java 21, Gradle Wrapper. Schema **invoice_service**; banco do laboratório **saga_db**; usuário administrativo de laboratório **saga_user**. O projeto local usa notafiscal como nome de banco padrão; sobrepor via DB_WRITE_URL/DB_READ_URL.

Imagem base testada `ghcr.io/diogobernard/invoice-service:lab-1`; instrumentada `:newrelic-1`, pacote privado, linux/arm64. Não assumir tags imutáveis: fixar digest/commit em novas execuções.

APP_RUNTIME_ROLE aceita api/worker/combined. Duas instâncias api expõem os mesmos controllers; Traefik separa POST/GET. Não existe papel read/write comprovado no código. Controladores não habilitam negócio no worker. Probes atuais em 8080; a porta de gerenciamento pode mudar via env, consultar projeto.

### Evidências e limites

Confirmados pelo usuário: sete nós; primário Postgres 16 com wal_level logical; réplica em recovery/streaming async; INSERT no primário lido na réplica; Kafka 3.9.0 e tópico; Connect 3.7.1.Final com plugin PostgreSQL; Flyway 12.4.0 migration V1 registrada; duas publications/slots separados; evento outbox roteado preservando chave/header/JSON; apps implantadas e usuário relatou fluxo funcionando; APM **invoice-api-write** apareceu no New Relic.

Orientados mas não confirmados: APM na API read e worker. Não instalados: integração New Relic Kubernetes, métricas específicas de banco/Kafka/Connect, forwarding de logs. Não afirmar visibilidade de host/lag apenas pelo APM.

A versão do agente Java e a versão exata K3s não foram informadas; descobrir/fixar antes de recriar. Downloads `current` não são reproduzíveis.

### Itens temporários de teste

public.teste_replicacao, conector postgres-saga-connector, publication saga_cdc_publication, slot saga_cdc_slot e tópico saga.public.teste_replicacao. A outbox contém um registro sintético para tópico teste.outbox.cdc, UUID 11111111-1111-4111-8111-111111111111. Snapshot/replay pode reenviá-lo. Não deletar recursos automaticamente em retomada; avaliar com o escopo solicitado.
