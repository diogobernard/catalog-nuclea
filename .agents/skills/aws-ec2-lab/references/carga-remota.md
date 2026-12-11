# Carga remota contra o laboratório

Aplicar quando o usuário quer gerar carga da própria máquina contra a entrada pública do
laboratório. Resultados do invoice-lab (25/11/2026, operador no Brasil, laboratório em us-east-2,
8 × t4g.small) servem de referência; medir de novo em cada projeto.

## Rede doméstica não abre milhares de conexões por segundo

Um cenário com uma conexão TCP nova por requisição a 1.000 req/s falhou: só ~800 conexões
completaram, com qualquer volume (3K ou 10K), e as demais deram `connect timeout`. Os pacotes não
chegaram à AWS. Para provar a origem, comparar no mesmo intervalo:

- conexões tentadas pelo gerador de carga;
- SYNs recebidos pelo kernel do server: regra só de contagem
  `iptables -t raw -I PREROUTING -i <iface> -p tcp --dport 80 --tcp-flags SYN,ACK SYN -m comment --comment diag`
  (no K3s, binário em `/var/lib/rancher/k3s/data/current/bin/aux/iptables`), removida ao final;
- descartes da ENA: `ethtool -S <iface>` (`bw_in_allowance_exceeded`, `pps_allowance_exceeded`,
  `conntrack_allowance_exceeded`). Os contadores são acumulados desde o boot: medir a diferença;
- conexões aceitas pelo proxy de entrada: `nstat` no netns do pod via `nsenter -t <pid> -n`.

`tcpdump` sob rajada perdeu pacotes e subcontou; preferir contadores do kernel. Rajadas também
fizeram o provedor trocar o IP público do operador, o que derruba todo acesso pelo security group:
rodar `atualizar-ip.sh` antes e depois de cargas grandes.

## Modelo de carga que funciona remotamente

Modelo fechado com conexões keep-alive limitadas: N usuários virtuais, cada um com a sua conexão,
enviando requisições em sequência, com a vazão total limitada (throttle) e o total exato dividido
entre eles. No Gatling, `maxConnectionsPerHost` não limita o pool compartilhado
(`shareConnections`): no código 3.16 ele só vale para recursos baixados em paralelo por um usuário.
Exemplo em `assets/examples/invoice-lab/gatling/PostIngressPooledLoadSimulation.java`, com a DSL Java
do Gatling.

| Rodada (10K POST, alvo 1.000 req/s) | Aceitos | Mediana / p99 no cliente | Vazão |
|---|---|---|---|
| Uma conexão nova por requisição | 7,9% | 6,3 s / 27,7 s | 286 req/s |
| Pool compartilhado sem limite | 62% | 261 ms / 7,2 s | 357 req/s |
| 300 conexões keep-alive | 100% | 206 ms / 1,4 s | 625 req/s |

No modelo fechado a vazão cai quando a resposta demora: o teto aproximado é
`conexões / tempo de ida e volta`. Com RTT de ~210 ms, 300 conexões ficam perto de 1.000 req/s em
condições ideais. Manter as conexões abaixo do teto da rede doméstica.

## Onde medir a latência

| Medição | Inclui | Uso |
|---|---|---|
| Cliente (Gatling) | Internet do operador, abertura de conexão, proxy, fila, aplicação | Experiência do operador, não do sistema |
| Proxy de entrada (Traefik) | Rede do cluster, fila do servidor HTTP, aplicação | Meta de latência do laboratório |
| APM | Só o processamento na JVM | Desempenho do código |

Na rodada de 300 conexões: cliente com máximo de 8,7 s, Traefik com todos os 10.000 POSTs até 200 ms
(p99 de 188 ms) e APM com máximo de 190 ms. Em teste remoto, verificar metas de latência pelo
histograma do proxy, com buckets que incluam o limite (ex.: 3 s). A série por segundo do Gatling
mostra se a cauda acompanha a carga (rede ou fila) ou só a abertura das conexões.

## CPU: picos curtos

O CloudWatch básico tem um ponto a cada 5 min (média): um pico de 90% por 20 s apareceu como 9%.
O agente de infraestrutura (amostra de 15 s) mostra o pico. Detailed monitoring do EC2 é cobrado.

## Antes de declarar o resultado

- Contar aceitos pelo proxy ou pelo banco, não só pelo gerador.
- Aguardar o processamento assíncrono drenar (pendentes zerados, lag zerado, consumidores com o
  mesmo total) e registrar o tempo até a última notificação.
- Registrar no inventário: horário UTC, parâmetros, resultado do cliente, do proxy e do APM, picos
  de CPU e diagnóstico das falhas.
