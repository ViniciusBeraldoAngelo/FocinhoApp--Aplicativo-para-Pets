package br.com.focinho.core.servico;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicoRepository extends JpaRepository<Servico, UUID> {

    List<Servico> findByLojaIdOrderByNome(UUID lojaId);

    List<Servico> findByLojaIdAndAtivoTrueOrderByNome(UUID lojaId);

    Optional<Servico> findByIdAndLojaId(UUID id, UUID lojaId);

    boolean existsByLojaIdAndNomeIgnoreCase(UUID lojaId, String nome);

    boolean existsByLojaIdAndNomeIgnoreCaseAndIdNot(UUID lojaId, String nome, UUID id);
}
