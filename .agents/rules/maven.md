# Regras para Maven

## Escopo

Aplicar a `pom.xml` (raiz e módulos), arquivos em `.mvn/`, scripts `mvnw`/`mvnw.cmd` e lógica de build Maven. O código da aplicação é Java e segue `java.md`. Para a organização física de módulos e pastas, consultar `folder-structure.md`; para a documentação da API, `spring-rest-docs.md`, adaptando a configuração de build ao plugin Asciidoctor para Maven.

Esta rule vale para projetos ou módulos construídos com Maven. Não introduzir Maven em um build que usa Gradle, nem o contrário, sem decisão explícita; quando o build for Gradle, seguir `gradle.md`. Os dois builds não devem coexistir no mesmo módulo.

Os exemplos são trechos ilustrativos, não instruções para substituir o POM inteiro. Preservar os plugins e versões já configurados no projeto.

## Wrapper e compatibilidade

- Executar o build com `./mvnw` ou `mvnw.cmd`, mantendo a versão definida pelo projeto. Não depender do `mvn` instalado na máquina.
- Manter no controle de versão `mvnw`, `mvnw.cmd` e `.mvn/wrapper/maven-wrapper.properties`; versionar também `.mvn/wrapper/maven-wrapper.jar` somente se o tipo de distribuição do Wrapper o gerar (`bin` ou `script`). O tipo padrão, `only-script`, não usa JAR.
- Atualizar o Wrapper pelo goal `wrapper:wrapper`, com versão explícita, e revisar os arquivos gerados. Registrar `distributionSha256Sum` em `maven-wrapper.properties` para validar a distribuição baixada.
- Usar a versão estável mais recente compatível do Maven 3. Em dezembro de 2026, ela é a 3.10.3. O Maven 4 ainda é candidato (`4.0.0-rc-7`) e a própria documentação o declara inadequado para produção: não adotá-lo no build compartilhado.
- Manter o build pronto para o Maven 4: zero avisos no Maven 3, nenhum plugin declarado duas vezes, nenhuma execução vinculada a fases `pre-*`/`post-*` e nenhum uso das propriedades `executionRootDirectory` e `multiModuleProjectDirectory`.
- Validar a combinação de Maven, JDK, Spring Boot e plugins antes de alterar versões. Em uma atualização solicitada, consultar as notas de versão do Maven e dos plugins afetados.
- Definir a versão do Java com `release`, nunca com `source`/`target`. Com o `spring-boot-starter-parent`, definir a propriedade `java.version`, que o parent repassa a `maven.compiler.release`; sem esse parent, definir `maven.compiler.release` diretamente. Usar o formato sem prefixo: `25`, nunca `1.25`.
- Executar o Maven com um JDK 25. Quando o JDK que roda o Maven for outro, usar toolchains (`maven-toolchains-plugin` com `~/.m2/toolchains.xml`), que a documentação indica como o meio preferível para usar outro JDK. O `toolchains.xml` é local da máquina e não deve ser versionado.
- Não habilitar `--enable-preview` no compilador, no Surefire, no Failsafe nem na execução, conforme `java.md`.
- Preservar a opção `<parameters>true</parameters>` do `maven-compiler-plugin`, que o parent do Spring Boot já configura, conforme `java.md`.

O alvo é Java 25 (LTS). Exemplo em `pom.xml` raiz que herda do Spring Boot:

Evitar como padrão:

```xml
<properties>
    <maven.compiler.source>25</maven.compiler.source>
    <maven.compiler.target>25</maven.compiler.target>
</properties>
```

Preferir, substituindo as propriedades acima:

```xml
<properties>
    <java.version>25</java.version>
</properties>
```

- Versões de Maven, plugins, dependências, drivers dos bancos e Gatling fazem parte da configuração registrada em cada execução do benchmark, conforme [AGENTS.md](../../AGENTS.md). Fixá-las explicitamente ou pelo BOM; nunca usar intervalos de versão nem as metaversões `LATEST`/`RELEASE`.
- Uma mudança de versão de driver, JDK ou Spring Boot invalida a comparação com execuções anteriores; registrar a mudança e não misturar resultados de versões diferentes no mesmo comparativo.

Exemplo de atualização do Wrapper, apenas quando a atualização fizer parte da tarefa. Substituir o marcador por uma versão previamente validada:

```sh
./mvnw wrapper:wrapper -Dmaven=<versao-validada>
```

## Organização do POM e módulos

