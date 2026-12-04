# Arquitetura

**Analisado em:** 2026-11-26

**Padrão:** biblioteca modular (Maven multi-módulo), um módulo por recurso da API v2, todos dependentes de `anymarket-sdk-common`.

## Estrutura de Alto Nível

```
anymarket-sdk-java (pom agregador, packaging=pom)
├── anymarket-sdk-common      → HTTP, DSL REST, headers, exceções, paginação, enum MarketPlace
├── anymarket-sdk-<recurso>   → Service + dto/ + filters/ por recurso (order, product, stock, ...)
└── anymarket-sdk-all         → jar agregado (maven-assembly) que os consumidores declaram
```

Consumidores pinam `br.com.anymarket.sdk:anymarket-sdk-all` (`.gitlab-ci.yml`, `VISIBILITY_MANIFEST_ARTIFACT`). O pom raiz não é declarado como dependência por ninguém (`AGENTS.md`).

## Padrões Identificados

### Service por recurso

**Localização:** `anymarket-sdk-*/src/main/java/br/com/anymarket/sdk/<recurso>/*Service.java`
**Propósito:** encapsular as chamadas REST de um recurso da API v2.
**Implementação:** construtor recebe `apiEndPoint` (cai para `SDKConstants.ANYMARKET_HOMOLOG_API_ENDPOINT` se vazio) e opcionalmente `origin`, propagado como header `x-module-origin` via `AnymarketHeaderUtils.addModuleOriginHeader`. Métodos recebem `IntegrationHeader... headers` (token etc.).
**Exemplo:** `anymarket-sdk-order/.../OrderService.java`, `anymarket-sdk-brand/.../BrandService.java`

### Dois estilos de cliente HTTP coexistentes

1. **Herança de `HttpService`** (`anymarket-sdk-common/.../http/HttpService.java`): métodos protegidos `get/post/put/delete/patch/postFile` + `execute(BaseRequest)`. Ex.: `BrandService`, `CategoryService`, `FreightService`, `CallbackService`, `OrderPackageService`.
2. **DSL estática `AnyMarketRestDSL`** (`.../http/restdsl/`): `get(url).headers(...).routeParam(...).getResponse().to(T)`. Ex.: `OrderService`, serviços de `product`. Usada em 10 arquivos de `src/main`.

Os dois mapeiam erro HTTP de forma **diferente** (ver CONCERNS.md).

### Tradução de erro HTTP em exceção

**Localização:** `HttpService.checkGenericErrorToThrowGenericException`, `RestGetRequest.checkGenericErrorToThrowGenericException`, `Response.checkNotFound`
**Implementação:** status ≥ 400 (exceto 404) → `ErrorDTO` lido do corpo → `HttpServerException` (5xx), `UnauthorizedException` (401/403), `HttpClientException` (demais 4xx). 404 vira `NotFoundException` apenas em `Response.to(...)`. Falha de conexão → `HttpServerException(500, "Serviço indisponível...")`.
**Exemplo:** `anymarket-sdk-common/.../exception/*.java` (todas estendem `AnymarketSDKException extends RuntimeException`).

### Serialização centralizada

**Localização:** `anymarket-sdk-common/.../http/Mapper.java`
**Implementação:** `ObjectMapper` singleton estático; visibilidade só por campo (getters ignorados), datas `yyyy-MM-dd'T'HH:mm:ssXXX`, `FAIL_ON_UNKNOWN_PROPERTIES=false`.

### Paginação

**Localização:** `.../paging/Page.java`, `PageMetadata.java`, `http/PageableService.java`, `resource/Link.java`
**Implementação:** `Page<T>` com links HATEOAS; serviços paginados seguem link `next` (ex.: `OrderService.NEXT_PAGE`).

### Filtros de consulta

**Localização:** `anymarket-sdk-*/.../filters/`, contrato `http/filters/ApiFilter.java`
**Implementação:** cada filtro expõe `getKey()/getValue()` e vira query string via `RestGetRequest.filters(...)`.

### Enum `MarketPlace` como catálogo de canais

**Localização:** `anymarket-sdk-common/src/main/java/br/com/anymarket/sdk/MarketPlace.java` (~247 constantes)
**Propósito:** identificador de canal compartilhado por todos os serviços (rota `/orders/{marketplace}/...`, nome de fila via `getQueueName()`, flags `specificConsumer`, `anyBindEnabled`, `allowsChangeIdInMarketplace`).
**Implementação:** constantes geradas pelo job `generate_marketplace` através de `create-marketplace.xml` (regex que insere `NOME("Descrição")` antes do `;`). Ex.: commit `a54b53af New Marketplace VERTEM`.

## Fluxos de Dados

### Chamada típica (estilo DSL)

`OrderService.getOrder(id, headers)` → `AnyMarketRestDSL.get(endpoint + "/orders/{id}")` → `RestGetRequest.headers` (adiciona `x-module-origin` e `NewOrderTotalsPatternHeader`) → `routeParam` → `getResponse()` (Unirest `asString`, checagem de erro) → `Response.to(Order.class)` (Jackson via `Mapper`).

### Chamada típica (estilo HttpService)

`BrandService.insertBrand(brand, headers)` → `post(url, body, headers)` (serializa com `writeValueAsJson`) → `execute(request)` → `Response.to(Brand.class)`.

## Organização do Código

**Abordagem:** por recurso da API (um módulo Maven por recurso) e, dentro dele, por camada leve (`Service`, `dto/`, `filters/`).
**Limites de módulo:** módulos de recurso dependem apenas de `common` (via `dependencyManagement` do pom raiz); `anymarket-sdk-all` agrega todos.
