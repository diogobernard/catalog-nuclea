# Documento de Requisitos do Produto (PRD)

> Catálogo de aplicações — versão 1. O modelo de dados, as regras de domínio e as convenções técnicas estão em [`AGENTS.md`](../../AGENTS.md); a solução técnica está na [TechSpec](techspec.md). Itens marcados com *(premissa)* foram assumidos e precisam de confirmação. Atualizado em 14/12/2026 com as decisões da TechSpec: identificação e desativação de produtos (RF1, RF31), edição de componentes em uso (RF32), retirada de componente com integrações do sistema (RF33) e restrições de build.

## Visão geral

A empresa não tem um lugar único que diga quais produtos possui, de quais aplicações, bancos de dados e filas cada produto é feito, como essas peças se integram e quais tecnologias e versões cada uma usa. Essa informação fica espalhada em pessoas, repositórios e diagramas desatualizados, o que torna lentas a análise de impacto, a atualização de tecnologias e a explicação da arquitetura de um produto.

O Catálogo de aplicações é uma aplicação web em que qualquer pessoa da área de tecnologia cadastra produtos, componentes, a composição de cada produto e as integrações entre os componentes, usando um vocabulário controlado de tecnologias. A partir desse cadastro, a aplicação desenha a arquitetura de um produto no modelo C4 e responde perguntas como "quais produtos usam atlante 1?" ou "quais componentes usam jboss?".

## Objetivos

- **Fonte única:** todos os produtos em operação cadastrados, com seus componentes e integrações, até o fim do primeiro trimestre de uso *(premissa)*.
- **Vocabulário limpo:** nenhum termo duplicado no dicionário. Variações de escrita (`postgresDB`, `POSTGRES`) são gravadas como o termo existente em 100% dos casos cobertos pelas regras de normalização.
- **Desenho sob demanda:** o desenho C4 de qualquer produto cadastrado é gerado em até 3 segundos *(premissa)*, sem desenho manual.
- **Resposta rápida a perguntas de impacto:** qualquer combinação de filtros da busca retorna o resultado em até 2 segundos *(premissa)*.
- **Integridade:** nenhuma referência quebrada (componente inexistente em um sistema, integração fora do produto, versão fora das disponíveis) é aceita pela aplicação.

## Histórias de usuário

Perfil principal: pessoas de tecnologia que conhecem os produtos (arquitetos, líderes técnicos e desenvolvedores) e mantêm o cadastro *(premissa)*. Perfil secundário: quem consulta o catálogo para análise de impacto, planejamento de atualizações ou documentação (gestores, segurança, operações) *(premissa)*.

- US1: Como mantenedor do catálogo, quero cadastrar um produto com sigla, nome, segmentação e subsegmentação, e desativá-lo quando ele sair de operação, para organizar o portfólio sem perder o histórico.
- US2: Como mantenedor, quero cadastrar componentes (aplicações, bancos, filas, tópicos e elementos externos) com linguagem, stack e versões para saber do que cada um é feito.
- US3: Como mantenedor, quero montar o sistema de um produto escolhendo seus componentes e a versão de cada um naquele produto para registrar exatamente o que o produto usa.
- US4: Como mantenedor, quero escolher, para cada produto, a versão de uma tecnologia que varia por produto (como o atlante) para registrar versões diferentes do mesmo componente em produtos diferentes.
- US5: Como mantenedor, quero cadastrar as integrações entre componentes de um produto, com modo, protocolo e descrição, para documentar como as peças conversam.
- US6: Como mantenedor, quero que o campo de tecnologia sugira termos já cadastrados enquanto digito e normalize variações automaticamente para não criar duplicatas.
- US7: Como mantenedor, quero salvar um termo novo quando ele não existir no dicionário para não ficar bloqueado no cadastro.
- US8: Como consultor do catálogo, quero selecionar um produto e ver o desenho C4 da sua arquitetura para entendê-la sem depender de quem a conhece.
- US9: Como consultor, quero exportar e compartilhar o desenho para usá-lo em documentação e em outras ferramentas.
- US10: Como consultor, quero filtrar o catálogo por produto, componente, tecnologia e versão para responder perguntas de impacto.

Casos de borda:

- Um componente compartilhado por vários produtos, em versões diferentes em cada um.
- A exclusão de um componente que participa de sistemas ou integrações.
- A edição de um componente já usado em produtos, acrescentando uma tecnologia com versões disponíveis ou removendo uma versão que algum produto escolheu.
- A desativação de um produto que já tem sistema e integrações.
- Uma versão escolhida que não está entre as disponíveis.
- Um termo digitado que é variação de um termo existente, ou que contém números que fazem parte do nome (`db2`, `log4j`).

