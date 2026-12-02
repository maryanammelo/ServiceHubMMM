# Verificação da entrega em 2 de dezembro de 2026

Aluna: Maryana Machado Melo.

## Bancada oficial

Resultado: **15 de 15 aprovados · contrato atendido**. O PDF foi gerado pelo teste original `frontend/e2e/ciclo-completo.spec.mjs` com Chromium/Playwright, sem alterações no teste, no app ou no relatório PDF. A configuração local separada usou a porta 5174 porque 5173 estava ocupada por outro projeto. A API permaneceu em localhost:8090.

Referência da bancada: `eduwinner/servicehub-api`, commit `953e007a05f3f3827533ed728abefe1da799c0b3`.

Arquivo: `relatorio-bancada.pdf`.

SHA-256 do arquivo original: `22d97b9cc0f783e89a323af2dd36a263cb0a075ed899fd1070b4937861638e4a`.

A inspeção confirmou duas páginas, nome da aluna, repositório correto e os 15 resultados aprovados. `bancada-resumo.json` é somente um resumo derivado para consulta; o arquivo a enviar ao AVA é o PDF original.

## Testes automatizados

Comando: `mvnw.cmd clean verify`, Java 21, PostgreSQL 16 via Testcontainers, migrações Flyway e Hibernate validate.

Resultado final: **69 testes, 0 falhas, 0 erros, 0 ignorados; BUILD SUCCESS**. Os resumos Surefire estão em `testes/` e a síntese do build está em `build-resumo.txt`.

Cobertura medida pelo JaCoCo: BRANCH: 140/232 (60.3%), LINE: 395/434 (91.0%). O relatório HTML completo é gerado em `servicehub-api/target/site/jacoco/index.html`.

## Operação

O Compose principal ficou saudável na porta 8090. Após `docker compose down` sem remoção de volume e novo `up`, a consulta às quatro tabelas conservou os mesmos números: 3 usuários, 1 serviço, 1 ordem e 1 avaliação naquela conferência. As execuções posteriores da bancada acrescentam novos registros.

Um segundo projeto Compose isolado, com volumes novos e porta 8092, também respondeu `status: OK` e criou exatamente um ADMIN no primeiro startup, sem .env ou configuração manual. Depois da verificação, os containers desse projeto isolado foram encerrados.

## Entrega externa

Os resultados acima são locais. A publicação dos commits e da tag `etapa-final`, a confirmação do workflow no GitHub e o envio do PDF no AVA são etapas externas distintas. Não há evidência fabricada de CI remoto ou deploy público.
