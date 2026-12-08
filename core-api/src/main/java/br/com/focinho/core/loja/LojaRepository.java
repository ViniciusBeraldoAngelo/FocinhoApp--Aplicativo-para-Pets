package br.com.focinho.core.loja;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LojaRepository extends JpaRepository<Loja, UUID> {
}
