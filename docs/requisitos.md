# Documento de Requisitos — v1

Versão 1.0 · 08/12/2026 · Autor: Vinicius Beraldo Angelo

## 1. Visão e escopo

**Problema:** o dono do banho e tosa perde tempo e clientes respondendo WhatsApp para marcar horário. **Solução da v1:** um agente de IA que marca, remarca e cancela sozinho, sem erro de agenda, apoiado por um painel simples para o dono.

A v1 é um projeto de portfólio público, preparado para virar SaaS depois (isolamento por loja desde o início).

**Fora do escopo da v1:** pagamento ou Pix, nota fiscal, estoque e venda de produtos, prontuário veterinário, rota otimizada e app mobile nativo.

**Critério de sucesso:** num conjunto de 20 conversas de teste, o agente agenda corretamente em pelo menos 90% dos casos, nunca marca dois clientes no mesmo horário e nunca confirma um horário que não existe.

## 2. Partes interessadas

A loja pode ter vários profissionais atendendo ao mesmo tempo, cada um com um pet por vez; o tosador móvel tem um profissional só.

| Perfil | Quem é | Como usa | Necessidade principal |
| --- | --- | --- | --- |
| Tutor | Dono do pet, cliente da loja | Só conversa com o agente (WhatsApp) | Marcar rápido, sem esperar resposta |
| Dono ou atendente da loja | Gestor do banho e tosa | Painel web | Agenda cheia e sem conflito, sem ficar no WhatsApp |
| Tosador móvel | Dono e executor ao mesmo tempo | Painel no celular | Agenda que respeita o deslocamento e a área atendida |
| Administrador da plataforma | Mantenedor do sistema | Painel administrativo | Cadastrar lojas e acompanhar o comportamento do agente |

## 3. Requisitos funcionais (RF)

| ID | Requisito | Critério de aceite | Prioridade |
| --- | --- | --- | --- |
| RF01 | Tutor consulta serviços e preços pelo agente | O agente lista só os serviços ativos da loja, com o preço do porte do pet | Must |
| RF02 | Tutor consulta horários livres | Para serviço, porte e data informados, o agente oferece até 3 horários devolvidos pela API | Must |
| RF03 | Tutor agenda um atendimento | Após confirmação explícita do tutor, o agendamento é criado e aparece no painel | Must |
| RF04 | Tutor remarca um agendamento | O horário antigo fica livre e o novo fica reservado na mesma operação | Must |
| RF05 | Tutor cancela um agendamento | O horário volta a ficar livre; cancelamento tardio gera aviso ao dono (RN04) | Must |
| RF06 | Tutor novo é cadastrado pelo agente | O agente coleta nome, nome do pet, espécie, porte e observações; telefone vem do WhatsApp; raça é opcional | Must |
| RF07 | Tutor consulta os próprios agendamentos | O agente lista os agendamentos futuros daquele telefone, e só deles | Should |
| RF08 | Dono cadastra serviços | Cada serviço tem preço e duração por porte (pequeno, médio, grande, gigante) | Must |
| RF09 | Dono configura funcionamento | Horário por dia da semana, pausas e folgas; nenhum horário fora disso é oferecido | Must |
| RF10 | Dono cadastra profissionais | Cada profissional tem agenda própria e pode ser ativado ou desativado | Must |
| RF11 | Dono vê a agenda | Visão do dia e da semana, filtrável por profissional | Must |
| RF12 | Dono gerencia agendamentos manualmente | Cria, edita e cancela pelo painel, com as mesmas regras de conflito do agente | Must |
| RF13 | Lembrete automático | 24 horas antes, o tutor recebe mensagem e pode confirmar ou cancelar respondendo | Should |
| RF14 | Regras do tosador móvel | Endereço do tutor obrigatório, bairros atendidos e intervalo de deslocamento (RN05) | Should |
| RF15 | Administrador cadastra lojas | Cada loja nova nasce isolada, com seus próprios dados e configurações | Must |
| RF16 | Pacotes mensais | Pacote com número de sessões; cada atendimento consome uma | Could |
| RF17 | Relatórios simples | Atendimentos e faltas por período | Could |

## 4. Regras de negócio (RN)

Todos os valores numéricos abaixo são padrões configuráveis por loja.