## Principais funcionalidades

### 1. Cadastro de produtos

Mantém a lista de produtos da empresa, que organiza todo o resto do catálogo.

- RF1: Criar, listar, consultar e editar produtos com sigla, nome de exibição, segmentação e subsegmentação. A sigla (ex.: `pcr`) identifica o produto e não pode ser alterada; o nome de exibição pode.
- RF2: Segmentação e subsegmentação usam valores do dicionário, cada uma com a sua categoria.
- RF31: Produtos não são excluídos: são desativados e podem ser reativados. Um produto desativado fica fora das listas e da busca, a menos que a pessoa peça para incluir os desativados. O seu desenho continua acessível pelo link, com um aviso, e o seu sistema e as suas integrações ficam somente leitura.

### 2. Cadastro de componentes

Registra cada peça que compõe os produtos e as tecnologias que ela usa.

- RF3: Criar, listar, consultar, editar e excluir componentes dos tipos aplicação, banco de dados, mensageria e externo, cada um com seus subtipos (veja `AGENTS.md`).
- RF4: Uma aplicação registra linguagem e versão, e uma stack de tecnologias. Cada tecnologia tem versão fixa ou uma lista de versões disponíveis para escolha por produto.
- RF5: Bancos e mensageria registram tecnologia, subtipo e versão.
- RF6: O nome do componente é o seu identificador. Renomear significa criar um componente novo e refazer as associações.
- RF7: A exclusão de um componente usado em sistemas ou integrações é impedida, e a tela informa onde ele é usado *(premissa)*.

### 3. Composição do produto (sistemas)

Define quais componentes formam cada produto e em quais versões.

- RF8: Cada produto tem um único sistema, com a lista dos seus componentes.
- RF9: Um componente pode estar em vários produtos.
- RF10: Para cada componente do produto, registrar a versão da aplicação naquele produto.
- RF11: Para cada tecnologia com versões disponíveis, escolher a versão usada naquele produto. A escolha é obrigatória e precisa estar entre as disponíveis.
- RF32: Um componente já usado em produtos pode ser editado.
  - Mudar uma versão fixa reflete em todos os produtos.
  - Acrescentar uma tecnologia com versões disponíveis deixa a escolha pendente no sistema de cada produto que usa o componente, e o próximo salvamento desse sistema exige a escolha.
  - Remover uma versão disponível que algum produto escolheu é impedido, e a tela lista esses produtos.
- RF33: Um componente que participa de integrações de um produto não pode ser retirado do sistema desse produto enquanto essas integrações existirem; a tela lista as integrações a remover antes *(premissa)*.

### 4. Cadastro de integrações

Documenta as ligações entre os componentes de um produto.

- RF12: Criar, listar, editar e excluir integrações com origem, destino, modo (síncrono ou assíncrono), protocolo, permissão (leitura ou escrita, para bancos) e descrição.
- RF13: Origem e destino precisam fazer parte do sistema do produto. Integrações entre produtos não são permitidas.
- RF14: A direção segue o fluxo dos dados: quem produz aponta para a fila, e a fila aponta para quem consome.
- RF15: Não é permitido repetir a mesma integração (produto, origem e destino).

### 5. Dicionário com autocompletar

Garante um vocabulário único de tecnologias, linguagens, frameworks, segmentações, subsegmentações e protocolos.

- RF16: Todo campo de valor controlado sugere, enquanto a pessoa digita, os termos já cadastrados na sua categoria.
- RF17: Variações de um termo existente são normalizadas automaticamente para o termo, sem criar termo novo. A comparação ignora maiúsculas, espaços, hífens, pontos e uma lista de sufixos comuns, e considera os sinônimos.
- RF18: Cada variação reconhecida passa a ser sinônimo do termo.
- RF19: Quando não há correspondência, a lista oferece salvar a palavra como termo novo. Qualquer usuário pode criar termos.
- RF20: A versão é informada em campo próprio, nunca no nome do termo.

### 6. Desenho C4 do produto

Gera a arquitetura de um produto a partir do cadastro, sem desenho manual.

