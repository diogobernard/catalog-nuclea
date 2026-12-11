# Scripts genéricos do laboratório

Modelos de orquestração que independem do projeto. Copiar para `<infra>/scripts/` do projeto,
criar `<infra>/lab.conf` a partir de `lab.conf.example` e escrever as etapas próprias do projeto
(cluster, segredos, dados, aplicações, observabilidade, smoke) como scripts separados listados em
`ETAPAS`. Validados contra o invoice-lab em 25/11/2026 (bash 3.2 do macOS e bash 5).

| Script | Função |
|---|---|
| `lib.sh` | Carrega `lab.conf`; `tf_output`, SSH direto ou via server (`on_node`, `on_server`, `kc`), `secret_file`, IP do operador, `pedir_segredo` sem eco, `nerdgraph_lab`, `redigir` |
| `preparar.sh` | Ferramentas, sessão AWS, segredos de `SEGREDOS` com validadores (GHCR, license e User key do New Relic, conta), `terraform.tfvars` com AMI fixada e IP atual |
| `subir-lab.sh` | `preparar.sh` → plano/apply com confirmação → renovação do `known_hosts` → espera do SSH → `ETAPAS`; `--a-partir-de N` retoma |
| `destruir-lab.sh` | Mostra conta, região e instâncias; plano de destroy; só aplica com `destruir <LAB_NAME>` |
| `atualizar-ip.sh` | Grava o IP atual e aplica só se o plano mexer apenas em `OPERATOR_SG_PREFIX` |
| `publicar-dashboards.sh` | Cria ou atualiza `<infra>/dashboards/*.json` pelo nome (sem duplicar), injeta o ID da conta e testa cada consulta |
| `nr-consulta.sh` | NRQL pelo terminal sem expor chave nem conta |

## Contrato com o Terraform do projeto

- `terraform.tfvars` (fora do Git) com `aws_region`, `my_ip_cidr = "<ip>/32"`, `ssh_public_key_path`
  e `ami_id`; `terraform.tfvars.example` versionado com placeholders `<...>`.
- Outputs: `server_name`, `server_public_ip`, `public_ips`, `private_ips` e `instance_ids`, os três
  últimos como mapas por nome de nó. Nós sem IP público são alcançados pelo server (ProxyCommand).
- Regras de acesso do operador como recursos próprios (por exemplo `aws_security_group.operator`
  com `for_each` por porta), para `atualizar-ip.sh` reconhecer um plano que só troca o IP.

## O que nunca vai para o Git

`terraform.tfvars`, estado, planos (`*.tfplan`), `LAB_SECRETS_DIR` (segredos, `known_hosts`,
`instancias.sha`), binários baixados na criação (agentes APM, Helm) e relatórios de carga. Versões
e digests ficam em arquivos de pin versionados (`k3s-version`, `<chart>-version`, `<imagem>`).

## Cuidados

- Segredos só por stdin ou arquivo com modo 600; nada na linha de comando (fica visível no `ps`).
- Saída de integrações que podem imprimir configuração (por exemplo nri-postgresql em erro) passa
  por `redigir <arquivo-do-segredo>` antes de ser exibida ou gravada.
- Pelo SSH os argumentos perdem as aspas: mandar comandos compostos como uma string única e SQL,
  JSON ou YAML por stdin.
- Os scripts não fazem `destroy` nem `apply` sem confirmação, exceto `atualizar-ip.sh`, que só aplica
  planos restritos às regras do operador.
