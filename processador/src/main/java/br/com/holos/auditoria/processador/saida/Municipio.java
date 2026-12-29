package br.com.holos.auditoria.processador.saida;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "auditoriaMunicipio")
public class Municipio {

    @Id
    @Column(name = "codigoDoMunicipio")
    private Long codigo;

    @Column(name = "nomeDoMunicipio") private String nome;
    @Column(name = "uf") private String uf;
    @Column(name = "chaveDeBusca") private String chaveDeBusca;

    protected Municipio() {}

    public Long getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public String getUf() { return uf; }
    public String getChaveDeBusca() { return chaveDeBusca; }
}
