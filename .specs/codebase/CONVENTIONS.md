# Convenções de Código

**Analisado em:** 2026-11-26

## Nomenclatura

**Arquivos/Classes:** PascalCase, sufixo pelo papel.
Exemplos: `OrderService`, `BrandService`, `OrderPartnerIdFilter`, `ErrorDTO`, `AvailableStockDTO`, `Order` (DTO sem sufixo também ocorre).

**Pacotes:** `br.com.anymarket.sdk.<recurso>[.dto|.filters]`.
Exceção: `anymarket-sdk-fileimport` usa `br.com.anymarket.fileimport` (sem `.sdk`); `anymarket-sdk-printtag` usa `br.com.anymarket.sdk.order`.

**Métodos:** camelCase com verbo + recurso.
Exemplos: `getOrder`, `getOrderByPartnerID`, `getOrderStatusByMarketplaceId`, `insertBrand`, `insertBrandIfNotExists`, `updateBrand`.

**Constantes:** `UPPER_SNAKE_CASE`.
Exemplos: `BRANDS_URI`, `NEXT_PAGE`, `PAGED_TYPE_REFERENCE`, `ANYMARKET_HOMOLOG_API_ENDPOINT`.

**Enum `MarketPlace`:** constante `UPPER_SNAKE_CASE` derivada do nome (espaços → `_`, maiúsculas, conforme `name-replace` em `create-marketplace.xml`), descrição legível no construtor.
Exemplos: `NINETY_NINE_FOOD("99 Food")`, `TROCAMOTOR_NOVA_API("Trocamotor Nova API")`, `VERTEM("Vertem")`. Nova constante entra **no fim** da lista, antes do `;`.

## Organização Interna

**Imports:** sem ordenação forçada; imports estáticos agrupados no fim (`OrderService.java`: `AnymarketHeaderUtils.addModuleOriginHeader`, `AnyMarketRestDSL.*`, `Preconditions.checkNotNull`).
**Estrutura do Service:** constantes → campos (`apiEndPoint`, `moduleOrigin`) → dois construtores (`(apiEndPoint)` e `(apiEndPoint, origin)`) → métodos públicos → helpers privados.

## Tipagem / Documentação

**Abordagem:** Java tipado com generics em `Page<T>`/`TypeReference<T>`. Javadoc praticamente ausente; comentários de autoria antigos (`Created by marcio.scharam on ...`) em `exception/*.java` e `SDKConstants.java`.

## Validação de entrada

**Padrão:** Guava `checkNotNull(valor, "Erro ao ...: X não informado")` no início do método — mensagem em PT-BR. Lança `NullPointerException` (os testes esperam isso, ex.: `should_throw_null_pointer_when_get_order_id_null`).

## Tratamento de Erros

**Padrão:** exceções unchecked da hierarquia `AnymarketSDKException` (`HttpClientException`, `HttpServerException`, `UnauthorizedException`, `NotFoundException`, `ClientException`). Mensagens de negócio em PT-BR com `String.format` (`OrderService.getOrderByPartnerID`). `IOException` de Jackson é embrulhada em `RuntimeException` (`HttpService.readValue`, `Response.to`).

## Comentários

**Estilo:** raros; usados para avisos de build (`<!-- Nao atualizar para 1.4.8 ... -->` no `pom.xml`) e anotação `@Deprecated` sem javadoc (`OrderService.getOrderByIdInMarketplace`).

## Commits / Branches (observado no histórico)

- Hotfix: `hf/<idCard>_<Nome>` → `hotfix/<versão>` (ex.: `hf/2217252_Fravega`), commits `Update versions for hotfix` / `Update for next development version` gerados pelo gitflow.
- Marketplace novo: commit `New Marketplace <NOME>` gerado pelo job.
