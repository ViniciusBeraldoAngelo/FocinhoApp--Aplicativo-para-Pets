package br.com.focinho.core.funcionamento;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FolgaRepository extends JpaRepository<Folga, UUID> {

    List<Folga> findByLojaIdAndDataGreaterThanEqualOrderByData(UUID lojaId, LocalDate aPartirDe);

    Optional<Folga> findByIdAndLojaId(UUID id, UUID lojaId);

    boolean existsByLojaIdAndData(UUID lojaId, LocalDate data);
}
