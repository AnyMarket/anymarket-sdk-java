# Estrutura do Projeto

**Analisado em:** 2026-11-26

**Raiz:** `anymarket-sdk-java/`

## Árvore de Diretórios

```
anymarket-sdk-java/
├── pom.xml                       # agregador, dependencyManagement, plugins
├── .gitlab-ci.yml                # inclui pipelines-anymarket
├── AGENTS.md                     # manifesto de visibilidade (enums)
├── docs/API_VISIBILITY.md
├── create-marketplace.xml        # Ant: gera constante no enum MarketPlace
├── createmarketplace.xml         # Ant: versão antiga (marketplace fixo "Steck")
├── anymarket-sdk-common/         # núcleo compartilhado
│   └── src/main/java/br/com/anymarket/sdk/
│       ├── MarketPlace.java, SDKConstants.java, SKU*.java
│       ├── http/ (HttpService, Response, Mapper, restdsl/, headers/, filters/)
│       ├── dto/, exception/, paging/, resource/, serializer/, util/
├── anymarket-sdk-<recurso>/      # um por recurso
│   └── src/{main,test}/java/br/com/anymarket/sdk/<recurso>/{*Service, dto/, filters/}
└── anymarket-sdk-all/            # assembly de todos os módulos (sem código)
```

## Organização por Módulo

| Módulo | Arquivos main / test | Arquivos-chave |
|---|---|---|
| `anymarket-sdk-common` | 44 / 7 | `MarketPlace.java`, `http/HttpService.java`, `http/restdsl/*` |
| `anymarket-sdk-order` | 79 / 34 | `OrderService`, `OrderPackageService`, `OrderReservationService`, `OrderReturnService` |
| `anymarket-sdk-product` | 60 / 6 | `ProductService`, `SkuService`, `SkuMarketPlaceService`, `ImageService`, `TransmissionService` |
| `anymarket-sdk-template` | 10 / 1 | `AbstractTemplateService`, `TitleTemplateService`, `ImageTemplateService` |
| `anymarket-sdk-stock` | 9 / 1 | `StockService` |
| `anymarket-sdk-freight` | 8 / 2 | `FreightService` |
| `anymarket-sdk-categories` | 6 / 1 | `CategoryService` |
| `anymarket-sdk-callback` | 6 / 1 | `CallbackService` |
| `anymarket-sdk-parameter` | 6 / 0 | `ParameterValueService`, `ParameterXmlNfeImpoterService` |
| `anymarket-sdk-monitor` | 4 / 1 | `MonitorService` |
| `anymarket-sdk-printtag` | 4 / 0 | `PrintTagService` (pacote `sdk.order`) |
| `anymarket-sdk-question` | 4 / 2 | `QuestionService`, `AnswerService` |
| `anymarket-sdk-variation` | 4 / 1 | `VariationService` |
| `anymarket-sdk-brand` | 3 / 1 | `BrandService` |
| `anymarket-sdk-marketplaces` | 3 / 1 | `MarketPlacesService` |
| `anymarket-sdk-profile` | 3 / 1 | `SellerProfileService` |
| `anymarket-sdk-automatic-message` | 2 / 1 | `AutomaticMessageService` |
| `anymarket-sdk-campaign` | 2 / 1 | `CampaignService` |
| `anymarket-sdk-fileimport` | 2 / 0 | `FileImportService` (pacote `br.com.anymarket.fileimport`) |
| `anymarket-sdk-delegator` | 1 / 1 | `DelegatorService` |
| `anymarket-sdk-all` | 0 / 0 | `pom.xml` (assembly) |

## Onde as coisas moram

**Novo marketplace (canal):** `anymarket-sdk-common/src/main/java/br/com/anymarket/sdk/MarketPlace.java` (+ teste em `anymarket-sdk-common/src/test/java/br/com/anymarket/sdk/MarketPlaceTest.java`).

**Novo endpoint de um recurso:**
- Chamada HTTP: `anymarket-sdk-<recurso>/.../<Recurso>Service.java`
- Payload: `anymarket-sdk-<recurso>/.../dto/`
- Query params: `anymarket-sdk-<recurso>/.../filters/`

**Configuração (endpoints/headers):** `anymarket-sdk-common/.../SDKConstants.java`, `.../http/headers/`.

## Diretórios Especiais

**`.specs/`:** mapa spec-driven exigido pelo job `spec_validation` do pipeline de MR.
**`.gitlab/CODEOWNERS`:** donos do código para aprovação de MR.
