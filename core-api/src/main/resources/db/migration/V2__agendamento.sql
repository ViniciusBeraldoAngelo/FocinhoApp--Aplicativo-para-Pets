-- Bloco 3: agendamentos, lidos pela regra de disponibilidade (RN02).
-- A trava contra dupla reserva no banco (RN06) entra no bloco 4.

create table agendamento (
    id              uuid        primary key,
    loja_id         uuid        not null references loja (id),
    profissional_id uuid        not null references profissional (id),
    tutor_id        uuid        not null references tutor (id),
    pet_id          uuid        not null references pet (id),
    servico_id      uuid        not null references servico (id),
    inicio          timestamptz not null,
    fim             timestamptz not null,
    preco_centavos  integer     not null check (preco_centavos > 0),
    status          varchar(12) not null check (status in ('RESERVADO', 'CONFIRMADO', 'CANCELADO', 'CONCLUIDO')),
    criado_em       timestamptz not null,
    constraint ck_agendamento_ordem check (inicio < fim)
);

-- Consulta da disponibilidade: agendamentos de uma loja em um intervalo de tempo.
create index ix_agendamento_loja_periodo on agendamento (loja_id, inicio, fim);
