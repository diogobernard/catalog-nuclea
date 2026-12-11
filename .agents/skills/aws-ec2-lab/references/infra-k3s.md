# Infraestrutura, acesso e cluster

Aplicar somente componentes escolhidos no inventário do projeto. O nome de cluster, região, número de EC2, versão K3s e endereços são parâmetros.

## Autenticação e Terraform

1. Executar `aws sts get-caller-identity` no mesmo ambiente do Terraform. Perfil nomeado deve ser selecionado via AWS_PROFILE ou provider. Usar credenciais temporárias. `aws login` exige provider que suporte esse mecanismo (na sessão histórica, AWS provider >=6.23). Conferir versões atuais e lock file.
2. Uma falta de CreateOAuth2Token pode exigir SignInLocalDevelopmentAccess na identidade e novo login. Explicit deny em SCP exige análise da política/administrador; não concede acesso anexando AdministratorAccess.
3. Descobrir uma AMI oficial para arquitetura/região escolhidas. Se SSM GetParameter for negado, o caso histórico usou AMI explícita em variável, após consulta EC2 DescribeImages na região permitida. Não embutir ID de AMI de outra região.
4. `ssh_public_key_path` pode ser lido com `file(pathexpand(var.ssh_public_key_path))`. Funções não são executadas em tfvars. `my_ip_cidr` é IPv4 público atual do operador com /32.
5. Gerar parâmetros locais sem segredos persistidos em Git. `init` prepara backend/providers; `validate` valida configuração; `plan -out=...` permite revisão exata. Plano salvo é sensível e aplicar plano salvo não solicita confirmação interativa. Preferir backend/estado apropriado ao modo de execução.
6. Conta no plano Free da AWS: só aceita os tipos elegíveis (em 25/11/2026, família t4g/t9g micro e
   small); um t4g.medium falhou com "The specified instance type is not eligible for Free Tier". Não
   fazer upgrade de plano como correção. Redistribuir os workloads em mais nós small e medir memória.
7. Verificar `terraform state list`, outputs e recursos reais. Console AWS Projects lista contas/projetos, não recursos individuais; abrir console do projeto e escolher região. EC2 mostra máquinas e discos; VPC mostra redes, rotas, security groups e NAT.

### Modelo de parametrização para novos projetos

Antes de copiar o Terraform do exemplo, substituir a lista fixa por variáveis: `nodes` (mapa com role, instance_type, private_ip, public_ip, subnet e root_volume_size), arquitetura/AMI, região/AZ, CIDRs e opções de NAT. Derivar recursos de for_each. Gerar labels a partir dos papéis solicitados, e não de uma contagem fixa. Não aplicar essa refatoração em estado existente sem revisar os endereços e usar moved/import quando necessário.

### Rede do exemplo

Pública → IGW; privada → NAT público → IGW. Todos os nós na mesma AZ para laboratório; isso não fornece tolerância à falha de AZ. Somente server com IP público, além do Elastic IP do NAT. NAT serve saída; entrada HTTP fica no servidor/Traefik.

Variante de 25/11/2026: bancos com IP público para acesso direto do operador, cada porta
(22, 80, 5432) num security group próprio restrito a `my_ip_cidr` (`for_each`), e os demais nós na
sub-rede privada. O PostgreSQL escuta por `hostPort` no nó; `pg_hba` com scram-sha-256 em TCP.

SSH ao server apenas do IP do operador; SSH dos workers por server. K3s padrão: TCP 6443 entre agentes/server, UDP 8472 entre nós para Flannel VXLAN, TCP 10250 entre nós para métricas kubelet. Conferir versão/CNI escolhidos. Não abrir VXLAN publicamente. HTTP 80 somente do operador enquanto o teste for restrito. Se necessário HTTPS, configurar certificado e entrada 443 de forma explícita.

## Acesso

O IP público do operador muda (o provedor trocou o IP depois de rajadas de carga) e derruba de uma
vez SSH, HTTP e banco, com as instâncias saudáveis. Sintoma: tudo do laboratório para de responder
ao mesmo tempo. Correção: `assets/scripts/atualizar-ip.sh`, que só aplica planos restritos às
regras do operador. Nunca imprimir nem versionar o IP.

Usar um `known_hosts` próprio do laboratório (`UserKnownHostsFile` em `LAB_SECRETS_DIR`) com
`StrictHostKeyChecking=accept-new`: recriações reutilizam IPs privados com chaves de host novas e
quebrariam o `known_hosts` do usuário. Renovar o arquivo quando o conjunto de instâncias muda
(`subir-lab.sh` compara um hash de `instance_ids`). Não editar o `known_hosts` global do usuário.

Argumentos passados ao `ssh` perdem as aspas: mandar comandos compostos como uma string única e SQL,
JSON ou YAML por stdin (`psql -tA` lendo stdin, `kubectl apply -f -`). Ferramentas CLI dentro de
contêineres que herdam opções JMX do processo principal (ex.: `KAFKA_JMX_OPTS`) precisam de
`env -u <VAR>`, senão tentam abrir a mesma porta. Não editar um script enquanto ele executa.

