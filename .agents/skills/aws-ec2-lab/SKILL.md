---
name: aws-ec2-lab
description: Planejar, provisionar, configurar, observar e destruir laboratórios temporários na AWS com EC2 e Terraform, adaptando quantidade de máquinas, componentes, Kubernetes e observabilidade a cada projeto. Usar também para automatizar um laboratório já validado por GitHub Actions.
---

# Laboratórios AWS com EC2

Adapte a arquitetura ao projeto antes de gerar recursos. Não suponha sete EC2, invoice-service, Ohio, ARM64, K3s, Kafka, PostgreSQL, Debezium ou New Relic para todos os projetos. O caso invoice é uma referência histórica opcional, não um template obrigatório.

Esta skill orienta o agente a preparar e executar automações; sua instalação não equivale a um provisionador já testado. Em modo guiado, trabalhe em etapas pequenas, explicando o propósito e verificando a saída antes de avançar. Em modo automático autorizado, execute a sequência necessária sem pedir confirmação de escolhas já resolvidas.

## 1. Descobrir e perguntar sobre a arquitetura

Leia as instruções locais e os arquivos do repositório para obter contexto. Pergunte sobre o que ainda não estiver definido ou sobre escolhas que podem variar entre projetos. O usuário pediu que a composição das máquinas seja decidida a cada projeto: não herde silenciosamente a topologia do exemplo.

Agrupe as perguntas para reduzir idas e vindas:

- Qual projeto/checkout e objetivo do laboratório? Criar, recriar, retomar, diagnosticar, observar, destruir ou preparar CI/CD?
- Quais componentes serão usados, quais já existem e quais exigem persistência/replicação? Exemplos possíveis: APIs, workers, PostgreSQL, Kafka, Redis, RabbitMQ, CDC e ferramentas de observabilidade. Não limitar a esses exemplos.
- Quantas EC2 e com quais papéis? Se o usuário não souber, proponha uma distribuição com recursos e custos estimados a partir dos componentes e peça que escolha/ajuste a proposta. A quantidade resulta do mapa de nós, não de um número fixo.
- Haverá Kubernetes? Se sim, qual distribuição, quantos control planes e quais workloads podem compartilhar workers? Sem Kubernetes, escolher um procedimento apropriado ao projeto, sem instalar K3s implicitamente.
- Conta/perfil AWS, região permitida, arquitetura de CPU, tipo/tamanho das instâncias, rede pública/privada, entrada HTTP e saída dos nós privados.
- Limite de gastos, créditos/benefícios aplicáveis, duração das sessões, política de destruição e dados que precisam sobreviver.
- Registro das imagens, credenciais disponíveis em armazenamento autorizado e ferramentas de observabilidade desejadas; escolher métricas/logs/traces e limites de ingestão.

Aproveite respostas e decisões já presentes na sessão. Não perguntar novamente por valores confirmados, mas mostrar o inventário resultante antes do primeiro provisionamento de uma nova arquitetura. Se o usuário já especificou o mapa completo e pediu execução, esse pedido fornece o escopo; não criar uma aprovação adicional só por causa desta skill.

## 2. Registrar o plano por projeto

Produza um inventário sanitizado com conta/região, componentes, versões, imagens, mapa de nós, recursos CPU/RAM/disco, labels, rede, volumes, entrada/saída, dependências, validações, observabilidade e destruição. Derive o total de EC2 desse mapa. Registre componentes compartilhados e capacidade durante rollouts.

Use variáveis/for_each no Terraform para o mapa de máquinas, parâmetros de sizing e volumes. Serviços opcionais devem ser condicionados à arquitetura escolhida. Não criar componentes ausentes só para reproduzir o histórico. IPs fixos, quando úteis ao laboratório, são parâmetros do projeto; nomes DNS e Services devem ser usados pelos clientes.

## 3. Ler apenas as referências relevantes

- [Infraestrutura e K3s](references/infra-k3s.md): autenticação, Terraform, SSH, rede, instalação do cluster, retomada e destruição.
- [Dados e CDC](references/dados-cdc.md): PostgreSQL primário/réplica, Flyway, Kafka e Debezium quando escolhidos. Para outros componentes, consultar documentação oficial e preparar procedimentos próprios.
- [Aplicações e observabilidade](references/apps-observabilidade.md): imagens, deploy, entrada HTTP, APM e integrações de métricas; CI/CD posterior.
- [Carga remota](references/carga-remota.md): carga a partir da máquina do operador, limites da rede doméstica, onde medir latência e como diagnosticar perdas de conexão.
- [Caso histórico invoice](references/contexto.md): somente quando este projeto for o alvo ou o usuário pedir para usar os laboratórios de 24 ou 25/11/2026 como base. Inclui evidências, resultados medidos e problemas já resolvidos.
- `assets/scripts/`: scripts genéricos de orquestração (preparar, subir, destruir, atualizar IP, publicar dashboards, consultar NRQL), configurados por `lab.conf`. Ler o `README.md` da pasta antes de copiar para o projeto e escrever só as etapas específicas.
- `assets/examples/invoice-lab/`: fotografia sanitizada do caso de 25/11/2026 (Terraform, manifests, values, dashboards, scripts, simulação de carga). Não aplicar diretamente em outros projetos. Preferir arquivos atuais do checkout e não sobrescrever alterações do usuário.

