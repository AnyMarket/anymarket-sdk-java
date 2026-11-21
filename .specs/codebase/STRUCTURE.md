# Estrutura do Projeto

**Analisado em:** 2026-11-21

**Raiz:** `anymarket-sdk-java/`

## Árvore de Diretórios

```
anymarket-sdk-java/
├── pom.xml                      # agregador, versões e plugins
├── anymarket-sdk-all/           # só pom: agrega todos os módulos
├── anymarket-sdk-common/        # HTTP, mapper, headers, exceções, paginação
├── anymarket-sdk-order/         # pedidos, pacotes, reservas, devoluções
├── anymarket-sdk-product/       # produtos, SKUs, imagens, drafts
├── anymarket-sdk-stock/ ... anymarket-sdk-variation/   # demais recursos
├── docs/API_VISIBILITY.md
├── AGENTS.md
└── .gitlab-ci.yml
```

## Organização por Módulo

| Módulo | Classes main / teste | Arquivos-chave |
|---|---|---|
| `anymarket-sdk-common` | 44 / 7 | `http/HttpService.java`, `http/restdsl/*`, `http/Mapper.java`, `exception/*`, `SDKConstants.java` |
| `anymarket-sdk-order` | 80 / 35 | `order/OrderService.java`, `OrderPackageService.java`, `OrderReservationService.java`, `OrderReturnService.java`, `order/dto/*` |
| `anymarket-sdk-product` | 60 / 6 | `product/`, `draft/sdk/`, `productsync/`, `feed/`, `i18any/` |
| `anymarket-sdk-stock` | 9 / 1 | estoque |
| `anymarket-sdk-template` | 10 / 1 | templates de anúncio |
| `anymarket-sdk-freight` | 8 / 2 | frete |
| demais (`brand`, `callback`, `campaign`, `categories`, `delegator`, `fileimport`, `marketplaces`, `monitor`, `parameter`, `printtag`, `profile`, `question`, `variation`, `automatic-message`) | 1–6 / 0–2 | um `Service` + DTOs |
| `anymarket-sdk-all` | 0 / 0 | só dependências |

## Onde as coisas moram

**Operação de um recurso:** `anymarket-sdk-<recurso>/src/main/java/br/com/anymarket/sdk/<recurso>/<Recurso>Service.java`
**Contrato JSON:** `.../<recurso>/dto/`
**Filtros de listagem:** `.../<recurso>/filters/` (ex.: `order/filters/`)
**Infra HTTP compartilhada:** `anymarket-sdk-common/src/main/java/br/com/anymarket/sdk/http/`
**Configuração de endpoint:** `SDKConstants.java` e construtor de cada `Service`

## Arquivos soltos na raiz

`create-marketplace.xml`, `createmarketplace.xml`, `pom.pom.bak` e `.pom.xml.swp` estão versionados e não participam do build (ver CONCERNS).
