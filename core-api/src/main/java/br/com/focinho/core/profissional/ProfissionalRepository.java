package br.com.focinho.core.profissional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/** Toda consulta recebe lojaId: não existe busca "solta" por id (RNF02). */
public interface ProfissionalRepository extends JpaRepository<Profissional, UUID> {

    List<Profissional> findByLojaIdOrderByNome(UUID lojaId);

    List<Profissional> findByLojaIdAndAtivoTrueOrderByNome(UUID lojaId);

    Optional<Profissional> findByIdAndLojaId(UUID id, UUID lojaId);
}
