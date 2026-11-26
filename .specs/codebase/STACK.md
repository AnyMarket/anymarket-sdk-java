# Stack Tecnológico

**Analisado em:** 2026-11-21

## Núcleo

- Tipo: biblioteca Java (cliente HTTP da API pública ANYMARKET V2), sem runtime próprio
- Linguagem: Java 11 (`maven-compiler-plugin` 3.6.2 com `<release>11</release>` em `pom.xml`)
- Build: Maven multi-módulo, `groupId` `br.com.anymarket.sdk`, versão `0.90.89` (`pom.xml`)
- Gerenciador de pacotes: Maven; publicação no Nexus interno (`maven-releases` / `maven-snapshots`, `distributionManagement` em `pom.xml`)

## Dependências principais (`pom.xml`, `anymarket-sdk-common/pom.xml`)

- HTTP: `unirest-java` 1.4.7 — fixado; comentário no pom: "Nao atualizar para 1.4.8, quebrado compatibildiade de dependencias"
- JSON: `jackson-databind` 2.6.2, com `org.json` excluído do Unirest
- Utilitários: `guava` 18.0, `commons-lang3` 3.4
- Log: `slf4j-api` + `slf4j-log4j12` 1.7.2

## Testes

- Unitário: JUnit 4.12
- Mocks: `mockito-core` 4.11.0; `mockito-inline` só em `anymarket-sdk-order/pom.xml` (necessário para `Mockito.mockStatic`)
- Integração / E2E: não há

## Qualidade e CI

- Cobertura: JaCoCo 0.8.14 (`jacoco-maven-plugin.version`)
- Análise estática: Sonar (`sonar-maven-plugin` 3.7.0.1746, `SONAR_ANY_HOST_URL`/`SONAR_ANY_TOKEN` por variável de ambiente)
- SBOM: `cyclonedx-maven-plugin` 2.8.0
- Release: `gitflow-maven-plugin` 1.14.3
- CI: GitLab (`.gitlab-ci.yml`), templates de `anymarket/pipelines-anymarket` (`ci-cd-base-config.yml`, `visibility-manifest.yml`); goal `clean source:jar install deploy`
- `.travis.yml` (oraclejdk8) é legado e não reflete o build atual

## Serviços Externos

- API ANYMARKET V2: endpoints em `anymarket-sdk-common/src/main/java/br/com/anymarket/sdk/SDKConstants.java` (produção, sandbox, homolog)
