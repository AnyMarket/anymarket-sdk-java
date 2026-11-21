# Convenções de Código

**Analisado em:** 2026-11-21

## Nomenclatura

**Arquivos/classes:** `PascalCase`; serviços terminam em `Service`, DTOs de API em `Resource` ou nome do conceito.
Exemplos: `OrderService.java`, `OrderItemResource.java`, `OrderCancellationCode.java`, `IntegrationHeader.java`.

**Métodos:** `camelCase` com verbo da operação.
Exemplos: `getOrder`, `getOrderByPartnerID`, `cancelItemsPartially` (`OrderService.java`).

**Constantes:** `UPPER_SNAKE_CASE`, frequentemente `public static`.
Exemplos: `PAGED_TYPE_REFERENCE`, `NEXT_PAGE` (`OrderService.java`); `ANYMARKET_HOMOLOG_API_ENDPOINT` (`SDKConstants.java`, sem `final`).

**Propriedades JSON:** `camelCase` explícito em `@JsonProperty`, espelhando a API V2 (`orderItemId`, `partialCancellation`).

## Organização Interna

**Imports:** sem ordenação automatizada aparente; imports estáticos do Guava (`checkNotNull`, `isNullOrEmpty`) e do `AnyMarketRestDSL`.
**Service:** campos de endpoint/origem → construtores → métodos públicos por operação → helpers privados (`OrderService.java`).
**DTO:** campos anotados → construtores → getters/setters manuais. Lombok não é usado.

## Tratamento de Erros

**Padrão:** validação de entrada com `checkNotNull(valor, "Erro ao ...: X não informado")` (mensagens em PT-BR); erros HTTP traduzidos para `HttpClientException`, `HttpServerException`, `UnauthorizedException`, `NotFoundException` (`anymarket-sdk-common/.../exception/`). Exceções são unchecked.

## Serialização

- Campo que só deve ir quando preenchido usa `@JsonInclude(JsonInclude.Include.NON_NULL)` no campo (ex.: `OrderItemResource.partialCancellation`).
- Leitura tolerante: `@JsonIgnoreProperties(ignoreUnknown = true)` nos DTOs e `FAIL_ON_UNKNOWN_PROPERTIES=false` no `Mapper`.

## Comentários

**Estilo:** código praticamente sem comentários; javadoc ausente nos services. A documentação de visibilidade fica em `AGENTS.md` e `docs/API_VISIBILITY.md`.

## Visibilidade de API

A lib não usa tags `@api.*`; o CI publica um manifesto só com os enums (`AGENTS.md`). Remover ou renomear valor de enum pode quebrar a documentação de quem consome — avisar o time de `anymarket/docs`.
