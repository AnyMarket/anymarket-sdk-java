# Concerns da Base de Código

**Data da análise:** 2026-11-21

## Considerações de Segurança

**Endpoints padrão em HTTP sem TLS:**

- Risco: `SDKConstants.java` define produção, sandbox e homolog como `http://...`; quem usa o default trafega o token em claro.
- Arquivos: `anymarket-sdk-common/src/main/java/br/com/anymarket/sdk/SDKConstants.java`
- Mitigação atual: o consumidor pode passar o endpoint no construtor do `Service`.
- Recomendações: trocar os defaults para `https://` e tornar as constantes `final` (hoje são `public static` mutáveis).

**Token no `toString` do header:**

- Risco: `AnymarketTokenHeader.toString()` inclui o valor do `gumgaToken`; qualquer log do header (ou de uma coleção de headers) vaza a credencial.
- Arquivos: `anymarket-sdk-common/src/main/java/br/com/anymarket/sdk/http/headers/AnymarketTokenHeader.java`
- Recomendações: mascarar o token no `toString`.

## Dependências em Risco

**Bibliotecas antigas e fixadas:**

- Problema: `jackson-databind` 2.6.2, `guava` 18.0, `commons-lang3` 3.4 e `unirest-java` 1.4.7 (fixado por comentário no `pom.xml`). São linhas antigas, sem atualização de segurança há anos; o job `gemnasium-maven-dependency_scanning` do pipeline é quem lista os CVEs vigentes.
- Arquivos: `pom.xml` (`<properties>`), `anymarket-sdk-common/pom.xml`
- Impacto: risco transitivo para todo consumidor de `anymarket-sdk-all`.
- Correção: atualizar em MR próprio, validando a compatibilidade do Unirest (motivo do pin) e rodando `mvn test` em todos os módulos.

## Tech Debt

**Dois estilos de cliente HTTP em paralelo:**

- Problema: `HttpService` (herança) e `restdsl/AnyMarketRestDSL` (fluente) repetem o mapeamento de erro.
- Arquivos: `http/HttpService.java`, `http/restdsl/RestGetRequest.java`, `http/restdsl/RestRequestWithBody.java`
- Impacto: correção de tratamento de erro precisa ser feita em três lugares.
- Correção: centralizar o `checkGenericErrorToThrowGenericException` num utilitário único e migrar services antigos para o DSL.

**Erro de parse engolido com `System.out.println`:**

- Problema: falha ao ler `ErrorDTO` é impressa no stdout e a exceção segue com o corpo bruto; `SDKUrlEncoder` usa `printStackTrace`.
- Arquivos: `http/HttpService.java`, `http/restdsl/RestGetRequest.java`, `http/restdsl/RestRequestWithBody.java`, `util/SDKUrlEncoder.java`
- Correção: usar o SLF4J já declarado como dependência.

**Arquivos sem uso versionados na raiz:**

- Problema: `.pom.xml.swp`, `pom.pom.bak`, `create-marketplace.xml`, `createmarketplace.xml` e `.travis.yml` (oraclejdk8) não participam do build atual.
- Correção: remover em MR de limpeza e adicionar `*.swp`/`*.bak` ao `.gitignore`.

**Código não relacionado à API no módulo de produto:**

- Problema: `anymarket-sdk-product` tem pacotes fora de `br.com.anymarket.sdk` (`draft/sdk/Run.java` com `main`, `productsync`, `feed`, `i18any`).
- Correção: confirmar uso e mover ou remover.

## Lacunas de Cobertura de Testes

- `anymarket-sdk-fileimport`, `anymarket-sdk-parameter` e `anymarket-sdk-printtag` não têm teste (contagem por módulo em `STRUCTURE.md`).
- `anymarket-sdk-product` tem 6 testes para 60 classes.
- Não há teste de integração contra a API (nem com servidor HTTP falso): o contrato só é verificado por mock do DSL.
- Correção: priorizar teste por mock do DSL nos services sem cobertura antes de mudar comportamento neles.
