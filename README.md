# FocinhoApp 🐾

Atendente virtual com IA que agenda banho e tosa pelo WhatsApp — para pet shops de bairro e tosadores móveis.

O tutor conversa com o agente, que consulta horários reais, agenda, remarca e cancela. O dono acompanha tudo num painel simples, sem precisar ficar respondendo mensagem.

> **Status:** em desenvolvimento (v1). Projeto de portfólio, desenhado para virar SaaS: cada loja é isolada desde o primeiro dia.

## Arquitetura

```mermaid
flowchart LR
    T[Tutor<br/>WhatsApp / chat web] --> A[agent-service<br/>Python + FastAPI + LLM]
    A -- ferramentas<br/>REST --> C[core-api<br/>Java 21 + Spring Boot]
    D[Dono / tosador<br/>painel web] --> C
    C --> DB[(PostgreSQL)]
```

- **core-api** é a fonte da verdade: regras de agenda, disponibilidade e trava contra dupla reserva.
- **agent-service** conversa com o tutor e só age através de ferramentas da core-api. O agente nunca inventa horário ou preço.

## Stack

| Camada | Tecnologia |
| --- | --- |
| Núcleo | Java 21, Spring Boot 3, Spring Data JPA, Flyway |
| Agente | Python 3.12+, FastAPI, LLM com chamada de ferramentas |
| Banco | PostgreSQL 16 |
| Infra | Docker Compose, GitHub Actions, AWS |

## Como rodar

Pré-requisito: Docker. A API do núcleo sobe em `http://localhost:8080` ([endpoints](core-api/README.md#endpoints)).

```bash
cp .env.example .env
docker compose up -d --build
```

## Estrutura

```
core-api/        núcleo (Java / Spring Boot)
agent-service/   agente de IA (Python / FastAPI)
docs/            requisitos, decisões técnicas e convenções
```

## Documentação

- [Documento de requisitos](docs/requisitos.md) — requisitos funcionais, regras de negócio, agente, não funcionais e IHC
- [Decisões técnicas (ADRs)](docs/decisoes/)
- [Convenções do projeto](docs/convencoes.md)

## Roadmap da v1

| Bloco | Entrega | Status |
| --- | --- | --- |
| 1 | Estrutura do repositório, requisitos e docker-compose | ✅ |
| 2 | Domínio e banco: lojas, profissionais, serviços, tutores, pets | ✅ |
| 3 | Regra de disponibilidade | ✅ |
| 4 | Agendar, remarcar e cancelar, com trava contra dupla reserva | ✅ |
| 5 | Agente com ferramentas, em Python | ⏳ |
| 6 | Conversas de teste e logs do agente | ⏳ |
| 7 | Painel do dono | ⏳ |
| 8 | WhatsApp de teste, lembretes e passagem para humano | ⏳ |
| 9 | CI, limpeza de dados e deploy na AWS | ⏳ |
