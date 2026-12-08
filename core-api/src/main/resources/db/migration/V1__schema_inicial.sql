-- Bloco 2: domínio base. Toda tabela de dados de uma loja carrega loja_id (RNF02).

create table loja (
    id                             uuid         primary key,
    nome                           varchar(120) not null,
    tipo                           varchar(10)  not null check (tipo in ('LOJA', 'MOVEL')),
    antecedencia_minima_minutos    integer      not null check (antecedencia_minima_minutos >= 0),
    janela_maxima_dias             integer      not null check (janela_maxima_dias between 1 and 365),
    prazo_cancelamento_horas       integer      not null check (prazo_cancelamento_horas >= 0),
    intervalo_deslocamento_minutos integer      not null check (intervalo_deslocamento_minutos >= 0),
    nome_atendente_virtual         varchar(60)  not null,
    fuso_horario                   varchar(60)  not null,
    criado_em                      timestamptz  not null
);

create table profissional (
    id        uuid         primary key,
    loja_id   uuid         not null references loja (id),
    nome      varchar(120) not null,
    ativo     boolean      not null,
    criado_em timestamptz  not null
);
create index ix_profissional_loja on profissional (loja_id);

create table servico (
    id        uuid         primary key,
    loja_id   uuid         not null references loja (id),
    nome      varchar(120) not null,
    descricao varchar(500),
    ativo     boolean      not null,
    criado_em timestamptz  not null,
    constraint uq_servico_nome unique (loja_id, nome)
);

-- Preço e duração por porte (RN01). Dinheiro em centavos para não ter erro de arredondamento.
create table servico_preco (
    servico_id      uuid        not null references servico (id) on delete cascade,
    porte           varchar(10) not null check (porte in ('PEQUENO', 'MEDIO', 'GRANDE', 'GIGANTE')),
    preco_centavos  integer     not null check (preco_centavos > 0),
    duracao_minutos integer     not null check (duracao_minutos between 5 and 600),
    primary key (servico_id, porte)
);

create table horario_funcionamento (
    id         uuid        primary key,
    loja_id    uuid        not null references loja (id),
    dia_semana varchar(10) not null,
    abertura   time        not null,
    fechamento time        not null,
    constraint ck_horario_ordem check (abertura < fechamento),
    constraint uq_horario_dia unique (loja_id, dia_semana)
);

create table pausa (
    id         uuid        primary key,
    loja_id    uuid        not null references loja (id),
    dia_semana varchar(10) not null,
    inicio     time        not null,
    fim        time        not null,
    constraint ck_pausa_ordem check (inicio < fim)
);
create index ix_pausa_loja on pausa (loja_id);

create table folga (
    id      uuid         primary key,
    loja_id uuid         not null references loja (id),
    data    date         not null,
    motivo  varchar(200),
    constraint uq_folga_data unique (loja_id, data)
);

create table tutor (
    id        uuid         primary key,
    loja_id   uuid         not null references loja (id),
    nome      varchar(120) not null,
    telefone  varchar(20)  not null,
    endereco  varchar(300),
    criado_em timestamptz  not null,
    constraint uq_tutor_telefone unique (loja_id, telefone)
);

create table pet (
    id          uuid         primary key,
    loja_id     uuid         not null references loja (id),
    tutor_id    uuid         not null references tutor (id),
    nome        varchar(60)  not null,
    especie     varchar(10)  not null check (especie in ('CAO', 'GATO')),
    porte       varchar(10)  not null check (porte in ('PEQUENO', 'MEDIO', 'GRANDE', 'GIGANTE')),
    raca        varchar(60),
    observacoes varchar(500),
    criado_em   timestamptz  not null
);
create index ix_pet_tutor on pet (loja_id, tutor_id);
