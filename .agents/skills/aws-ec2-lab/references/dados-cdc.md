# Dados, migrations, mensageria e CDC

Referência validada no laboratório invoice; gerar manifests parametrizados e persistidos no projeto antes de executar. Não instalar esses componentes em projetos que não os escolheram.

## PostgreSQL primário e réplica

No caso validado: namespace saga-lab, postgres:16 em ARM64, banco saga_db, usuário de laboratório saga_user, Secrets postgres-primary-secret (username/password) e postgres-replication-secret. Evitar usuário administrativo como credencial permanente da aplicação; evoluir permissões em tarefa própria autorizada.

Primário: Deployment de uma réplica, strategy Recreate, PVC local-path separado, mount /var/lib/postgresql/data, PGDATA em subdiretório pgdata. requests CPU 100m/mem 256Mi e limite 768Mi foram pontos iniciais, não dimensionamento universal. Configurar `wal_level=logical`, `max_wal_senders` e `max_replication_slots` considerando réplica física + CDC e reservas. Service ClusterIP postgres-primary:5432. Readiness pg_isready com usuário/banco corretos. Secret referenciado, nunca senha literal no YAML.

Criar role `replicador WITH REPLICATION LOGIN`, definir senha sem histórico, liberar no pg_hba a rede real dos pods com autenticação scram-sha-256, então recarregar configuração. A regra host replication refere-se à replicação física; logical CDC conecta ao banco nominal e também exige permissão de conexão apropriada. Não presumir rede 10.42.0.0/16 se cluster foi customizado.

Réplica: mesma versão major do primário, volume independente e placement no nó escolhido. Init container com postgres:16 faz pg_basebackup -Fp -Xs -P -R para Service primário. Corrigir dono/permissões do volume para usuário postgres antes de copiar. Se PG_VERSION já existe, conferir standby.signal e coerência da cópia antes de reutilizar; não sobrescrever dados existentes. Limpar somente diretório de tentativa inicial incompleta, identificado explicitamente como da réplica. Nunca remover dados do primário.

No caso manual, pg_basebackup foi executado via su postgres, com PGPASSWORD fornecido por Secret no init container. Para automação robusta, garantir também credenciais de streaming no contêiner principal após restart: gerar pgpass com mode 0600 em volume protegido a partir do Secret e referenciá-lo na conexão, ou mecanismo equivalente. Não presumir que uma senha disponível apenas no init container estará disponível no processo principal. Inspecionar primary_conninfo sem imprimir a senha. Testar restart da réplica e reconexão antes de declarar bootstrap reproduzível.

Validações: `pg_is_in_recovery()` true na réplica; pg_stat_replication no primário com streaming/async; criar registro de teste no primário, ler na réplica e verificar que escrita na réplica é recusada. Streaming físico propaga tabelas/migrations; não executar Flyway na réplica. Não há promoção automática/failover configurado.

Definir retenção WAL antes de carga prolongada: wal_keep_size ou slot físico com limite/monitoramento adequado, custos de disco e procedimento de rebootstrap. Slots físicos/lógicos podem reter WAL; limitar retenção pode invalidar slot. Não apresentar nenhuma dessas opções como solução sem trade-off.

## Flyway

Fonte oficial da migration é o checkout: migrations/postgresql/notafiscal/V1__initial_schema.sql. Schema invoice_service, não invoices_services; banco saga_db é diferente de schema. Descobrir versão por Gradle dependencyInsight flyway-core/runtimeClasspath. No caso validado foi 12.4.0.

Criar ConfigMap com a migration exata e Job usando imagem Flyway da mesma versão, previamente conferida para ARM64. Job aponta apenas ao Service primário; FLYWAY_URL=jdbc:postgresql://postgres-primary:5432/saga_db, FLYWAY_SCHEMAS e FLYWAY_DEFAULT_SCHEMA=invoice_service, FLYWAY_LOCATIONS=filesystem:/flyway/sql. Usuário/senha por Secret, migration montada read-only. backoffLimit=0 permite diagnosticar primeira falha sem repetição cega. Aguardar Complete, logs de sucesso e linha version=1/success=true em invoice_service.flyway_schema_history, depois verificar tabelas na réplica.

