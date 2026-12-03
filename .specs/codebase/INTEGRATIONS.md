# Integrações Externas

**Analisado em:** 2026-11-26

## Integrações de API

### API v2 do ANYMARKET

**Propósito:** única API consumida pela biblioteca; todos os services são clientes dela.
**Localização:** `anymarket-sdk-*/.../*Service.java`, transporte em `anymarket-sdk-common/.../http/` (Unirest 1.4.7).
**Endpoints base** (`anymarket-sdk-common/.../SDKConstants.java`):
- Produção: `http://api.anymarket.com.br/v2`
- Sandbox: `http://sandbox-api.anymarket.com.br/v2`
- Homolog (default quando `apiEndPoint` vem vazio): `http://hom-api.anymarket.com.br/v2`
**Autenticação:** token repassado pelo consumidor como `IntegrationHeader` (`http/headers/AnymarketTokenHeader.java`); a lib não guarda credencial.
**Headers adicionados pela lib:** `x-module-origin` (`ModuleOriginHeader`, quando o service recebe `origin`), padrão de totais de pedido (`NewOrderTotalsPatternHeader`, sempre, em `RestGetRequest.headers`), `Content-Type` (`ContentTypeHeader`, `AnymarketContentTypes`).
**Endpoints-chave (amostra):** `/orders/{id}`, `/orders/{marketplace}/{id}/status`, `/orders` (paginado com filtros), `/brands`.

## Infraestrutura de build e distribuição

**Nexus:** publicação de releases/snapshots em `http://nexus.anymarket.internal:8081/repository/maven-{releases,snapshots}/` (`pom.xml`, `distributionManagement`).
**SonarQube:** `SONAR_ANY_HOST_URL` / `SONAR_ANY_TOKEN` por variável de ambiente (profile `sonar`).
**Pipelines:** `anymarket/pipelines-anymarket` (`ci-cd-base-config.yml`, `visibility-manifest.yml`), que inclui os jobs `project_patterns`, `spec_validation`, `build_project`, `sonar_scan`.
**Manifesto de visibilidade:** `<artifactId>-<versão>-visibility.json` publicado com o jar de `anymarket-sdk-all`, consumido pelo docs-sync de `anymarket/docs` (`AGENTS.md`).

## Geração de marketplace

**Job:** `generate_marketplace` (orquestrado pela skill/job generate-marketplace, junto de Core, Frontend v3 e Api Marketplaces).
**Implementação:** `create-marketplace.xml` recebe `MARKETPLACE_ENUM`, `MARKETPLACE_NAME`, `IS_PRODUCTION`; em sandbox insere `ENUM("Nome")` no `MarketPlace.java` por `replaceregexp` e faz `git add`; em produção só ecoa e ignora.

## Webhooks / Jobs em Background

Nenhum — a biblioteca não expõe endpoints nem consome filas. O enum `MarketPlace.getQueueName()` apenas fornece o nome de fila usado pelos consumidores.