- RF21: A pessoa seleciona um produto e a aplicação desenha o diagrama de containers C4 desse produto, com seus componentes e integrações.
- RF22: Cada tipo de componente usa a forma C4 correspondente (container, banco, fila, pessoa, sistema externo), e cada integração mostra descrição, modo e protocolo.
- RF23: O desenho é interativo: zoom, reposicionamento de elementos e acesso ao cadastro de um componente a partir do desenho.
- RF24: O desenho mostra um produto por vez.

### 7. Exportação e compartilhamento do desenho

Leva o desenho para documentação e outras ferramentas.

- RF25: Exportar o desenho como imagem (PNG e SVG).
- RF26: Exportar o desenho como texto: Mermaid (C4 e flowchart), XML do draw.io, JSON do grafo, Structurizr DSL e C4-PlantUML.
- RF27: Cada produto tem um link direto para o seu desenho.

### 8. Busca com filtros

Responde perguntas de impacto sobre o catálogo.

- RF28: Filtrar por produto, componente, tecnologia e versão, combinando filtros. Exemplos: componentes de um produto; produtos que usam atlante, ou atlante na versão Y no componente X; produtos que usam jboss; componentes em java na versão X.
- RF29: A busca considera tanto as versões fixas dos componentes quanto as versões escolhidas em cada produto.
- RF30: O resultado indica de onde veio cada versão: fixa no componente ou escolhida no produto.

## Critérios de aceitação

- CA-01 (US1, RF1): Dado um produto novo com sigla, nome de exibição, segmentação e subsegmentação, quando a pessoa salva, então ele aparece na lista de produtos.
- CA-02 (US2, RF4): Dada uma aplicação com uma tecnologia de versão fixa e outra com versões disponíveis, quando a pessoa salva, então o cadastro mostra as duas formas corretamente.
- CA-03 (RF6): Dado um componente com nome já existente, quando a pessoa tenta salvá-lo, então a aplicação recusa e informa que o nome está em uso.
- CA-04 (RF7): Dado um componente usado em um sistema, quando a pessoa tenta excluí-lo, então a exclusão é impedida e a tela lista os produtos e integrações que o usam.
- CA-05 (US3, RF8): Dado um produto que já tem sistema, quando a pessoa tenta criar um segundo sistema para ele, então a aplicação recusa.
- CA-06 (US4, RF11): Dado um componente com atlante nas versões 1, 2 e 3, quando a pessoa escolhe a versão 4 em um produto, então a aplicação recusa e mostra as versões disponíveis.
- CA-07 (US4, RF11): Dado um componente com atlante em versões disponíveis, quando a pessoa o adiciona a um produto sem escolher a versão do atlante, então a aplicação não salva e indica o campo pendente.
- CA-08 (US4, RF9): Dado o mesmo componente em dois produtos, quando cada produto escolhe uma versão diferente do atlante, então cada produto exibe a sua versão.
- CA-09 (US5, RF13): Dada uma integração cujo destino não faz parte do sistema do produto, quando a pessoa salva, então a aplicação recusa.
- CA-10 (RF15): Dada uma integração já cadastrada, quando a pessoa tenta cadastrá-la de novo com o mesmo produto, origem e destino, então a aplicação recusa.
- CA-11 (US6, RF16): Dado um dicionário com `postgres`, quando a pessoa digita "post" no campo de tecnologia, então `postgres` aparece entre as sugestões.
- CA-12 (US6, RF17, RF18): Dado um dicionário com `postgres`, quando a pessoa informa "postgresDB", "postgres DB" ou "POSTGRES" e salva, então o componente fica com `postgres`, nenhum termo novo é criado e a variação passa a ser sinônimo.
- CA-13 (RF17): Dado um dicionário com `db2`, quando a pessoa informa "DB2", então o valor gravado é `db2`, sem perder o número.
- CA-14 (US7, RF19): Dado um termo sem correspondência, quando a pessoa escolhe salvá-lo, então ele passa a aparecer nas sugestões da sua categoria.
- CA-15 (US8, RF21, RF22): Dado um produto com aplicações, banco, fila e um elemento externo integrados, quando a pessoa o seleciona na tela de desenho, então cada elemento aparece com a forma C4 do seu tipo e cada integração mostra descrição, modo e protocolo.
- CA-16 (RF23): Dado um desenho na tela, quando a pessoa clica em um componente, então o cadastro desse componente é aberto.
- CA-17 (US9, RF25, RF26): Dado um desenho na tela, quando a pessoa exporta em cada formato de imagem e de texto, então recebe um arquivo válido que abre na ferramenta correspondente.
- CA-18 (RF27): Dado o link de um produto, quando outra pessoa o abre, então vê o desenho desse produto.
- CA-19 (US10, RF28, RF29): Dados produtos que usam atlante 1 e atlante 2, quando a pessoa filtra por atlante na versão 1, então só os produtos com atlante 1 aparecem.
- CA-20 (RF29, RF30): Dados componentes com jboss em versão fixa, quando a pessoa filtra por jboss, então aparecem os produtos que usam esses componentes, e o resultado indica que a versão é fixa no componente.
- CA-21 (US1, RF31): Dado um produto desativado, quando a pessoa abre a lista de produtos ou faz uma busca, então ele não aparece, a menos que ela inclua os desativados; o link do desenho continua abrindo, com um aviso; e uma alteração no sistema ou nas integrações do produto é recusada.
- CA-22 (US4, RF32): Dado um componente usado no produto `pcr`, quando a pessoa acrescenta a ele uma tecnologia com versões disponíveis e salva, então a edição é aceita, e o sistema de `pcr` indica a escolha pendente e só volta a ser salvo com a versão escolhida.
- CA-23 (RF32): Dado um componente cuja versão 1 do atlante foi escolhida no produto `pcr`, quando a pessoa tenta removê-la das versões disponíveis, então a aplicação recusa e lista `pcr`.

