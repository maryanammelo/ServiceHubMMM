# ADR 0001 Preservar o legado e acrescentar o contrato v1

Status: aceito em 02/12/2026.

## Contexto

A entrega anterior tinha serviços sem dono e tabelas e DTOs em português. O Mapa exige quatro entidades relacionadas e um contrato público em inglês. Apagar tudo perderia dados; renomear automaticamente exigiria inventar donos de serviços.

## Decisão

Acrescentamos o contrato `/api/v1` e suas tabelas por migrações Flyway, mantendo o CRUD anterior para compatibilidade. Os tokens identificam a versão e os usuários v1 são conferidos no banco. Tokens do cadastro antigo não autenticam rotas v1.

## Consequências

Os dados anteriores permanecem disponíveis e os testes antigos continuam válidos. O custo é manter dois contratos e dois cadastros durante a transição. A importação do histórico só poderá ocorrer com um mapeamento explícito de prestadores. O próximo passo de retirada do legado exige prazo e documentação, seguindo a política de depreciação do README.

Evidência: V1/V2, `HubController`, `JwtAuthenticationFilter`, testes anteriores e `ContractV1IntegrationTest`.
