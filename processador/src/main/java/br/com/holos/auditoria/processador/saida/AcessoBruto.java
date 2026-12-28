package br.com.holos.auditoria.processador.saida;



import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "auditoriaAcessoBruto")
public class AcessoBruto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idAcessoBruto")
    private Long id;

    @Column(name = "idMensagem") private UUID idMensagem;
    @Column(name = "idPortalAcessoBruto") private Integer idPortal;
    @Column(name = "DataDoRecebimento") private Instant recebidoEm;
    @Column(name = "ipAcessoBruto") private String ip;
    @Column(name = "visitanteDia") private byte[] visitanteDia;
    @Column(name = "userAgente") private String userAgente;
    @Column(name = "caminho") private String caminho;
    @Column(name = "referencia") private String referencia;
    @Column(name = "idioma") private String idioma;
    @Column(name = "dataDoProcessamento") private Instant processadoEm;

    protected AcessoBruto() {}

    public AcessoBruto(UUID idMensagem, Integer idPortal, Instant recebidoEm, String ip, byte[] visitanteDia,
                       String userAgente, String caminho, String referencia, String idioma, Instant processadoEm) {
        this.idMensagem = idMensagem;
        this.idPortal = idPortal;
        this.recebidoEm = recebidoEm;
        this.ip = ip;
        this.visitanteDia = visitanteDia;
        this.userAgente = userAgente;
        this.caminho = caminho;
        this.referencia = referencia;
        this.idioma = idioma;
        this.processadoEm = processadoEm;
    }

    public Long getId() { return id; }
}