- Seguir o layout padrão (`src/main/java`, `src/main/resources`, `src/test/java`, `src/test/resources`) sem reconfigurar diretórios. Saídas de build ficam em `target/`, que não é pasta de código-fonte nem vai para o controle de versão.
- Usar `modelVersion` `4.0.0`. O modelo `4.1.0` exige Maven 4.
- Seguir as convenções de coordenadas: `groupId` a partir de um domínio invertido, `artifactId` com letras minúsculas, dígitos e hífens, e `version` em versionamento semântico, com `-SNAPSHOT` durante o desenvolvimento.
- Em projetos com vários módulos, o POM raiz usa `<packaging>pom</packaging>`, lista os módulos em `<modules>` e é o parent de cada um. O nome do diretório do módulo deve coincidir com seu `artifactId`.
- Centralizar no POM raiz o que é compartilhado: `<properties>`, `<dependencyManagement>` e `<pluginManagement>`. Os módulos declaram apenas o que usam, sem repetir versões.
- Referenciar outro módulo do mesmo reator com `${project.version}`.
- Usar o prefixo `project.` em expressões (`${project.version}`, `${project.basedir}`); os prefixos `pom.` e as formas sem prefixo estão obsoletos.
- Definir `project.build.sourceEncoding` como `UTF-8`. O parent do Spring Boot já define esse valor.
- Registrar opções de linha de comando compartilhadas em `.mvn/maven.config` e opções da JVM do próprio Maven em `.mvn/jvm.config`, em vez de exigir flags manuais ou variáveis de ambiente.
- Usar versões CI-friendly (`${revision}`, `${sha1}`, `${changelist}`) somente com o `flatten-maven-plugin` no Maven 3, conforme a documentação; essas são as únicas propriedades aceitas no elemento `<version>`.

Exemplo de POM raiz agregador, que herda do Spring Boot. Substituir `x.y.z` pela versão do Spring Boot validada no projeto:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>x.y.z</version>
        <relativePath/>
    </parent>

    <groupId>com.db</groupId>
    <artifactId>database-compare</artifactId>
    <version>0.1.0-SNAPSHOT</version>
    <packaging>pom</packaging>

    <modules>
        <module>domain</module>
        <module>app</module>
        <module>benchmark</module>
    </modules>

    <properties>
        <java.version>25</java.version>
    </properties>
</project>
```

Exemplo de dependência entre módulos em `app/pom.xml`, que herda do POM raiz:

```xml
<parent>
    <groupId>com.db</groupId>
    <artifactId>database-compare</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</parent>

<artifactId>app</artifactId>

<dependencies>
    <dependency>
        <groupId>com.db</groupId>
        <artifactId>domain</artifactId>
        <version>${project.version}</version>
    </dependency>
