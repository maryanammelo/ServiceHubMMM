# ServiceHub MMM

API de contratação de serviços de Maryana Machado Melo. O contrato final segue o Mapa de Construção v1.2: prestador publica, cliente contrata, prestador aceita/inicia/conclui e cliente avalia. A bancada oficial aprovou os 15 passos em 02/12/2026.

## Executar com Docker

Com Docker Desktop aberto, na raiz do clone:

```powershell
docker compose up -d --build
```

Não é preciso criar banco, copiar .env ou configurar Java no computador. O primeiro build baixa Java/Maven e as imagens; pode demorar alguns minutos. A API só inicia após o PostgreSQL ficar saudável. Para aguardar explicitamente:

```powershell
docker compose up -d --build --wait --wait-timeout 240
docker compose ps
```

- [Informações da API](http://localhost:8090/api/v1/info): `status: OK`.
- [Saúde](http://localhost:8090/actuator/health): `status: UP`.
- [Swagger](http://localhost:8090/docs): grupo **v1** e botão **Authorize**.
- [Contrato OpenAPI v1](http://localhost:8090/api-docs/v1).

Para encerrar preservando os dados: `docker compose down`. Para voltar: `docker compose up -d`. Os volumes guardam os dados do PostgreSQL e os segredos gerados no primeiro uso. Não remova os volumes para repetir a bancada: ela cria usuários com emails novos.

## Bancada e PDF para o AVA

O [PDF original da execução](docs/entrega/relatorio-bancada.pdf) está pronto, identificado com **Maryana Machado Melo** e este repositório, com **15 de 15 aprovados**. Não foi editado. O prazo informado pelo professor é 08/12/2026.

Para repetir, siga o [guia oficial](https://github.com/eduwinner/servicehub-api/blob/main/docs/alunos/bancada.md). Em outra pasta, baixe o repositório do professor:

```powershell
git clone https://github.com/eduwinner/servicehub-api.git
cd servicehub-api/frontend
node serve.mjs
```

Abra `http://localhost:5173`, preencha nome, repositório e `http://localhost:8090`, execute o ciclo completo e clique em **Gerar PDF**. O modo manual não exige npm install. Se a porta 5173 estiver ocupada, a API também permite a origem local 5174:

```powershell
$env:PORT='5174'
node serve.mjs
```

Na conferência desta entrega foi usada a porta 5174. Os arquivos originais da bancada não foram alterados. A execução automatizada do próprio professor gerou o PDF com Chromium/Playwright. A origem extra é explícita: não há CORS com `*`.

O professor clona a tag **etapa-final**. O commit, a tag enviada, o CI verde e o PDF devem representar a mesma entrega. Os commits e a tag são preparados localmente. Para revisar e publicar no remoto:

```powershell
git log -3 --oneline
git show etapa-final --stat
git push origin HEAD
git push origin etapa-final
```

Revise o diff antes de executar. O repositório precisa estar público ou acessível ao usuário `eduwinner`. O envio ao AVA é feito pela aluna.

## Contrato e segurança

Todas as rotas da entrega final começam com `/api/v1`. Datas de negócio são ISO-8601 sem fuso, interpretadas no horário de Brasília. Valores monetários usam BigDecimal.

| Grupo | Endpoints principais |
|---|---|
| Autenticação | POST `/auth/register`, POST `/auth/login`, GET `/auth/me` |
| Usuários | GET `/users`, GET/PUT/DELETE `/users/{id}`, PATCH `/users/{id}/role`, PATCH `/users/{id}/active` |
| Serviços | GET/POST `/services`, GET/PUT/DELETE `/services/{id}` |
| Ordens | GET/POST `/service-requests`, GET `/service-requests/{id}`, PATCH `/service-requests/{id}/status` |
| Avaliações | POST `/service-requests/{id}/reviews`, GET `/services/{id}/reviews`, GET `/reviews/{id}` |
| Operação | GET `/info`, `/actuator/health` e `/actuator/prometheus` (Actuator fica fora do prefixo) |

No cadastro, role aceita somente CLIENT ou PROVIDER. ADMIN não pode ser solicitado publicamente. Só PROVIDER publica; o providerId vem do token. Só o dono ou ADMIN altera/desativa ofertas. Ordens são visíveis somente aos participantes ou ADMIN. O cliente pode cancelar PENDING/ACCEPTED; as demais transições válidas são realizadas pelo prestador ou ADMIN.

Cadastro e login de exemplo:

```json
{"fullName":"Pessoa Teste","email":"pessoa@exemplo.com","password":"Senha123","role":"PROVIDER"}
```

```json
{"email":"pessoa@exemplo.com","password":"Senha123"}
```

O login retorna `accessToken`, `tokenType: Bearer` e `expiresIn`. Cole somente o token em **Authorize** no Swagger. O JWT v1 usa HS256, sub, uid, roles, iat e exp; validade padrão de 24 horas. O usuário e o papel são conferidos no banco em cada requisição, e uma conta inativa recebe 401 mesmo com token não expirado.

Serviço:

```json
{"title":"Instalação elétrica residencial","description":"Tomadas e disjuntores","price":150.00,"category":"ELETRICA"}
```

Ordens nascem PENDING, copiam o preço e seguem PENDING → ACCEPTED → IN_PROGRESS → COMPLETED. PENDING e ACCEPTED também podem ser canceladas. Estados terminais não podem ser revertidos. Apenas quem contratou avalia uma ordem COMPLETED, uma vez. Exclusão de usuário/serviço é lógica e recusada quando há ordens ativas.

Listagens usam `{content, page}`, tamanho padrão 20 e máximo 100. A ordenação aceita somente campos permitidos por rota. Erros usam `application/problem+json`, URNs `urn:servicehub:problem:*`, status, detail, instance e timestamp. O campo `error` e o mapa `fields` também são mantidos para compatibilidade com os testes antigos.

## Configuração

O `.env.example` é opcional. Não há segredo fixo no repositório. O Compose gera senhas/chave aleatórias e conserva os arquivos em um volume; valores opcionais do .env são lidos na primeira criação, sem substituir arquivos existentes.

| Variável | Uso |
|---|---|
| API_PORT | Porta do host; padrão 8090 no Compose |
| CORS_ALLOWED_ORIGINS | Origens explícitas; Compose permite localhost:5173 e localhost:5174 |
| DB_PASS, JWT_SECRET | Opcionalmente definem segredos antes da primeira inicialização |
| SERVICEHUB_ADMIN_EMAIL | Email do ADMIN inicial; padrão local admin@servicehub.local |
| SERVICEHUB_ADMIN_PASSWORD | Senha inicial opcional; aleatória quando ausente no Compose |
| SERVICEHUB_JWT_EXPIRATION_MINUTES | Validade do token, em execução direta/PaaS |
| DB_URL, DB_USER, DB_PASS | Conexão PostgreSQL para execução direta/PaaS |
| SERVER_PORT ou PORT | Porta da aplicação fora do Compose |

A bancada não exige entrar como ADMIN. Para acessá-lo localmente, consulte a senha gerada no seu próprio terminal (não a publique):

```powershell
docker compose exec api cat /run/secrets/servicehub.admin.password
```

Faça login com `admin@servicehub.local` e essa senha. Alterar as variáveis de bootstrap não redefine contas já criadas. O banco do Compose não publica porta no host; o acesso administrativo pode ser feito com `docker compose exec postgres psql -U servicehub -d servicehub`.

Para hospedagem fora da máquina, forneça segredos próprios por configuração da plataforma, ative o perfil prod, configure o PostgreSQL gerenciado e use `/actuator/health` como healthcheck. A publicação em PaaS não foi realizada nesta execução.

## Testes e CI

Com Docker ativo e JDK 21 configurado, a partir de `servicehub-api`:

```powershell
.\mvnw.cmd clean verify
```

Os testes integram com PostgreSQL 16 via Testcontainers e rodam as migrações Flyway com Hibernate em validate. Não usam H2 e não são ignorados se Docker estiver indisponível. A suíte tem cobertura das regras RN01–RN13, incluindo BOLA, preço congelado, estados, desativação e avaliação única. O relatório JaCoCo fica em `servicehub-api/target/site/jacoco/index.html`.

O GitHub Actions roda a suíte, guarda relatórios, constrói uma imagem identificada pelo SHA e verifica a saúde do Compose. A execução remota só é comprovada quando o workflow do commit enviado estiver verde. O Dockerfile empacota sem repetir testes; o CI executa a suíte antes de construir a imagem.

## Observabilidade e governança

Toda resposta inclui X-Request-Id. Um valor recebido é aceito somente com 1 a 64 caracteres alfanuméricos, `_` ou `-`; caso contrário, é gerado UUID. O MDC é limpo em finally. Os logs prod usam ECS em JSON, sem corpo de login ou token.

Health e info são públicos; métricas e Prometheus exigem ADMIN. As métricas de negócio incluem `servicehub_services_publications_total` e `servicehub_service_requests_transitions_total{to="PENDING"}`. A tag `to` tem somente os cinco estados; IDs de usuário, email e requestId não viram tags. Os contadores são atualizados após commit. Não há coletor, dashboard, alertas automáticos, tracing distribuído ou limite de taxa nesta entrega.

Política de depreciação: uma alteração incompatível exige nova versão na URL, changelog e guia de migração. A versão antiga deve conviver por pelo menos 90 dias após o anúncio, ser marcada como deprecated no OpenAPI e emitir Deprecation (instante Unix no formato `@...`), Sunset e Link para o guia. Só será desligada após a data anunciada e a revisão do uso. Hoje não existe v2 nem data de retirada da v1; esses headers não são emitidos artificialmente.

As rotas antigas `/api/servicos`, `/api/auth`, `/api/usuarios` e o GraphQL permanecem como legado da primeira entrega, com cadastros e tabelas separados. Não substituem o contrato v1 nem compartilham automaticamente serviços ou usuários. O [relatório anterior](docs/RELATORIO-AULAS-8-10.md) é histórico. Consulte o [diagnóstico](docs/diagnostico.md) e as [decisões em docs/adr](docs/adr/).

## Limitações e fontes

| Limitação | Impacto e evolução |
|---|---|
| Contrato legado mantido | Duas estruturas durante a transição; importar dados requer identificar os donos antes de retirar o CRUD antigo |
| Sem limite de taxa | Login depende de proteção de infraestrutura em exposição pública; adicionar gateway/filtro com 429 |
| Sem alertas e coleta automática | Métricas estão disponíveis, mas alguém precisa coletá-las e observar os sinais |
| Sem deploy público validado | A evidência atual é local, em Docker; CI remoto e tag dependem de publicação |

O [Mapa](https://github.com/eduwinner/servicehub-api/blob/main/docs/alunos/mapa.html), o schema SQL e a [bancada](https://github.com/eduwinner/servicehub-api/blob/main/docs/alunos/bancada.md) são materiais do Prof. Eduardo Dias Pereira, referência consultada no commit `953e007a05f3f3827533ed728abefe1da799c0b3`. O domínio e o contrato desta evolução foram implementados com auxílio de IA e revisados por testes; a bancada não foi adaptada para aceitar respostas diferentes do Mapa.