| ID | Regra | Valor padrão |
| --- | --- | --- |
| RN01 | A duração do atendimento é definida por serviço e porte | Ex.: banho, porte pequeno = 60 min; banho e tosa, porte grande = 150 min |
| RN02 | Cada profissional atende um pet por vez; atendimentos do mesmo profissional não se sobrepõem | — |
| RN03 | Janela de agendamento | No mínimo 2 h de antecedência; no máximo 30 dias à frente |
| RN04 | Cancelamento | Livre até 12 h antes; depois disso o cancelamento é aceito e o dono é avisado |
| RN05 | Tosador móvel: deslocamento e área | Intervalo fixo de 30 min entre atendimentos; só bairros da lista da loja |
| RN06 | Concorrência: dois tutores pedem o mesmo horário | O primeiro a confirmar fica com o horário; o segundo recebe outra opção. O banco de dados impede dupla reserva |
| RN07 | Um tutor só vê e altera os próprios agendamentos | Identificado pelo telefone |
| RN08 | Só são oferecidos horários dentro do funcionamento, fora de pausas e folgas | — |

## 5. Requisitos do agente de IA (RA)

O agente nunca decide sozinho o que é verdade sobre a agenda: preços, horários e agendamentos vêm sempre da API do núcleo.

| ID | Requisito | Critério de aceite | Prioridade |
| --- | --- | --- | --- |
| RA01 | Ferramentas do agente | O agente só age por `listarServicos`, `consultarHorarios`, `agendar`, `remarcar`, `cancelar`, `listarAgendamentos` e `cadastrarTutorPet` | Must |
| RA02 | Nunca inventar dados | Todo preço ou horário citado aparece no retorno de uma ferramenta da mesma conversa | Must |
| RA03 | Confirmação antes de alterar | Antes de agendar, remarcar ou cancelar, o agente resume (serviço, pet, data, hora, preço) e espera um "sim" | Must |
| RA04 | Escopo restrito | Só fala de serviços da loja; recusa com educação assuntos fora disso e nunca dá conselho veterinário | Must |
| RA05 | Passagem para humano | Em reclamação, pedido fora do escopo, pedido de atendente ou 2 tentativas sem entender, avisa o dono e para de responder | Should |
| RA06 | Tom e idioma | Português informal e simpático, mensagens curtas, poucos emojis; nome do atendente virtual configurável | Must |
| RA07 | Avaliação | Conjunto de 20 conversas de teste roda automaticamente e mede acerto ≥ 90%, zero dupla reserva e zero horário inventado | Must |

## 6. Requisitos não funcionais (RNF)

| ID | Categoria | Requisito | Como verificar |
| --- | --- | --- | --- |
| RNF01 | Privacidade (LGPD) | Guardar só o necessário: nome, telefone e, no móvel, endereço. Histórico de conversa apagado após 90 dias | Teste da rotina de limpeza |
| RNF02 | Segurança | Cada loja só enxerga os próprios dados (isolamento por `tenant_id`) | Teste automatizado tentando ler dados de outra loja |
| RNF03 | Desempenho | Resposta do agente em menos de 5 s | Tempo medido nas conversas de teste |
| RNF04 | Custo | No máximo US$ 10 por mês de LLM durante o desenvolvimento | Painel do provedor e log de tokens |
| RNF05 | Observabilidade | Cada chamada de ferramenta do agente registra parâmetros, resultado e tempo | Log consultável por conversa |
| RNF06 | Manutenibilidade | Testes unitários e de integração no CI; cobertura mínima de 70% nas regras de agenda | GitHub Actions |
| RNF07 | Portabilidade | Tudo sobe com um comando (`docker compose up`) | README testado do zero |
| RNF08 | Acessibilidade | Painel segue WCAG 2.1 AA: contraste, navegação por teclado, rótulos em campos | Auditoria com Lighthouse |

## 7. Requisitos de IHC

As 10 heurísticas de Nielsen viram requisitos verificáveis, no painel e na conversa com o agente. O dono e o tosador usam o painel no celular, muitas vezes com as mãos ocupadas, então o painel é pensado primeiro para tela pequena, com alvos de toque de pelo menos 44 px.

