package br.com.focinho.core.funcionamento;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PausaRepository extends JpaRepository<Pausa, UUID> {

    List<Pausa> findByLojaId(UUID lojaId);

    void deleteByLojaId(UUID lojaId);
}
