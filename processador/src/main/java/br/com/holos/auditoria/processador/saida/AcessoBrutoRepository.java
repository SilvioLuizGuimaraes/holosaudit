package br.com.holos.auditoria.processador.saida;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AcessoBrutoRepository extends JpaRepository<AcessoBruto, Long> {
    boolean existsByIdMensagem(UUID idMensagem);
}