</dependencies>
```

## Dependências e repositórios

- Declarar explicitamente toda dependência usada diretamente pelo código, mesmo que ela já chegue de forma transitiva. Conferir com `dependency:analyze`.
- Escolher o escopo adequado: `compile` (padrão), `provided`, `runtime` ou `test`. Não usar o escopo `system`; a documentação o desaconselha.
- Gerenciar versões em `<dependencyManagement>` ou por BOM importado (`<type>pom</type>` com `<scope>import</scope>`). Quando houver mais de um BOM, a ordem importa: o primeiro importado prevalece.
- Não importar um BOM definido em um módulo do próprio POM que o importa.
- Preservar o gerenciamento de dependências do Spring Boot e justificar qualquer sobrescrita de versão. Herdando do `spring-boot-starter-parent`, sobrescrever pela propriedade de versão que ele expõe; com o BOM importado, essas propriedades não têm efeito, e a versão deve ser declarada no `<dependencyManagement>` do próprio POM, que prevalece sobre o import.
- Lembrar que a mediação escolhe a definição mais próxima na árvore e, em empate, a primeira declarada. Investigar conflitos com `dependency:tree` antes de agir.
- Usar exclusões apenas como último recurso, na dependência que de fato traz o artefato indesejado; elas afetam todo o grafo abaixo do ponto declarado. Para banir um artefato do projeto inteiro, usar a regra `bannedDependencies` do `maven-enforcer-plugin`.
- Usar `<optional>true</optional>` somente em bibliotecas que não possam ser divididas em módulos.
- Não declarar repositórios no POM sem necessidade: o Maven Central já vem do Super POM. Configurar espelhos (`<mirrors>`) e repositórios corporativos no `settings.xml`, e usar um repository manager como proxy quando houver repositórios privados.
- Não depender do conteúdo do repositório local (`~/.m2/repository`), que varia por máquina. Não usar `install:install-file` para resolver dependências do build compartilhado; publicar o artefato em um repositório gerenciado.
- Não usar `mvn install` para que um módulo enxergue outro: o reator resolve dependências entre módulos do mesmo build.
- Fornecer credenciais pelo `<servers>` do `settings.xml` do usuário ou do CI, com `id` igual ao do repositório. Nunca gravá-las no `pom.xml`, em `.mvn/` ou em outro arquivo versionado. A criptografia de senhas do Maven 3 é apenas ofuscação; no CI, preferir variáveis de ambiente do cofre de segredos (`${env.NOME}`).

Exemplo com dependências previstas para o `app`, cujas versões são fornecidas pelo BOM do Spring Boot:

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

Quando não for possível herdar do `spring-boot-starter-parent`, importar o BOM do Spring Boot. Nesse modelo, o BOM não gerencia plugins: fixar em `<pluginManagement>` as versões de `spring-boot-maven-plugin`, `maven-compiler-plugin`, `maven-surefire-plugin` e dos demais plugins usados, além de configurar `release`, `parameters` e a codificação.

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-dependencies</artifactId>
            <version>${spring-boot.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

Exemplo de diagnóstico de uma dependência de produção:

```sh
./mvnw -pl app -am dependency:tree -Dincludes='*:jackson-databind'
./mvnw -pl app -am dependency:analyze
```

## Plugins e ciclo de vida

- Fixar a versão de todo plugin, em `<pluginManagement>` do POM raiz ou pelo parent do Spring Boot. A documentação exige isso para garantir reprodutibilidade.
- Declarar cada plugin uma única vez por POM. Para executá-lo mais de uma vez, usar `<executions>` com `<id>` únicos e `<phase>` explícita.
- Vincular goals às fases do ciclo de vida, em vez de exigir que sejam chamados manualmente. Não vincular execuções a fases `pre-*`/`post-*` quando houver alternativa; o Maven 4 as substitui.
- Chamar fases, não goals isolados, para validar o build. A fase preferida é `verify`, que inclui testes de integração e verificações adicionais. Não chamar `integration-test` diretamente, pois as etapas de `post-integration-test` não executam.
- Separar testes unitários (`maven-surefire-plugin`, fase `test`) dos testes de integração e e2e (`maven-failsafe-plugin`, goals `integration-test` e `verify`). Para os testes com a tag `e2e` de `e2e-tests.md`, excluí-los do Surefire com `<excludedGroups>e2e</excludedGroups>` e incluí-los no Failsafe com `<groups>` e `<includes>` compatíveis com a nomenclatura dos testes.
- No módulo executável, aplicar o `spring-boot-maven-plugin`, cujo goal `repackage` o parent do Spring Boot vincula à fase `package`. Não aplicá-lo a módulos de biblioteca como `domain`.
- Usar `<inherited>false</inherited>` quando a configuração de um plugin do POM raiz não deve propagar para os módulos.
- Usar o `maven-enforcer-plugin` para falhar cedo com versões de Maven e Java incompatíveis (`requireMavenVersion`, `requireJavaVersion`) e com dependências banidas (`bannedDependencies`).
- Manter o build reprodutível. A partir do Maven 3.10 esse modo vem ativo por padrão; definir `project.build.outputTimestamp` no POM raiz para controlar o valor e conferir os plugins com `artifact:check-buildplan`.

Exemplo de plugin com versão gerenciada no POM raiz e declarado sem versão no módulo, para builds que não herdam do Spring Boot. Substituir o marcador por uma versão validada:

```xml
<!-- pom.xml raiz -->
<build>
    <pluginManagement>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-failsafe-plugin</artifactId>
                <version>versao-validada</version>
            </plugin>
        </plugins>
    </pluginManagement>
</build>
```

```xml
<!-- app/pom.xml -->
<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-failsafe-plugin</artifactId>
            <executions>
                <execution>
                    <id>testes-e2e</id>
                    <goals>
                        <goal>integration-test</goal>
                        <goal>verify</goal>
                    </goals>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

## Recursos e perfis

