# Integrações Externas

**Analisado em:** 2026-11-21

## API ANYMARKET V2

**Propósito:** única integração da biblioteca: todos os services chamam a API pública V2.
**Implementação:** `anymarket-sdk-common/src/main/java/br/com/anymarket/sdk/http/` (Unirest via `AnyMarketRestDSL` ou `HttpService`).
**Configuração:** endpoint passado no construtor de cada `Service`; sem ele, `SDKConstants.ANYMARKET_HOMOLOG_API_ENDPOINT` (`http://hom-api.anymarket.com.br/v2`). Também existem `ANYMARKET_PRODUCTION_API_ENDPOINT` e `ANYMARKET_SANDBOX_API_ENDPOINT`, e a chave de propriedade `anymarket.api.endpoint`.
**Autenticação:** token do chamador em `IntegrationHeader` (`http/headers/AnymarketTokenHeader.java`); a lib não guarda credencial.
**Headers adicionais:** `x-module-origin` (`ModuleOriginHeader`, `SDKConstants.ANYMARKET_MODULE_ORIGIN_HEADER`), content-type (`ContentTypeHeader`, `AnymarketContentTypes`), padrão de totais do pedido (`NewOrderTotalsPatternHeader`).

### Endpoints-chave (exemplos do módulo de pedidos)

- `GET /orders/{id}`, `GET /orders` com filtros (`order/filters/`), `GET /orders/{marketplace}/{id}/status` — `OrderService.java`
- `PUT /orders/{id}` com a venda completa e `items[].partialCancellation` nos itens a cancelar — `OrderService.cancelItemsPartially(Order)` (o PUT da V2 regrava `partnerId`/`partnerNumber` com o corpo)
- Pacotes, reservas e devoluções — `OrderPackageService.java`, `OrderReservationService.java`, `OrderReturnService.java`

## Publicação

**Nexus interno:** releases e snapshots em `nexus.anymarket.internal:8081` (`distributionManagement` em `pom.xml`).
**Manifesto de visibilidade:** o CI publica `<artifactId>-<versão>-visibility.json` só com os enums, artefato `anymarket-sdk-all` (`.gitlab-ci.yml`, `AGENTS.md`).

## Webhooks / Jobs em Background

Não há: a biblioteca não recebe chamadas nem roda processos próprios.