Não usar baseline/repair para esconder migration aplicada manualmente ou checksum alterado. Futuras alterações são migrations novas. Nos apps do exemplo definir SPRING_FLYWAY_ENABLED=false quando migrations são responsabilidade do Job.

## Kafka e Connect

No caso validado Kafka apache/kafka:3.9.0, um broker/controlador combinado KRaft, PVC local-path 4Gi no nó kafka, Recreate. Compatibilidade ARM64 e usuário 1000 precisam ser conferidos na imagem; fsGroup ou init de permissões para o volume.

Variáveis essenciais: KAFKA_NODE_ID=1; KAFKA_PROCESS_ROLES=broker,controller; KAFKA_LISTENERS=PLAINTEXT://:9092,CONTROLLER://:9093; KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://kafka:9092; CONTROLLER_LISTENER_NAMES=CONTROLLER; LISTENER_SECURITY_PROTOCOL_MAP=CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT; CONTROLLER_QUORUM_VOTERS=1@localhost:9093. Prefixar as propriedades com KAFKA_. Fatores de replicação internos 1 e min ISR transacional 1 para broker único, partições iniciais 1, LOG_DIRS em volume. Heap inicial -Xms256m -Xmx512m, limite de processo 1Gi; medir. Fixar cluster ID antes de formatar novo volume e preservá-lo com o volume. Não reformatar dados existentes.

Service Kafka privado 9092. Criar/listar tópico e testar produzir/consumir, não só probe TCP. PLAINTEXT foi aceito para este laboratório privado; requisitos de TLS/autenticação mudam o procedimento.

Connect: quay.io/debezium/connect:3.7 resolveu para 3.7.1.Final; fixar digest/versão exata futura. Service privado 8083. BOOTSTRAP_SERVERS=kafka:9092, GROUP_ID=saga-connect, tópicos saga-connect-configs/offsets/status. CONNECT_CONFIG_STORAGE_REPLICATION_FACTOR, CONNECT_OFFSET_STORAGE_REPLICATION_FACTOR, CONNECT_STATUS_STORAGE_REPLICATION_FACTOR=1 para broker único. Partições offsets/status 1. HEAP_OPTS=-Xms256m -Xmx512m, limite processo inicial 1Gi; nó compartilhado precisa de capacidade para app + Connect + K3s.

Verificar GET /connector-plugins inclui PostgresConnector. API via port-forward no server; localhost do Mac é outra máquina. Manter encaminhamento aberto. Não expor REST publicamente: configuração controla conectores/credenciais.

## Credenciais e conector outbox

Criar role debezium LOGIN REPLICATION, CONNECT no banco, USAGE no schema e SELECT só nas tabelas capturadas. Admin cria `invoice_outbox_publication FOR TABLE invoice_service.outbox`. Captura real deve começar antes de aceitar escritas de negócio, com decisão explícita de snapshot/replay de eventos existentes.

Conector invoice-outbox-connector usa database hostname postgres-primary, database saga_db, plugin pgoutput, publication.autocreate.mode=disabled, publication.name=invoice_outbox_publication, slot.name=invoice_outbox_slot e table.include.list=invoice_service.outbox. O slot do teste não deve ser reutilizado.

Outbox EventRouter validado com estas opções:

```json
{
  "transforms": "outbox",
  "transforms.outbox.type": "io.debezium.transforms.outbox.EventRouter",
  "transforms.outbox.table.field.event.id": "event_id",
  "transforms.outbox.table.field.event.key": "key",
  "transforms.outbox.table.field.event.payload": "payload",
  "transforms.outbox.route.by.field": "topic",
  "transforms.outbox.route.topic.replacement": "${routedByValue}",
  "transforms.outbox.table.fields.additional.placement": "key:header:solicitacao-id",
  "key.converter": "org.apache.kafka.connect.storage.StringConverter",
  "value.converter": "org.apache.kafka.connect.storage.StringConverter"
}
```

