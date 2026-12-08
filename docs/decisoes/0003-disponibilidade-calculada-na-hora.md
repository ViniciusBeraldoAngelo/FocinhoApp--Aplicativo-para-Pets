# ADR-0003: Disponibilidade calculada na hora, em fuso da loja

- **Status:** aceita
- **Data:** 2026-12-08
- **Requisitos relacionados:** RF02, RN01, RN02, RN03, RN05, RN08

> Rascunho inicial. Reescreva com as suas palavras antes de considerar final.

## Contexto

O agente precisa perguntar "quais horários tem na segunda para banho em cachorro pequeno?". A resposta depende de várias regras ao mesmo tempo: grade da semana, pausas, folgas, duração por porte, antecedência mínima, janela máxima, profissionais livres e, no tosador móvel, o deslocamento entre atendimentos. Qualquer mudança em uma delas precisa valer na próxima consulta.

## Decisão

1. **Calcular na hora, sem guardar horários livres.** O banco guarda só os fatos (grade, folgas, agendamentos). Os horários livres são derivados a cada consulta pela `CalculadoraDeDisponibilidade`.
2. **A calculadora é uma função pura.** Recebe tudo como parâmetro, inclusive o "agora", e não acessa banco nem relógio. O `DisponibilidadeService` busca os dados e entrega a ela.
3. **Instantes em UTC, cálculo no fuso da loja.** Agendamentos ficam como `timestamptz` (Instant). A grade ("abre às 8h") é hora local, então o cálculo acontece no fuso configurado na loja e o resultado sai com o deslocamento (`-03:00`).
4. **Horários de 30 em 30 minutos** a partir da abertura. Hipótese a validar com o tosador do piloto.

## Alternativas consideradas

| Alternativa | Prós | Contras |
| --- | --- | --- |
| **Calcular na hora (escolhida)** | Sempre coerente com as regras atuais; nada para sincronizar | Custo por consulta (pequeno: um dia, poucos profissionais) |
| Tabela de horários pré-gerados | Consulta trivial | Precisa regenerar a cada mudança de grade, folga ou duração; dados duplicados ficam inconsistentes |
| Guardar horários em hora local | Mais simples de ler no banco | Ambíguo se a loja mudar de fuso ou voltar o horário de verão |

## Consequências

- Cada regra é testada isoladamente na calculadora, com relógio fixo (`CalculadoraDeDisponibilidadeTest`).
- A resposta diz **por que** não há horário (`FOLGA`, `FECHADO`, `FORA_DA_JANELA`...), o que deixa o agente explicar e sugerir outra data (IHC09).
- A consulta de disponibilidade **não reserva** o horário. Entre consultar e confirmar, outro tutor pode marcar. Quem garante que não haverá dupla reserva é o agendamento, no bloco 4 (RN06).
