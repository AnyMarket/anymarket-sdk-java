# Concerns da Base de Código

**Data da análise:** 2026-11-26

## Áreas Frágeis

**Enum `MarketPlace` (catálogo compartilhado de canais):**

- Arquivos: `anymarket-sdk-common/src/main/java/br/com/anymarket/sdk/MarketPlace.java`, `create-marketplace.xml`
- Por que é frágil: ~247 constantes consumidas por todos os serviços via `anymarket-sdk-all`; o nome da constante vira rota (`/orders/{marketplace}/...` em `OrderService`) e nome de fila (`getQueueName()`), e os valores aparecem na doc pública dos consumidores (`AGENTS.md`).
- Falhas comuns: renomear/remover constante quebra consumidores e o docs-sync; regex do Ant (`;(\s*)private String name`) depende do layout exato do fim do enum.
- Modificação segura: só **acrescentar** no fim da lista; nunca renomear/remover sem alinhar com os consumidores e com o time de `anymarket/docs`.
- Cobertura: `MarketPlaceTest.java` cobre `fromName`, `nameContaining`, `getQueueName`.

**Mapeamento de erro HTTP duplicado e divergente:**

- Arquivos: `anymarket-sdk-common/.../http/HttpService.java`, `.../http/restdsl/RestGetRequest.java`
- Por que é frágil: `HttpService` trata 403 como `UnauthorizedException`, 502/503/505 como "serviço indisponível" e propaga `resources`; `RestGetRequest` trata qualquer ≥500 como `HttpServerException`, só 401 como não autorizado (403 vira `HttpClientException`) e descarta `resources`. Falha de conexão: `HttpService` → `HttpServerException(500)`, DSL → `RuntimeException`.
- Impacto: o mesmo erro da API gera exceção diferente conforme o service usado.
- Correção: extrair um único tradutor de erro em `common` e usá-lo nos dois caminhos.

## Tech Debt

**Logs com `System.out.println`:**

- Arquivos: `HttpService.checkGenericErrorToThrowGenericException`, `RestGetRequest.checkGenericErrorToThrowGenericException` (7 ocorrências de `System.out.println`/`printStackTrace` em `src/main`)
- Impacto: erro de parse do corpo de erro some do log estruturado dos consumidores.
- Correção: usar slf4j (já é dependência).

**Arquivos órfãos na raiz:**

- Arquivos: `createmarketplace.xml` (marketplace fixo "Steck"), `pom.pom.bak`, `.pom.xml.swp`, `.travis.yml` (oraclejdk8), `README.md` dizendo que o repositório não é mantido
- Impacto: confunde quem procura o script de geração correto (`create-marketplace.xml`).
- Correção: remover os órfãos e atualizar o README.

**Pacotes fora do padrão:**

- Arquivos: `anymarket-sdk-fileimport` (`br.com.anymarket.fileimport`), `anymarket-sdk-printtag` (`br.com.anymarket.sdk.order`)
- Impacto: colisão de pacote entre `printtag` e `order`; descoberta difícil.
- Correção: alinhar em release major (quebra de API para consumidores).

## Dependências em Risco

**Unirest 1.4.7:**

- Risco: biblioteca descontinuada; fixada por comentário no `pom.xml` ("Nao atualizar para 1.4.8").
- Impacto: todo transporte HTTP da lib depende dela.
- Plano de migração: encapsular atrás de `HttpService`/DSL (já é o ponto único) e migrar para cliente mantido.

**Guava 18.0 / commons-lang3 3.4 / slf4j 1.7.2:**

- Risco: versões antigas; verificar advisories no `security_gate`/dependency scanning.
- Plano: atualizar via `dependencyManagement` do pom raiz.

**Versão de Jackson ambígua:**

- Risco: propriedade `jackson.version` 2.6.2 convive com `jackson-bom` 2.17.0 importado no mesmo `dependencyManagement`.
- Correção: remover a propriedade e o `jackson-databind` explícito, deixando só o BOM.

## Lacunas de Cobertura de Testes

**Módulos sem teste:**

- O que não é testado: `anymarket-sdk-fileimport`, `anymarket-sdk-parameter`, `anymarket-sdk-printtag`
- Risco: regressão em chamadas de upload de arquivo, parâmetros/NF-e e etiquetas passa despercebida.
- Prioridade: Média
- Dificuldade de testar: baixa — seguir o padrão `mockStatic`/spy de `OrderServiceTest`/`BrandServiceTest`.

**Sem testes de integração:**

- O que não é testado: contrato real com a API v2 (serialização ponta a ponta).
- Risco: mudança de payload na API só é detectada pelos consumidores.
- Prioridade: Baixa
- Dificuldade: exige mock de servidor HTTP (ex.: WireMock).

---

_Auditoria de concerns: 2026-11-26_
_Atualize conforme issues forem resolvidas ou novas forem descobertas_