O teste demonstrou JSON cru no value, chave textual, header solicitacao-id e id. Não ativar expansão JSON com StringConverter sem testar o resultado. Tópicos de negócio vêm da coluna topic, não do topic.prefix. Projeto usa notafiscal.solicitacoes.v1 e notafiscal.notas.v1; consumidores devem permanecer idempotentes.

No caso manual senha foi registrada via REST e persistida no tópico interno de configurações. Para automação, preferir ConfigProvider suportado apontando a Secret montado, validando compatibilidade e sem inventar classes/plugins. Se modo simples for escolhido para laboratório, deixar explícito onde a senha fica e proteger API/Kafka. Usar getpass/entrada protegida; prompts Python input() em stdout corrompem JSON enviado por pipe: prompts em stderr, somente dados em stdout. Não registrar resposta REST que contenha configuração sensível.

Só marcar concluído com connector/task Running, slot lógico ativo e evento com tópico/chave/header/corpo corretos, seguido de efeito real no consumidor. Testar em tópico isolado evita emitir nota a partir de registro sintético. NÃO interpretar published_at nulo como falha CDC. Publicador e limpeza legado foram condicionados a nota-fiscal.outbox.polling-enabled=true, false por padrão.

## Validado em 25/11/2026 (invoice-lab, `assets/examples/invoice-lab/k8s/`)

Versões: PostgreSQL 17.6, Kafka 4.0.1 KRaft, Flyway 12.4.0, Debezium Connect 3.4 (clientes Kafka
4.1.1), todas por digest. Banco `notafiscal`. As seções acima descrevem a sessão de 24/11.

- Primário: `wal_level=logical`, `max_wal_senders=10`, `max_replication_slots=10`,
  `wal_keep_size=1GB` (réplica sem slot físico) e `max_slot_wal_keep_size=4GB` (protege o disco; se
  o Connect ficar parado tempo demais, o slot é invalidado e o conector precisa ser recriado com
  decisão explícita de snapshot). Sem `POSTGRES_INITDB_ARGS` de autenticação, o socket local segue
  `trust` e os Jobs/validações podem usar `psql` dentro do pod; TCP exige scram-sha-256.
- Réplica: init container como uid 999 faz `pg_basebackup -R` só se `PG_VERSION` não existir; se
  existir sem `standby.signal`, aborta em vez de reaproveitar.
- Jobs SQL idempotentes com `\gset`/`\if` (criar role, publication) e senhas por variável psql
  (`-v senha="$VAR"` e `:'senha'`), nunca interpoladas no texto.
- Kafka: JMX na 9999 com `java.rmi.server.hostname` igual ao nome do Service; CLIs dentro do pod
  com `env -u KAFKA_JMX_OPTS`. Teste real: criar tópico, produzir e consumir.
- Connect: senha do banco por `FileConfigProvider` (`CONNECT_CONFIG_PROVIDERS=file`) lendo um Secret
  montado. O processo roda como uid 1001: usar `securityContext.fsGroup: 1001` e
  `defaultMode: 0440`, senão "Could not read properties from file". Configuração do conector por
  `PUT /connectors/<nome>/config` (idempotente), conferida até `RUNNING`.
- O walsender lógico do Debezium aparece em `pg_stat_replication` ao lado da réplica física; ao
  medir atraso da réplica, excluir os `pid` de slots lógicos ativos.
- Fluxo validado sob carga: 10.000 solicitações aceitas foram emitidas e consumidas pelos 4
  consumidores sem DLQ, com a última notificação ~66 s após o início da carga.

## Fontes para conferir versões e comportamento

- https://www.postgresql.org/docs/current/warm-standby.html
- https://debezium.io/documentation/reference/stable/connectors/postgresql.html
- https://debezium.io/documentation/reference/stable/transformations/outbox-event-router.html
- https://hub.docker.com/r/apache/kafka/
- https://hub.docker.com/r/flyway/flyway/tags
