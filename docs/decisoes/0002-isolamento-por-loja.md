# ADR-0002: Isolamento por loja com coluna `loja_id`

- **Status:** aceita
- **Data:** 2026-12-08
- **Requisitos relacionados:** RNF02, RF15, RN07

> Rascunho inicial. Reescreva com as suas palavras antes de considerar final.

## Contexto

O FocinhoApp nasce como portfólio, mas foi pensado para virar SaaS: várias lojas no mesmo sistema. Uma loja nunca pode ver, nem por engano, o tutor, o pet ou a agenda de outra. Ao mesmo tempo, a v1 precisa ser simples de rodar e de explicar.

## Decisão

Banco único e esquema único. Toda tabela com dados de uma loja tem a coluna `loja_id`, com chave estrangeira para `loja`. A loja vem sempre na URL (`/api/lojas/{lojaId}/...`), e **todo método de repositório recebe o `lojaId`**: não existe busca "solta" por id, só `findByIdAndLojaId`.

Quando um id existe mas pertence a outra loja, a resposta é 404, igual a um id inexistente. Assim uma loja não descobre nem que aquele registro existe.

## Alternativas consideradas

| Alternativa | Prós | Contras |
| --- | --- | --- |
| **Coluna `loja_id` (escolhida)** | Simples, um banco, uma migração, fácil de testar | Depende de disciplina: esquecer o filtro em uma consulta vaza dados |
| Um esquema por loja | Isolamento forte | Migração roda N vezes; conexão muda por requisição; complexo para a v1 |
| Row Level Security do PostgreSQL | O banco garante o filtro mesmo se o código esquecer | Exige passar a loja para a sessão do banco a cada transação; mais difícil de depurar |

## Consequências

- O risco de "esquecer o filtro" é coberto por testes automatizados (`IsolamentoEntreLojasTest`), que tentam ler e gravar dados de outra loja.
- A URL ainda não é autenticada: qualquer um que saiba o `lojaId` acessa a loja. A autenticação por loja entra no bloco 7, junto com o painel.
- Row Level Security fica como evolução natural se o sistema virar SaaS de verdade.
