# Infraestrutura de Testes

**Analisado em:** 2026-11-26

## Frameworks

**Unit:** JUnit 4.12 + Mockito 4.11.0 (`mockito-core`, `mockito-inline` para `mockStatic`) — versões no `pom.xml` raiz
**Integração/E2E:** nenhum
**Cobertura:** JaCoCo 0.8.14 (`target/site/jacoco/jacoco.xml`), enviada ao SonarQube

## Organização

**Localização:** `anymarket-sdk-<modulo>/src/test/java/...`, mesmo pacote da classe testada
**Nomenclatura:** `<Classe>Test.java`; métodos `should_<resultado>_when_<condição>` em snake_case
Exemplos: `OrderServiceTest.should_get_order_success`, `MarketPlaceTest.should_return_null_when_name_is_blank_or_null`
**Estrutura:** `@Before setUp()` instancia o service com endpoint fixo `http://hom-api.anymarket.com.br/v2` e origem `"ORIGIN"`.

## Padrões

### Unitários — services no estilo DSL

**Abordagem:** `Mockito.mockStatic(AnyMarketRestDSL.class)` em try-with-resources; `RestGetRequest`/`RestRequestWithBody` mockados com encadeamento (`when(mockGet.headers(any())).thenReturn(mockGet)`), `Response.to(...)` mockado.
**Exemplo:** `anymarket-sdk-order/src/test/java/br/com/anymarket/sdk/order/OrderServiceTest.java`

### Unitários — services que estendem `HttpService`

**Abordagem:** subclasse `*ServiceFake` + `spy(...)`, com `doReturn(...).when(service).post(...)` / `execute(any(BaseRequest.class))`.
**Exemplo:** `anymarket-sdk-brand/src/test/java/br/com/anymarket/sdk/brand/BrandServiceTest.java`

### Unitários — common

**Abordagem:** testes puros de enum/utilitário sem mock.
**Exemplo:** `anymarket-sdk-common/src/test/java/br/com/anymarket/sdk/MarketPlaceTest.java` (`fromName`, `nameContaining`, `getQueueName`, presença de constantes em `values()`), `util/SanitizerTest.java`, `serializer/SDKDateDeserializerTest.java`.

Nenhum teste faz I/O de rede real.

## Execução

**Comandos:**
- `mvn test` — todos os módulos
- `mvn -pl anymarket-sdk-common -am test` — um módulo e dependências
- CI: goal `clean source:jar install deploy` (`MAVEN_BUILD_IMAGE_GOAL` no `.gitlab-ci.yml`) no job `build_project` do MR

**Configuração:** surefire padrão do Maven (sem configuração explícita no `pom.xml`).

## Metas de Cobertura

**Atual:** não mensurada neste mapeamento (relatório JaCoCo gerado no CI/Sonar).
**Aplicação:** quality gate do SonarQube no job `sonar_scan` do MR.

## Matriz de Cobertura de Testes

| Camada de Código | Tipo de Teste Requerido | Padrão de Localização | Comando |
| --- | --- | --- | --- |
| `*Service` (DSL) | unit (mockStatic) | `anymarket-sdk-*/src/test/java/**/*ServiceTest.java` | `mvn -pl <modulo> -am test` |
| `*Service` (HttpService) | unit (spy/Fake) | idem | idem |
| Enum `MarketPlace` / utilitários common | unit | `anymarket-sdk-common/src/test/java/**` | `mvn -pl anymarket-sdk-common test` |
| DTOs | unit pontual (só `order`) | `anymarket-sdk-order/src/test/java/**/dto/` | `mvn -pl anymarket-sdk-order -am test` |
| `fileimport`, `parameter`, `printtag` | none | — | — |

## Avaliação de Paralelismo

| Tipo de Teste | Paralelizável? | Modelo de Isolamento | Evidência |
| --- | --- | --- | --- |
| Unit com `mockStatic` | Sim (por módulo) | mock estático escopado ao thread no try-with-resources | `OrderServiceTest.java` |
| Unit com spy | Sim | instância nova por `@Before` | `BrandServiceTest.java` |

## Comandos de Gate

| Nível | Quando usar | Comando |
| --- | --- | --- |
| Quick | Após tasks apenas com unit | `mvn -pl <modulo> -am test` |
| Full | Após mudança em `common` | `mvn test` |
| Build | Após conclusão de fase | `mvn clean install` |
