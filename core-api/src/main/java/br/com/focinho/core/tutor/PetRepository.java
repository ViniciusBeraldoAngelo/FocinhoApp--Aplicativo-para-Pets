package br.com.focinho.core.tutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PetRepository extends JpaRepository<Pet, UUID> {

    List<Pet> findByLojaIdAndTutorIdOrderByNome(UUID lojaId, UUID tutorId);

    Optional<Pet> findByIdAndLojaIdAndTutorId(UUID id, UUID lojaId, UUID tutorId);
}