## Experiência do usuário

- **Perfis:** mantenedores, que cadastram e corrigem dados e precisam de agilidade e de proteção contra erros; e consultores, que buscam respostas e desenhos e precisam de clareza.
- **Fluxo principal de cadastro:** produto → componentes → composição do produto (sistema) → integrações. A partir de qualquer cadastro, deve ser possível chegar aos relacionados (do produto ao seu sistema, do componente aos produtos que o usam).
- **Fluxo de consulta:** busca com filtros ou seleção de um produto → desenho C4 → exportação ou link.
- **Campos do dicionário:** autocompletar com resposta a cada tecla, sugestões filtradas pela categoria do campo, opção clara de "salvar como termo novo" quando não houver correspondência, e o termo final visível após a normalização.
- **Versões:** a escolha da versão de uma tecnologia por produto mostra só as versões disponíveis. A busca destaca visualmente a origem de cada versão (fixa ou escolhida no produto).
- **Erros:** mensagens dizem o que impediu a ação e como resolver (ex.: "versão 4 não está entre as disponíveis: 1, 2, 3").
- **Acessibilidade:** conformidade com WCAG 2.1 nível AA *(premissa)*; todos os fluxos, inclusive o autocompletar, operáveis por teclado; o desenho C4 acompanhado de uma alternativa textual (a lista de componentes e integrações do produto) *(premissa)*.

## Restrições técnicas de alto nível

- **Tecnologia não negociável:** frontend em React, backend em Java 25 (JDK 25) com Spring Boot e build Maven, e persistência em MongoDB. Modelo de dados e convenções em [`AGENTS.md`](../../AGENTS.md).
- **Acesso:** sem login e sem perfis de usuário nesta versão. A aplicação roda em rede interna da empresa *(premissa)*.
- **Volume:** baixo. Algumas centenas de componentes e dezenas a poucas centenas de termos no dicionário *(premissa)*, com poucos usuários simultâneos.
- **Desempenho:** desenho C4 em até 3 segundos e busca em até 2 segundos *(premissas)*.
- **Integridade:** como o MongoDB não impõe chaves estrangeiras, as regras de integridade (RF7, RF11, RF13, RF15, RF32, RF33) são garantidas pela aplicação.
- **Dados:** o catálogo descreve arquitetura e tecnologias e não guarda dados pessoais nem credenciais. Endereços, usuários e senhas de bancos e filas não são cadastrados.

## Fora do escopo

- Indicadores de qualidade, avaliação de qualidade e débito técnico de sistemas e aplicações.
- Dono ou time responsável e status do componente (ativo, em desativação).
- Login, perfis de usuário e trilha de auditoria.
- Atributos extensíveis por componente (parâmetros novos sem mudança de código).
- Atualização automática do catálogo a partir de alterações nas aplicações. Na versão 1, todo o cadastro é manual.
- Desenho de vários produtos ao mesmo tempo e integrações entre produtos.
- Descoberta automática de dependências (tracing, APM, eBPF).
- Renomear componentes mantendo as associações.
- Excluir produtos: eles são desativados (RF31).
- Alterar a sigla de um produto.