| ID | Heurística | No painel | Na conversa com o agente |
| --- | --- | --- | --- |
| IHC01 | Visibilidade do estado do sistema | Agenda mostra com cor e texto o status de cada horário (livre, reservado, confirmado, cancelado) | Indicador de "digitando"; toda ação confirmada com resumo |
| IHC02 | Correspondência com o mundo real | Termos do pet shop: porte, banho, tosa, tutor; nada de "tenant" ou "slot" na tela | Fala como atendente de loja, datas por extenso ("sábado, 13/12, às 9h") |
| IHC03 | Controle e liberdade do usuário | Desfazer cancelamento por alguns segundos; editar sem apagar e recriar | Tutor pode voltar atrás antes do "sim" e pedir atendente a qualquer momento |
| IHC04 | Consistência e padrões | Mesmos nomes, cores e posições de botão em todas as telas | Mesmo formato de resumo para agendar, remarcar e cancelar |
| IHC05 | Prevenção de erros | Painel bloqueia horário em conflito antes de salvar; campos com valores válidos | Confirmação obrigatória antes de qualquer alteração (RA03) |
| IHC06 | Reconhecer em vez de lembrar | Listas e seletores em vez de digitar; pet do tutor já sugerido | Oferece opções numeradas ("1, 2 ou 3?") em vez de perguntas abertas |
| IHC07 | Flexibilidade e eficiência | Atalho para "repetir último agendamento" do pet | Tutor experiente agenda numa mensagem só ("banho pro Thor sábado de manhã") |
| IHC08 | Design minimalista | Agenda do dia como tela inicial, só o essencial | Mensagens curtas, uma pergunta por vez |
| IHC09 | Ajudar a reconhecer e corrigir erros | Mensagens de erro em português simples, dizendo o que fazer | Quando não entende, explica o que precisa e dá exemplo |
| IHC10 | Ajuda e documentação | Configuração guiada no primeiro acesso e dicas curtas nas telas | Tutor pode perguntar "o que você faz?" e recebe a lista de ações |

**Validação de IHC:** avaliação heurística a cada tela entregue, mais um teste de usabilidade com o tosador do piloto (5 tarefas, medindo conclusão e tempo).

## 8. Restrições, premissas e riscos

**Restrições:** Java 21 + Spring Boot no núcleo, Python + FastAPI no agente, PostgreSQL, Docker, deploy na AWS, número de teste do WhatsApp na Cloud API da Meta, repositório público, prazo de 2 semanas, um commit por bloco entregue.

**Premissas a validar com o tosador do piloto:**

- [ ] O tutor aceita marcar horário com um atendente virtual
- [ ] O dono confia no agente para mexer na agenda sem revisar
- [ ] Serviço e porte bastam para estimar a duração do atendimento
- [ ] 30 minutos de intervalo cobrem o deslocamento do tosador móvel

| Risco | Impacto | Resposta |
| --- | --- | --- |
| Agente inventa horário ou preço | Alto | Só cita dados de ferramenta (RA02) e conversas de teste no CI (RA07) |
| Configurar o número de teste da Meta atrasa | Médio | Chat web como canal alternativo até o WhatsApp funcionar |
| Python é novo para o mantenedor | Médio | Código explicado módulo a módulo e decisões registradas em ADRs |
| Custo de LLM passa do limite | Baixo | Modelo menor nos testes e log de tokens por conversa |

**Pendente:** escolher o provedor de LLM do agente (decisão no bloco 5).

## 9. Priorização e rastreabilidade

**MoSCoW:** Must = RF01–RF06, RF08–RF12, RF15, RA01–RA04, RA06, RA07. Should = RF07, RF13, RF14, RA05. Could = RF16, RF17. Won't (agora) = pagamento, nota fiscal, rota otimizada, app mobile.

Cada bloco abaixo é entregue com um commit, na ordem da tabela. A mensagem do commit cita os IDs que ele cobre (ver [convenções](convencoes.md)).

| Bloco | Entrega | Requisitos cobertos |
| --- | --- | --- |
| 1 | Estrutura do repositório, documento de requisitos e docker-compose | RNF07 |
| 2 | Domínio e banco: lojas, profissionais, serviços, tutores, pets | RF08, RF09, RF10, RF15, RNF02 |
| 3 | Regra de disponibilidade | RN01, RN02, RN03, RN05, RN08, RF02 |
| 4 | Agendar, remarcar e cancelar, com trava contra dupla reserva | RF03, RF04, RF05, RF12, RN04, RN06, RN07 |
| 5 | Agente com ferramentas, em Python | RA01–RA04, RA06, RF01, RF06, RF07 |
| 6 | Conversas de teste e logs do agente | RA07, RNF03, RNF04, RNF05 |
| 7 | Painel do dono | RF11, RF12, IHC01–IHC10, RNF08 |
| 8 | WhatsApp de teste, lembretes e passagem para humano | RF13, RF14, RA05 |
| 9 | CI, limpeza de dados e deploy na AWS | RNF01, RNF06 |
