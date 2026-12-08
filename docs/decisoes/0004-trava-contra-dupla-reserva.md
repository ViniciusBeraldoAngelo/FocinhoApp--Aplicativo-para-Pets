# ADR-0004: Trava contra dupla reserva no banco de dados

- **Status:** aceita
- **Data:** 2026-12-08
- **Requisitos relacionados:** RN06, RN02, RN05, RF03, RF04

> Rascunho inicial. Reescreva com as suas palavras antes de considerar final.

## Contexto

Consultar a disponibilidade não reserva nada (ADR-0003). Entre o tutor ver "9h livre" e confirmar, outro tutor pode confirmar o mesmo horário. Se as duas confirmações chegarem quase juntas, as duas passam pela checagem da aplicação antes de qualquer uma gravar, e o resultado é dupla reserva, o erro que o critério de sucesso da v1 proíbe.

## Decisão

Duas camadas:

1. **Aplicação:** só aceita um horário que a `CalculadoraDeDisponibilidade` oferece no momento do pedido. Pega a grande maioria dos casos com uma mensagem clara (422).
2. **Banco:** uma *exclusion constraint* do PostgreSQL impede que o mesmo profissional tenha dois períodos ativos sobrepostos:

```sql
exclude using gist (
    profissional_id with =,
    tstzrange(bloqueio_inicio, bloqueio_fim, '[)') with &&
) where (status <> 'CANCELADO')
```

Quando duas transações tentam gravar ao mesmo tempo, o banco faz a segunda esperar a primeira e depois a recusa. A aplicação traduz essa recusa em 409 ("esse horário acabou de ser reservado").

**Deslocamento do tosador móvel (RN05):** cada agendamento bloqueia metade do deslocamento antes e depois do atendimento (`bloqueio_inicio`, `bloqueio_fim`). Dois bloqueios só se sobrepõem se o intervalo entre os atendimentos for menor que o deslocamento inteiro, então o banco garante também essa regra.

## Alternativas consideradas

| Alternativa | Prós | Contras |
| --- | --- | --- |
| **Exclusion constraint (escolhida)** | Garantia no banco, impossível de contornar; sem filas nem locks manuais | Específico do PostgreSQL; precisa da extensão `btree_gist` |
| Só checagem na aplicação | Simples | Falha justamente no caso concorrente |
| `SELECT ... FOR UPDATE` na agenda do profissional | Funciona em qualquer banco | Precisa travar algo que ainda não existe (o horário livre); fácil de esquecer em um caminho novo |
| Tabela de horários com chave única | Garantia simples | Volta o problema da tabela pré-gerada (ADR-0003) e não lida bem com durações diferentes |

## Consequências

- `AgendamentoTest` cobre as duas camadas: grava direto no repositório para provar a trava do banco, e dispara duas confirmações em threads paralelas para provar que só uma reserva sobrevive.
- Se a loja mudar o deslocamento, os agendamentos antigos mantêm o bloqueio com que foram criados. A aplicação usa a configuração nova e, se divergir, o banco ainda impede sobreposição real.
- Remarcar atualiza o mesmo registro: a trava compara só com os outros agendamentos, então mudar 9h para 9h30 (sobrepondo o próprio horário antigo) funciona.
