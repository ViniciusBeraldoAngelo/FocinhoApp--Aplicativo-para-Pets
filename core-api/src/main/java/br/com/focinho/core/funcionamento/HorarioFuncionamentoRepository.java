package br.com.focinho.core.funcionamento;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface HorarioFuncionamentoRepository extends JpaRepository<HorarioFuncionamento, UUID> {

    List<HorarioFuncionamento> findByLojaId(UUID lojaId);

    void deleteByLojaId(UUID lojaId);
}
