package br.com.holos.auditoria.processador.saida;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AcessoProcessadoRepository extends JpaRepository<AcessoProcessado, Long> {
}
