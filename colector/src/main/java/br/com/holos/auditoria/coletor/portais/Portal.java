package br.com.holos.auditoria.coletor.portais;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


@Entity
@Table(name = "auditoriaPortal")
public class Portal {

    @Id
    @Column(name = "idPortal")
    private Integer id;

    @Column(name = "chaveDoSite")
    private String chave;

    @Column(name = "idAtivo")
    private boolean ativo;

    protected Portal() { }

    Integer getId() { return id; }
    String getChave() { return chave; }
    boolean isAtivo() { return ativo; }
}
