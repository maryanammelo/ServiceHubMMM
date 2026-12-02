# ADR 0002 PostgreSQL real e migrações no build

Status: aceito em 02/12/2026.

## Contexto

H2 não verifica fielmente as constraints e o SQL do PostgreSQL especificados no Mapa. A alternativa era manter um banco compartilhado para testes ou iniciar bancos descartáveis.

## Decisão

Usamos PostgreSQL 16 por Testcontainers nos testes de integração, executando as migrações Flyway e `ddl-auto=validate`. A máquina de estados também possui testes unitários das 25 combinações. O CI deve falhar se o Docker ou as migrações falharem; os testes não são ignorados silenciosamente.

## Consequências

O build valida o schema e as regras no mesmo tipo de banco do Compose. Exige Docker ativo, downloads iniciais e mais tempo que H2. Os testes unitários de serviço e os testes MVC isolados continuam rápidos. Nenhuma migração aplicada é alterada para corrigir falhas: a evolução posterior usa nova versão.

Evidência: `PostgresIntegrationSupport`, `RequestStatusTest`, integração RN01–RN13 e workflow.
