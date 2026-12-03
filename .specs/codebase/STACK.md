# Stack Tecnológico

**Analisado em:** 2026-11-26

## Núcleo

- Tipo: biblioteca cliente (SDK) da API v2 do ANYMARKET, sem runtime próprio — consumida como jar pelos serviços (`anymarket-sdk-all`)
- Linguagem: Java 11 (`<release>11</release>` no `maven-compiler-plugin`, `pom.xml`; `JAVA_VERSION: 11` em `.gitlab-ci.yml`)
- Build: Maven multi-módulo, versão atual `0.90.89` (`pom.xml`)
- Versionamento: `gitflow-maven-plugin` 1.14.3 (hotfix/release com snapshot, `pom.xml`)
- Publicação: Nexus interno (`distributionManagement` → `nexus.anymarket.internal:8081`, `pom.xml`)

## Backend (cliente HTTP)

- Estilo de API consumida: REST/JSON da API v2 (`SDKConstants.ANYMARKET_*_API_ENDPOINT`)
- Cliente HTTP: Unirest `1.4.7` — fixado; comentário no `pom.xml` proíbe subir para 1.4.8 por quebra de compatibilidade
- Serialização: Jackson `jackson-databind` (propriedade `jackson.version` 2.6.2, mas o `jackson-bom` 2.17.0 importado no `dependencyManagement` define a versão efetiva dos artefatos do BOM)
- Utilitários: Guava 18.0, commons-lang3 3.4, commons-text 1.12.0, commons-collections 3.2.2
- Log: slf4j-api / slf4j-log4j12 1.7.2, log4j-core/api 2.21.1
- Sem banco de dados, sem autenticação própria (token repassado via header `IntegrationHeader`)

## Testes

- Unitário: JUnit 4.12 + Mockito 4.11.0 (`mockito-core` e `mockito-inline`, este último para `mockStatic`)
- Integração: nenhum identificado
- E2E: não se aplica (biblioteca)
- Cobertura: JaCoCo 0.8.14 (`prepare-agent` + `report` na fase `test`)

## Ferramentas de Desenvolvimento

- Qualidade: SonarQube via `sonar-maven-plugin` 3.7.0.1746 (profile `sonar` ativo por padrão)
- SBOM: `cyclonedx-maven-plugin` 2.8.0 (`makeAggregateBom` no `package`)
- Javadoc: `maven-javadoc-plugin` com `doclint=none` e `failOnError=false`
- CI: GitLab CI herdado de `anymarket/pipelines-anymarket` (`dependencies/ci-cd-base-config.yml` + `visibility-manifest.yml`)
- Geração de marketplace: scripts Ant `create-marketplace.xml` / `createmarketplace.xml` (inserem constante no enum `MarketPlace`)
- Legado: `.travis.yml` (oraclejdk8) — não é mais usado
