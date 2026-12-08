-- Bloco 4: o banco garante que não existe dupla reserva (RN06), mesmo com requisições simultâneas.

create extension if not exists btree_gist;

-- Período bloqueado na agenda do profissional: o atendimento mais metade do intervalo de
-- deslocamento antes e depois (RN05). Dois bloqueios só se sobrepõem se o intervalo entre os
-- atendimentos for menor que o deslocamento. Na loja fixa o deslocamento é zero e o bloqueio
-- é igual ao atendimento.
alter table agendamento add column bloqueio_inicio timestamptz;
alter table agendamento add column bloqueio_fim timestamptz;
update agendamento set bloqueio_inicio = inicio, bloqueio_fim = fim;
alter table agendamento alter column bloqueio_inicio set not null;
alter table agendamento alter column bloqueio_fim set not null;

-- Cancelamento (RN04)
alter table agendamento add column cancelado_em timestamptz;
alter table agendamento add column cancelamento_tardio boolean not null default false;

-- A trava: o mesmo profissional não pode ter dois bloqueios ativos que se sobrepõem.
-- Agendamentos cancelados ficam de fora e liberam o horário.
alter table agendamento add constraint ex_agendamento_sem_sobreposicao
    exclude using gist (
        profissional_id with =,
        tstzrange(bloqueio_inicio, bloqueio_fim, '[)') with &&
    ) where (status <> 'CANCELADO');

-- Consultas do tutor: "meus agendamentos" (RF07, RN07)
create index ix_agendamento_tutor on agendamento (loja_id, tutor_id, inicio);
