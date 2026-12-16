package br.com.holos.auditoria.coletor.portais;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PortalRepository extends JpaRepository<Portal, Long> {

    List<Portal> findByAtivoTrue();
}