- Ativar a filtragem de recursos apenas nos diretórios que precisam dela, com `<filtering>true</filtering>`. Nunca filtrar arquivos binários, pois a filtragem os corrompe.
- Com o parent do Spring Boot, o delimitador da filtragem Maven em `application*.properties` e `application*.yml` é `@...@`; `${...}` permanece reservado aos placeholders do Spring. Usar `@project.version@`, não `${project.version}`, nesses arquivos.
- Não usar perfis Maven para gerar artefatos diferentes por ambiente. A mesma imagem do `app` deve servir a todos os ambientes; a configuração de execução fica nos perfis e propriedades externas do Spring Boot.
- Reservar perfis Maven para variações de build, como ativar um conjunto de testes ou de plugins. Cobrir todas as combinações previstas e evitar `activeByDefault`, que se desativa quando outro perfil do POM é ativado.
- Não fazer o build depender de propriedades definidas apenas no `settings.xml` de uma máquina; o que altera o resultado do build pertence ao POM.
- Conferir perfis ativos com `help:active-profiles` e o POM resultante com `help:effective-pom`.

## Verificação

- Após alterar POMs, validar o modelo com `./mvnw validate` e corrigir todos os avisos. Para tratar avisos como falha, usar `--fail-on-severity WARN`.
- Para mudanças que atinjam compilação, dependências ou empacotamento, executar `./mvnw verify`. Usar `clean install` apenas quando a instalação no repositório local for de fato necessária.
- Selecionar módulos com `-pl` e incluir suas dependências do reator com `-am`. Com `-pl` sem `-am`, os módulos dependentes são resolvidos do repositório local e podem estar desatualizados.
- Ao filtrar testes com `-Dtest` em vários módulos, adicionar `-Dsurefire.failIfNoSpecifiedTests=false`, pois os módulos sem o teste selecionado falham.
- Executar `clean` ao trocar perfis, remover ou renomear fontes e recursos, ou quando houver suspeita de saída obsoleta em `target/`.
- No CI, usar `--batch-mode` e `--no-transfer-progress`.
- Não usar `-DskipTests` nem `-Dmaven.test.skip=true` para declarar um build verde.
- Informar os comandos executados e eventuais limitações de ambiente; não afirmar que o build passou sem verificar o resultado.

Exemplos de comandos para selecionar conforme a alteração:

```sh
./mvnw validate
./mvnw -pl app -am test -Dtest=ApplicationTest -Dsurefire.failIfNoSpecifiedTests=false
./mvnw verify
./mvnw help:effective-pom -Doutput=target/effective-pom.xml
```

## Referências

- [Índice dos guias do Maven](https://maven.apache.org/guides/index.html).
- [Ciclo de vida do build](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html).
- [Introdução ao POM](https://maven.apache.org/guides/introduction/introduction-to-the-pom.html).
- [Mecanismo de dependências](https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html).
- [Dependências opcionais e exclusões](https://maven.apache.org/guides/introduction/introduction-to-optional-and-excludes-dependencies.html).
- [Builds com vários módulos](https://maven.apache.org/guides/mini/guide-multiple-modules.html).
- [Layout padrão de diretórios](https://maven.apache.org/guides/introduction/introduction-to-the-standard-directory-layout.html).
- [Configuração de plugins](https://maven.apache.org/guides/mini/guide-configuring-plugins.html).
- [Versão alvo do Java](https://maven.apache.org/guides/mini/guide-java-target.html).
- [Toolchains](https://maven.apache.org/guides/mini/guide-using-toolchains.html).
- [Builds reprodutíveis](https://maven.apache.org/guides/mini/guide-reproducible-builds.html).
- [Filtragem de recursos](https://maven.apache.org/guides/mini/guide-filtering-resources.html).
- [Perfis](https://maven.apache.org/guides/introduction/introduction-to-profiles.html).
- [Repositórios](https://maven.apache.org/guides/introduction/introduction-to-repositories.html) e [uso de repository manager](https://maven.apache.org/repository-management.html).
- [Espelhos](https://maven.apache.org/guides/mini/guide-mirror-settings.html) e [credenciais de deploy](https://maven.apache.org/guides/mini/guide-deployment-security-settings.html).
- [Convenções de nomes](https://maven.apache.org/guides/mini/guide-naming-conventions.html).
- [Versões CI-friendly](https://maven.apache.org/maven-ci-friendly.html).
- [Maven Wrapper](https://maven.apache.org/wrapper/).
- [Migração para o Maven 4](https://maven.apache.org/guides/mini/guide-migration-to-mvn4.html).

A documentação do site acompanha a versão publicada do Maven e dos plugins. Antes de usar um recurso, confirmar sua disponibilidade na versão do Wrapper e dos plugins deste projeto.
