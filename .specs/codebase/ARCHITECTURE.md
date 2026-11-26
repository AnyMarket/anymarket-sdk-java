# Arquitetura

**Analisado em:** 2026-11-21

**Padrão:** biblioteca modular — um módulo Maven por recurso da API, todos sobre um núcleo comum (`anymarket-sdk-common`) e reunidos pelo agregador `anymarket-sdk-all`.

## Estrutura de Alto Nível

```
consumidor (ERP, integrador, serviços internos)
        │  depende de br.com.anymarket.sdk:anymarket-sdk-all
        ▼
anymarket-sdk-<recurso>  (order, product, stock, freight, ...)
   └── <Recurso>Service  ──►  anymarket-sdk-common
                                ├── http/restdsl (AnyMarketRestDSL → Unirest)
                                ├── http/HttpService (estilo antigo)
                                ├── http/Mapper (Jackson)
                                ├── http/headers (IntegrationHeader e afins)
                                └── exception (hierarquia AnymarketSDKException)
        ▼
API ANYMARKET V2 (HTTP/JSON)
```

## Padrões Identificados

### Service por recurso

**Localização:** `anymarket-sdk-*/src/main/java/br/com/anymarket/sdk/<recurso>/<Recurso>Service.java`
**Propósito:** expor as operações de um recurso da API como métodos Java.
**Implementação:** a classe recebe o endpoint base no construtor (default `SDKConstants.ANYMARKET_HOMOLOG_API_ENDPOINT` quando vazio) e, opcionalmente, o `moduleOrigin`, enviado no header `x-module-origin`. Cada método valida a entrada com `checkNotNull` do Guava, monta a URL com `routeParam` e converte a resposta com `Response.to(...)`.
**Exemplo:** `anymarket-sdk-order/src/main/java/br/com/anymarket/sdk/order/OrderService.java` (`getOrder`, `cancelItemsPartially`).

### DSL fluente de requisição

**Localização:** `anymarket-sdk-common/src/main/java/br/com/anymarket/sdk/http/restdsl/`
**Propósito:** encapsular Unirest em chamadas encadeadas (`get(url).headers(...).routeParam(...).getResponse().to(T)`).
**Implementação:** `AnyMarketRestDSL` (fábrica estática), `RestGetRequest`, `RestRequestWithBody`.
**Observação:** convive com o estilo antigo de herança de `HttpService` (`http/HttpService.java`, métodos `get/post/put/execute`).

### DTOs Jackson

**Localização:** `anymarket-sdk-*/src/main/java/.../dto/`
**Implementação:** POJOs com `@JsonIgnoreProperties(ignoreUnknown = true)` e `@JsonProperty` por campo; getters/setters escritos à mão. Exemplo: `anymarket-sdk-order/.../order/dto/OrderItemResource.java`.

### Mapeamento de erro HTTP para exceção

**Localização:** `HttpService.checkGenericErrorToThrowGenericException` e os equivalentes em `restdsl/RestGetRequest.java` e `restdsl/RestRequestWithBody.java`.
**Implementação:** status ≥ 400 (menos 404) lê `ErrorDTO` (`message`, `details`, `resources`); 500 → `HttpServerException`; 502/503/505 → `HttpServerException` "Serviço indisponível"; 401/403 → `UnauthorizedException`; demais → `HttpClientException`. Falha de conexão (`UnirestException`) → `HttpServerException` 500.

## Fluxos de Dados

### Chamada típica (ex.: `OrderService.getOrder`)

1. `checkNotNull(idOrder, ...)`.
2. `AnyMarketRestDSL.get(endpoint + "/orders/{id}")` com os `IntegrationHeader` do chamador (token `gumgaToken`, content-type, origem).
3. Unirest executa; erro HTTP vira exceção da hierarquia `AnymarketSDKException`.
4. `Mapper` (Jackson, `FAIL_ON_UNKNOWN_PROPERTIES=false`, datas como ISO) converte o JSON no DTO.

## Organização do Código

**Abordagem:** por recurso da API (um módulo Maven por recurso).
**Pacotes:** `br.com.anymarket.sdk.<recurso>`; exceções históricas: `anymarket-sdk-product` também tem `br.com.anymarket.draft.sdk`, `br.com.anymarket.i18any`, `br.com.anymarket.productsync`, `br.com.anymarket.feed`.
**Limites de módulo:** os módulos de recurso só dependem de `anymarket-sdk-common`; `anymarket-sdk-all` só agrega (não tem código).