## 4. Operar em ordem de dependências

Confirme identidade, região e estado; prepare plano Terraform; crie/reutilize infraestrutura autorizada; configure runtime/cluster; Secrets; serviços de dados; migrations; CDC/mensageria; aplicações; entrada; testes reais; observabilidade. Pule etapas de componentes não escolhidos e respeite dependências específicas da arquitetura.

Antes de implementar uma etapa nova, confira documentação oficial atual de versões, arquitetura e preço quando necessário. Gere manifests/scripts persistidos no projeto para não depender de arquivos só nas EC2. Segredos são reinjetados em cada sessão, não embutidos nos arquivos.

Para tornar o laboratório repetível, partir de `assets/scripts/`: um comando sobe tudo (com confirmação antes do `apply`) e outro destrói (com frase de confirmação). Versões e imagens ficam fixadas em arquivos de pin e digests; `terraform.tfvars`, estado, planos, segredos, `known_hosts` e binários baixados ficam fora do Git. Antes de commitar, varrer os arquivos por IP do operador, IDs de conta e prefixos de chave.

## Limites operacionais

- Criar/editar a skill não autoriza criar ou destruir AWS. Um pedido de diagnóstico não autoriza recriar dados. Respeitar autorização já concedida e preparar resultado revisável antes de pedir qualquer autorização ainda faltante.
- Custo zero deve ser interpretado conforme a restrição concreta do usuário. Não prometer gratuidade por haver uma instância elegível: verificar créditos/ofertas e componentes faturáveis, como NAT/EBS/IPv4/tráfego. Não ativar upgrade pago como correção implícita.
- Uma negação explícita em SCP não é resolvida ampliando IAM. Não mudar a região ou contornar políticas fora das escolhas permitidas. Usar um mecanismo alternativo permitido, como AMI explícita em região autorizada, quando adequado.
- Não imprimir tokens, Secrets, kubeconfig, estado/plano Terraform ou arquivos de credenciais. Não copiar terraform.tfvars do usuário para esta skill. Credenciais não entram em Git ou artefatos publicados.
- Para bancos privados, usar túneis administrativos, sem abrir portas publicamente. Em Kubernetes, IP privado da EC2 não significa que PostgreSQL esteja escutando no host: acessar Service/pod pelo mecanismo apropriado.
- Não usar nomes/tags sozinhos como prova de ambiente: conferir conta, região, IDs e diretório/backend do estado. Não destruir pela busca ampla de tag.
- Destruir os discos locais perde dados. Confirmar a política de preservação na arquitetura e informar consequências concretas antes da destruição autorizada.
- Polling e CDC não devem publicar a mesma outbox simultaneamente. Slot ativo/connector Running não comprovam entrega correta; validar chave, headers, payload e efeito no consumidor.
- Métricas básicas EC2, APM, métricas de host e de serviços são coberturas diferentes. Não afirmar visibilidade de memória/lag/slots só porque o agente Java está ativo.
- Integrações podem imprimir a configuração com senha em mensagens de erro (nri-postgresql). Ao executá-las manualmente, redigir a saída antes de exibi-la ou gravá-la; se uma senha aparecer, trocá-la imediatamente e avisar o usuário.
- O IP público do operador muda. Quando tudo do laboratório parar de responder ao mesmo tempo, conferir o IP antes de investigar as instâncias, e nunca imprimir nem versionar o IP.
- Comparar fontes antes de concluir: CloudWatch básico (média de 5 min) esconde picos que o agente de host mostra; latência do gerador de carga remoto inclui a internet, a do proxy de entrada não, e a do APM cobre só a JVM. Validar dashboards consultando os dados pela API, não só pela publicação.

## Retomada, falhas e validação

Verificar o existente antes de criar. Não transformar AlreadyExists em exclusão de dados. Usar limites de espera proporcionais; se falhar, coletar diagnóstico e interromper apenas as etapas dependentes. Não fazer retries infinitos que consumam recursos.

Jobs de migration concluídos podem ser recriados como Jobs sem remover PVCs. Bancos de uma réplica com volume local devem evitar pods concorrentes usando o mesmo diretório. Atualizações podem exigir Recreate em nós pequenos; explicar impacto antes de alterar a estratégia.

Conectores existentes são atualizados preservando slots e offsets; não remover/recriar slots para esconder falhas. Após destruição completa, nova sessão reexecuta instalação, criação do banco, migrations e configuração dos conectores na ordem correta.

Registre, por sessão, versões/digests, recursos criados, localização do estado, resultados reais, pendências e como destruir. O relatório não substitui a consulta de recursos ativos. Diferencie arquivos preparados, recursos aplicados e fluxos verificados.
