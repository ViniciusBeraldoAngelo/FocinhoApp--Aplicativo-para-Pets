# ADR-0001: Núcleo em Java e agente em Python, em serviços separados

- **Status:** aceita
- **Data:** 2026-12-08
- **Requisitos relacionados:** RA01, RA02, RN06, RNF02

> Rascunho inicial. Reescreva com as suas palavras antes de considerar final.

## Contexto

O sistema tem duas partes com naturezas diferentes. As regras de agenda precisam ser exatas, testáveis e transacionais: um erro vira dupla reserva. A conversa com o tutor é probabilística: depende de um modelo de linguagem, que pode errar ou inventar.

## Decisão

Separar em dois serviços. A **core-api** (Java 21 + Spring Boot) é a única dona das regras e dos dados. O **agent-service** (Python + FastAPI) conduz a conversa e só altera a agenda chamando endpoints da core-api.

## Alternativas consideradas

| Alternativa | Prós | Contras |
| --- | --- | --- |
| Tudo em Java (Spring AI) | Um serviço só, menos infraestrutura | Ecossistema de IA menor; menos exemplos e bibliotecas |
| Tudo em Python | Uma linguagem só | Perde o foco em Java/Spring, que é o perfil principal |
| **Dois serviços (escolhida)** | Regras isoladas do modelo; cada parte na linguagem em que é mais forte | Mais um serviço para subir e monitorar; contrato REST precisa ser mantido |

## Consequências

- O agente não consegue quebrar uma regra de negócio, porque não acessa o banco: no máximo, recebe um erro da API.
- O contrato da API (OpenAPI) vira peça central e precisa ser versionado.
- Subir o projeto exige Docker Compose com os dois serviços e o banco.
