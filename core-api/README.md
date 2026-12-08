# core-api

Núcleo do FocinhoApp em Java 21 + Spring Boot 4. É a fonte da verdade da agenda: lojas, profissionais, serviços, funcionamento, tutores, pets, disponibilidade e agendamentos.

## Rodando

Com Docker, na raiz do repositório:

```bash
docker compose up -d --build
```

A API sobe em `http://localhost:8080`. Para rodar os testes (precisa de Docker para o Testcontainers e de Maven 3.9+):

```bash
cd core-api
mvn verify
```

## Organização

Um pacote por assunto do domínio, cada um com entidade, repositório, serviço, controller e os formatos da API (`*Api.java`):

```
br.com.focinho.core
├── comum          erros, telefone, porte
├── loja           lojas e configurações (RF15)
├── profissional   quem atende (RF10)
├── servico        serviços com preço e duração por porte (RF08, RN01)
├── funcionamento  grade semanal, pausas e folgas (RF09, RN08)
├── tutor          tutores e pets (RF06)
└── agenda         disponibilidade e agendamentos (RF02-RF05, RF07, RF12, RN01-RN07)
```

## Endpoints

| Método | Caminho | O que faz |
| --- | --- | --- |
| POST | `/api/admin/lojas` | Cria uma loja |
| GET | `/api/admin/lojas` | Lista as lojas |
| GET | `/api/lojas/{lojaId}` | Dados e configurações da loja |
| PUT | `/api/lojas/{lojaId}/configuracoes` | Atualiza antecedência, janela, prazo de cancelamento, deslocamento e nome do atendente |
| POST, GET | `/api/lojas/{lojaId}/profissionais` | Cadastra e lista profissionais (`?apenasAtivos=true`) |
| PUT | `/api/lojas/{lojaId}/profissionais/{id}` | Renomeia, ativa ou desativa |
| POST, GET | `/api/lojas/{lojaId}/servicos` | Cadastra e lista serviços (`?apenasAtivos=true`) |
| GET, PUT | `/api/lojas/{lojaId}/servicos/{id}` | Consulta e atualiza um serviço |
| PUT, GET | `/api/lojas/{lojaId}/funcionamento` | Define e consulta a grade semanal com pausas |
| POST, GET | `/api/lojas/{lojaId}/folgas` | Cadastra e lista folgas futuras |
| DELETE | `/api/lojas/{lojaId}/folgas/{id}` | Remove uma folga |
| POST, GET | `/api/lojas/{lojaId}/tutores` | Cadastra e lista tutores (`?telefone=` busca um) |
| GET | `/api/lojas/{lojaId}/tutores/{id}` | Consulta um tutor |
| POST, GET | `/api/lojas/{lojaId}/tutores/{id}/pets` | Cadastra e lista pets do tutor |
| GET | `/api/lojas/{lojaId}/disponibilidade?servicoId=&porte=&data=` | Horários livres do dia, com preço e duração; opcional `profissionalId` |
| POST | `/api/lojas/{lojaId}/agendamentos` | Agenda em um horário oferecido pela disponibilidade (409 se alguém reservou antes) |
| GET | `/api/lojas/{lojaId}/agendamentos?data=` | Agenda do dia, inclusive cancelados (opcional `profissionalId`) |
| GET | `/api/lojas/{lojaId}/agendamentos?tutorId=` | Próximos agendamentos ativos do tutor |
| GET | `/api/lojas/{lojaId}/agendamentos/{id}` | Consulta um agendamento |
| PUT | `/api/lojas/{lojaId}/agendamentos/{id}/horario` | Remarca; com `tutorId`, só se o agendamento for desse tutor |
| POST | `/api/lojas/{lojaId}/agendamentos/{id}/cancelamento` | Cancela; `cancelamentoTardio` indica que o dono deve ser avisado |

Erros seguem o padrão Problem Details (RFC 9457), com mensagem em português dizendo o que corrigir: 400 para dados inválidos (com `campos`), 404 para recurso inexistente ou de outra loja, 409 quando outra operação chegou antes, 422 para regra de negócio.

## Decisões de modelagem

- **Isolamento por loja:** toda tabela tem `loja_id` e toda consulta filtra por ele ([ADR-0002](../docs/decisoes/0002-isolamento-por-loja.md)).
- **Dinheiro em centavos** (`precoCentavos`, inteiro), para não ter erro de arredondamento.
- **Telefone em E.164** (`+5562999990000`), o mesmo formato que o WhatsApp entrega, para o agente reconhecer o tutor.
- **Disponibilidade calculada na hora** por uma função pura, no fuso da loja ([ADR-0003](../docs/decisoes/0003-disponibilidade-calculada-na-hora.md)).
- **Trava contra dupla reserva no banco** com uma exclusion constraint do PostgreSQL, que também garante o deslocamento do tosador móvel ([ADR-0004](../docs/decisoes/0004-trava-contra-dupla-reserva.md)).
- **"Agora" injetado** por um `Clock`, para as regras que dependem de horário serem testáveis.
- **Banco versionado com Flyway** e `ddl-auto: validate`: o Hibernate só confere o esquema, nunca o altera.
