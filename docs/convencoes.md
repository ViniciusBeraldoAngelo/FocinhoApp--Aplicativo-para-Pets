# Convenções do projeto

## Branches

- `main` — versão estável. Só recebe código por pull request vindo de `develop`.
- `develop` — integração do trabalho em andamento. Cada bloco do roadmap entra aqui como um commit.

## Mensagens de commit

Seguimos [Conventional Commits](https://www.conventionalcommits.org/pt-br/), com os IDs dos requisitos entre colchetes no fim do título:

```
<tipo>(<escopo>): <descrição curta no imperativo> [<IDs>]
```

Exemplos:

```
feat(agenda): adiciona regra de disponibilidade [RN01 RN02 RN03 RF02]
test(agenda): cobre conflito entre dois tutores no mesmo horário [RN06]
docs: registra decisão sobre isolamento por loja [RNF02]
```

| Tipo | Quando usar |
| --- | --- |
| `feat` | Nova funcionalidade |
| `fix` | Correção de bug |
| `test` | Só testes |
| `docs` | Só documentação |
| `refactor` | Mudança interna sem alterar comportamento |
| `chore` | Configuração, build, dependências |
| `ci` | Pipeline do GitHub Actions |

Escopos: `core`, `agenda`, `agente`, `painel`, `whatsapp`, `infra`.

## Rastreabilidade

Todo requisito do [documento de requisitos](requisitos.md) tem um ID (RF, RN, RA, RNF, IHC). O ID aparece:

1. na issue do GitHub;
2. na mensagem do commit que o implementa;
3. no nome ou na descrição do teste que comprova o critério de aceite.

Assim dá para ir do requisito ao código e do código ao requisito com uma busca.

## Decisões técnicas

Toda decisão que alguém poderia perguntar "por que assim?" vira um ADR em [`docs/decisoes/`](decisoes/), no formato do [modelo](decisoes/0000-modelo.md).

## Idioma

- Código (classes, métodos, variáveis): português, para casar com o domínio do pet shop (`Agendamento`, `Porte`, `Tutor`).
- Documentação, commits e mensagens ao usuário: português.