Obter IP público atual em output Terraform. SSH usa ec2-user em Amazon Linux; outras imagens podem usar outro usuário. Workers privados: ProxyJump com chave no computador do operador, sem copiar chave privada ao server. Quando a chave não for selecionada automaticamente no salto, definir uma entrada Host para o server em ssh_config com IdentityFile ou usar ProxyCommand explícito.

Acesso a banco dentro de Kubernetes: no server executar `kubectl port-forward service/<banco> 15432:5432` no namespace correto; na máquina do operador usar `ssh -N -L 15432:127.0.0.1:15432 ...`. Para réplica, porta local distinta. Bind de port-forward em loopback. Cada processo precisa permanecer vivo; recriação de pod pode encerrar o encaminhamento. Expor via 0.0.0.0 não é necessário.

## Instalação K3s, quando escolhido

1. Verificar SO/ARM64, DNS, saída internet, swap/configuração do host e requisitos do K3s atual. Resolver SELinux pela política suportada; não desativar silenciosamente como correção genérica.
2. Baixar instalador oficial get.k3s.io e revisar quando necessário. Fixar INSTALL_K3S_VERSION por projeto. Instalar server e registrar versão; não pressupor que todos os downloads stable em horários diferentes geram a mesma versão.
3. Obter token de adesão de forma protegida. O token do server é sensível e não deve aparecer em relatórios. Usar arquivo protegido ou ambiente injetado sem logging. Não escrever token literal no histórico do shell ou Git.
4. Instalar cada agente com K3S_URL apontando para IP privado/DNS do server e a mesma versão. Nome de nó deve ser único. Configuração em /etc/rancher/k3s/config.yaml facilita reuso; proteger arquivos contendo segredos.
5. Aguardar nodes Ready e componentes kube-system saudáveis. Resolver IP → nome de nó pelo status, não pelas tags EC2. Aplicar labels do inventário e verificar placement.
6. Se apenas server recebe tráfego público, aplicar `svccontroller.k3s.cattle.io/enablelb=true` nele para restringir ServiceLB. Isso não fixa necessariamente o pod Traefik ao server; o LB pode encaminhar ao pod em outro nó.
7. Testar DNS por Service e tráfego entre pods em nós diferentes antes de implantar aplicações. `kubectl top` usa Metrics Server e não fornece histórico durável.

## Execução repetível e destruição

Modelo validado em 25/11/2026: `assets/scripts/` (genéricos, configurados por `lab.conf`) mais as
etapas próprias do projeto. `subir-lab.sh` faz preparar → plano/apply com confirmação → renovação do
`known_hosts` → espera do SSH → etapas; `destruir-lab.sh` exige a frase de confirmação. Exemplo
completo em `assets/examples/invoice-lab/`.

- Fixar versões em arquivos de pin versionados e imagens por digest. O digest efetivamente usado
  sai de `kubectl get pods -o json` → `.status.containerStatuses[].imageID`.
- Fora do Git: `terraform.tfvars` (IP, chave, AMI), estado, planos, segredos, `known_hosts` e
  binários baixados na criação (agente APM, Helm). Varrer os arquivos do commit por IP do operador,
  IDs de conta, prefixos de chave (`NRAK-`, `NRAL`, `ghp_`, `github_pat_`) e chaves privadas.
- AMI: resolver uma vez pelo parâmetro SSM público e fixar no `terraform.tfvars`; trocar só quando a
  AWS retirar a imagem.
- K3s: `stable` resolvido com `curl -w '%{url_effective}'` (redirect) e gravado em `k3s-version`;
  conferir que o valor não ficou vazio antes de instalar.

Persistir configuração sanitizada e scripts no projeto. Se pedido, automatizar inicialmente como comandos locais com checkpoints; somente depois portar para CI/CD.

Antes de destroy, salvar manifests/configurações necessárias, estado na localização correta e dados somente quando a política escolhida exigir. Não destruir como parte da criação da skill. Pedido de terminar a sessão é distinto de pedido explícito para executar destroy; respeitar linguagem e escopo.

Gerar plano de destruição, verificar conta/região/IDs e executar quando autorizado. Não apagar state antes de destruir. Confirmar ausência das EC2, NAT Gateway, Elastic IP e volumes associados gerenciados pelo estado; relatar resíduos sem excluir recursos não identificados como pertencentes ao laboratório. Parar EC2 não elimina custo do NAT, discos ou IPs. Destroy não revoga automaticamente tokens GitHub/New Relic.

## Documentação oficial a conferir na execução

- https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-sign-in.html
- https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-free-tier-usage.html
- https://docs.aws.amazon.com/vpc/latest/userguide/nat-gateway-pricing.html
- https://docs.k3s.io/quick-start
- https://docs.k3s.io/installation/requirements
- https://docs.k3s.io/networking/networking-services
