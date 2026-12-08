package br.com.focinho.core.tutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TutorRepository extends JpaRepository<Tutor, UUID> {

    List<Tutor> findByLojaIdOrderByNome(UUID lojaId);

    Optional<Tutor> findByIdAndLojaId(UUID id, UUID lojaId);

    Optional<Tutor> findByLojaIdAndTelefone(UUID lojaId, String telefone);

    boolean existsByLojaIdAndTelefone(UUID lojaId, String telefone);
}
