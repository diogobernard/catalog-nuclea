# Exemplo: invoice-lab (invoice-service, 25/11/2026)

Fotografia sanitizada de `infra/` do invoice-service no commit `70e2631`. Serve de referência para
adaptar, não para aplicar em outro projeto: nomes, tópicos, rotas, tabelas e consumer groups são
do invoice-service. Os modelos genéricos dos scripts de orquestração ficam em `assets/scripts/`.

| Caminho | Conteúdo |
|---|---|
| `main.tf`, `variables.tf`, `outputs.tf`, `nodes.auto.tfvars` | VPC pública/privada com NAT, 8 EC2 t4g.small por `for_each` sobre o mapa `nodes`, security groups do operador por porta |
| `k8s/` | PostgreSQL primário e réplica física, Kafka KRaft com JMX, Jobs Flyway/permissões CDC/usuário de monitoração, Connect, apps, IngressRoute, Traefik com métricas, consultas próprias do nri-postgresql |
| `helm/observabilidade-values.yaml` | nri-bundle: infraestrutura, nri-kafka (broker e offsets), nri-postgresql (primário e réplica), nri-prometheus só para o Traefik |
| `connect/` | Conector Debezium com EventRouter da outbox |
| `dashboards/` | Kafka (consumidores: fila, sucesso e erro; broker; lag; tópicos e DLQs), PostgreSQL, entrada HTTP pelo Traefik |
| `scripts/` | Etapas 00–09 do projeto, `subir-lab.sh`, `destruir-lab.sh`, `atualizar-ip.sh`, `nr-consulta.sh` |
| `gatling/` | Simulação de carga remota com conexões keep-alive limitadas, em Java (DSL Java do Gatling 3.16). Requisições, cliente, corpo, vazão e protocolo vêm de `CargaComum`, classe compartilhada com as demais simulações e fora desta fotografia |
| `LAB.md` | Inventário, decisões, resultados medidos e limitações da sessão |

Arquivos de pin (`k3s-version`, `nri-bundle-version`, `apm-java-agent-version`, `app-image`,
`debezium-image`) registram as versões e digests daquele dia. Não reutilizar o digest da imagem da
aplicação em outro projeto.
