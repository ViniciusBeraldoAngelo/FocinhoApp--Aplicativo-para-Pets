package br.com.focinho.core.agenda;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AgendamentoRepository extends JpaRepository<Agendamento, UUID> {

    /** Agendamentos da loja que encostam no período [de, ate) e ainda ocupam horário. */
    List<Agendamento> findByLojaIdAndStatusNotAndInicioLessThanAndFimGreaterThan(UUID lojaId,
            StatusAgendamento statusIgnorado, Instant ate, Instant de);
}
