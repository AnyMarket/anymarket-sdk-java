# Infraestrutura de Testes

**Analisado em:** 2026-11-21

## Frameworks

**Unit:** JUnit 4.12 + Mockito 4.11.0 (`mockito-inline` em `anymarket-sdk-order` para `mockStatic`)
**Integração / E2E:** não há
**Cobertura:** JaCoCo 0.8.14, enviada ao Sonar no CI

## Organização

**Localização:** `anymarket-sdk-*/src/test/java/`, espelhando o pacote da classe testada.
**Nomenclatura:** `<Classe>Test.java`; métodos em `snake_case` com prefixo `should_` (ex.: `should_put_only_the_items_to_cancel_on_the_order_endpoint`, `should_write_value_as_json`).
**Volume:** 64 classes de teste para 261 classes de produção; `anymarket-sdk-order` concentra 35.

## Padrões

### Unitários de service

**Abordagem:** mock estático de `AnyMarketRestDSL` com `Mockito.mockStatic`, mock da cadeia `RestRequestWithBody`/`RestGetRequest` e verificação de URL, `routeParam`, headers e corpo serializado. Exemplo: `anymarket-sdk-order/src/test/java/br/com/anymarket/sdk/order/OrderServicePartialCancellationTest.java`, `OrderPackageServiceTest.java`.

### Unitários de infraestrutura e DTO

**Abordagem:** instanciam a classe real e checam serialização/deserialização Jackson. Exemplos: `anymarket-sdk-common/src/test/.../http/HttpServiceTest.java`, `serializer/SDKDateDeserializerTest.java`, `anymarket-sdk-order/src/test/.../dto/`.

## Execução

**Comandos:**
- Tudo: `mvn test`
- Um módulo: `mvn test -pl anymarket-sdk-order`
- Uma classe: `mvn test -pl anymarket-sdk-order -Dtest=OrderServicePartialCancellationTest`

**Configuração:** sem arquivo de teste dedicado; Java 11 obrigatório (`<release>11</release>`).

## Metas de Cobertura

**Atual:** não medida localmente; o Sonar do CI calcula por MR.
**Objetivo / Aplicação:** quality gate do Sonar (`MR_SONAR_ENABLED: "true"` em `.gitlab-ci.yml`).

## Matriz de Cobertura de Testes

| Camada de Código | Tipo de Teste Requerido | Padrão de Localização | Comando |
| --- | --- | --- | --- |
| `*Service` | unit (mockStatic do DSL) | `src/test/java/.../<recurso>/*ServiceTest.java` | `mvn test -pl <módulo>` |
| DTO / serializer | unit | `src/test/java/.../dto/`, `.../serializer/` | `mvn test -pl <módulo>` |
| HTTP comum | unit | `anymarket-sdk-common/src/test/java/.../http/` | `mvn test -pl anymarket-sdk-common` |
| chamada real à API | none | — | — |

## Avaliação de Paralelismo

| Tipo de Teste | Paralelizável? | Modelo de Isolamento | Evidência |
| --- | --- | --- | --- |
| Unit com `mockStatic` | Sim, por classe | mock estático com escopo `try-with-resources` por teste | `OrderServicePartialCancellationTest.java` |
| Unit de DTO | Sim | sem estado compartilhado | `HttpServiceTest.java` |

## Comandos de Gate

| Nível | Quando usar | Comando |
| --- | --- | --- |
| Quick | Após tasks apenas com unit | `mvn test -pl <módulo alterado>` |
| Full | Antes do MR | `mvn test` |
| Build | Após conclusão de fase | `mvn clean install` |
