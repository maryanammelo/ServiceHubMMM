# ADR 0003 Operação reproduzível e observabilidade protegida

Status: aceito em 02/12/2026.

## Contexto

A entrega precisa iniciar em um clone sem arquivo .env privado. Senhas fixas versionadas seriam reproduzíveis, mas exporiam os mesmos segredos em todas as cópias. A equipe também precisa diagnosticar erros sem registrar senhas ou tokens.

## Decisão

O Compose inicializa segredos aleatórios em um volume antes do PostgreSQL e da API. A aplicação usa variáveis/configuração de runtime, BCrypt, healthchecks e perfil prod com logs ECS. O filtro valida X-Request-Id, inclui-o no MDC e na resposta, e limpa o MDC em finally. O Actuator expõe somente health/info publicamente; métricas e Prometheus exigem ADMIN. Contadores de negócio são incrementados após commit, com tags de cardinalidade limitada.

## Consequências

O clone inicia sem passo manual nem segredo no Git, e o reinício preserva dados e chaves. O volume de segredos também precisa ser preservado e protegido. Em hospedagem compartilhada, os valores devem vir do gerenciador de segredos da plataforma. Não existe coleta automática por Prometheus/Grafana nesta entrega: o endpoint de exportação está pronto, mas o coletor precisará de autenticação. Uma implantação pública requer HTTPS e uma política operacional própria.

Evidência: Dockerfile, compose.yaml, scripts em docker, RequestIdFilter e teste de observabilidade.
