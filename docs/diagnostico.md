# Diagnóstico do ServiceHub para o checkpoint final

Diagnóstico de 02/12/2026, comparando a entrega inicial (`4aafc09`) ao Mapa de Construção v1.2 e à bancada oficial. A orientação mais recente substitui a apresentação pelo PDF da bancada, com entrega em 08/12/2026 e valor de 25 pontos, conforme a mensagem fornecida pela aluna.

## Estado encontrado

A API tinha CRUD em `/api/servicos`, cadastro público sempre CLIENT, JWT, BCrypt, DTOs, GraphQL e 27 testes com H2. Não existiam vínculo de prestador, ordens, avaliações, migrações Flyway, Compose, ProblemDetail, correlação ou métricas. O workflow só rodava Maven.

## Evolução implementada

| Critério | Implementação | Evidência |
|---|---|---|
| Contrato `/api/v1` | `v1/HubController`, DTOs com campos em inglês, Location e paginação limitada | Bancada: 15 de 15; `ContractV1IntegrationTest` |
| Schema PostgreSQL | V1 preserva tabelas legadas; V2 cria as quatro tabelas do Mapa com CHECKs e FKs RESTRICT | Flyway executado no Compose e nos testes; Hibernate em validate |
| Identidade e autorização | Cadastro CLIENT/PROVIDER, ADMIN inicial por configuração, vínculo do token e BOLA | RN01–RN05 e RN13; bancada 13 e 14 |
| Ordens e avaliações | Snapshot do preço, transições válidas, avaliação única após conclusão | RN06–RN09; 25 combinações da máquina de estados; bancada 7–12 e 15 |
| Exclusão lógica | Bloqueio com ordens ativas; desativação de ofertas e invalidação de token | RN10–RN12 |
| Erros | ProblemDetail e URNs do Mapa, timestamp e instance | Integração e bancada 13–15 |
| Operação | Dockerfile multi-stage, Compose com healthchecks, volume e segredos persistidos | Stack saudável e reinício preservando dados |
| Observabilidade | RequestIdFilter, ECS no perfil prod, Actuator e Prometheus restritos a ADMIN | `corsRequestIdEMetricasProtegidas` |
| Testes | Mockito, MockMvc, PostgreSQL 16 via Testcontainers, JaCoCo | `mvnw clean verify`, 69 testes na verificação final |
| CI | Build/testes, artefatos e smoke test do Compose, imagem com SHA | Workflow preparado; execução no GitHub depende do envio |
| Processo | README, .env.example, diagnóstico e três ADRs | Arquivos deste repositório |

## Compatibilidade e dados anteriores

A evolução é aditiva. As tabelas `usuarios` e `servicos` e as rotas anteriores continuam presentes; o contrato final usa `users`, `services`, `service_requests` e `reviews`. Os dados antigos não são apagados nem convertidos automaticamente: não existe vínculo confiável de prestador nas ofertas legadas. A migração desse histórico exigiria identificação explícita dos donos.

O Compose cria seu próprio PostgreSQL, sem usar o banco local da etapa anterior. Para adotar um banco legado sem histórico Flyway, primeiro faça backup e compare o schema com V1; qualquer baseline exige revisão manual. Não habilitamos baseline automático nem clean em produção.

## Pendências de entrega externa

O PDF é o arquivo original gerado pela bancada e deve ser enviado ao AVA sem edição. As alterações são registradas em commits locais e marcadas como `etapa-final`. O envio ao GitHub e a confirmação do CI remoto precisam corresponder à versão final revisada. Não se deve considerar o histórico remoto atualizado apenas porque a execução local passou.

## Fontes

- [Mapa de Construção v1.2](https://github.com/eduwinner/servicehub-api/blob/main/docs/alunos/mapa.html).
- [Guia da bancada](https://github.com/eduwinner/servicehub-api/blob/main/docs/alunos/bancada.md).
- Referência consultada no commit `953e007a05f3f3827533ed728abefe1da799c0b3` do repositório do professor.
- Slides fornecidos: Aula 14 (CI/CD, deploy e versionamento), Aula 15 (governança e observabilidade), Aula 16 (checkpoint final), revisão das semanas 14–18.

O schema SQL e a bancada são materiais do professor. A bancada foi executada sem alterações nos arquivos originais; uma configuração separada apenas mudou a porta do servidor de 5173 para 5174 porque a primeira estava ocupada.
