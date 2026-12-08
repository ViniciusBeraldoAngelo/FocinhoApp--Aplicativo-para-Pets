package br.com.focinho.core.agenda;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AgendamentoRepository extends JpaRepository<Agendamento, UUID> {

    /** Agendamentos da loja que encostam no período [de, ate) e ainda ocupam horário. */
    List<Agendamento> findByLojaIdAndStatusNotAndInicioLessThanAndFimGreaterThan(UUID lojaId,
            StatusAgendamento statusIgnorado, Instant ate, Instant de);

    Optional<Agendamento> findByIdAndLojaId(UUID id, UUID lojaId);

    /** Agenda de um período, inclusive cancelados (o painel mostra o status de cada um). */
    List<Agendamento> findByLojaIdAndInicioGreaterThanEqualAndInicioLessThanOrderByInicio(UUID lojaId,
            Instant de, Instant ate);

    /** Próximos agendamentos de um tutor (RF07). */
    List<Agendamento> findByLojaIdAndTutorIdAndStatusInAndInicioGreaterThanEqualOrderByInicio(UUID lojaId,
            UUID tutorId, Collection<StatusAgendamento> status, Instant aPartirDe);
}
