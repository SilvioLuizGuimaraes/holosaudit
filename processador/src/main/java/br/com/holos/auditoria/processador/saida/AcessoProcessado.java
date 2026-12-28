package br.com.holos.auditoria.processador.saida;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "auditoriaAcesso")
public class AcessoProcessado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idAcesso")
    private Long id;

    @Column(name = "idAcessoBruto") private Long idAcessoBruto;
    @Column(name = "idAcessoPortal") private Integer idPortal;
    @Column(name = "dataDoOcorrido") private Instant ocorridoEm;
    @Column(name = "diaDoAcesso") private LocalDate dia;
    @Column(name = "visitanteDoDia") private byte[] visitanteDoDia;
    @Column(name = "tipoDeDispositivo") private String tipoDeDispositivo;
    @Column(name = "robo") private boolean robo;
    @Column(name = "origemTrafego") private String origemTrafego;
    @Column(name = "dataDoProcessamento") private Instant processadoEm;

    protected AcessoProcessado() {}

    public AcessoProcessado(Long idAcessoBruto, Integer idPortal, Instant ocorridoEm, LocalDate dia,
                            byte[] visitanteDoDia, String tipoDeDispositivo, boolean robo,
                            String origemTrafego, Instant processadoEm) {
        this.idAcessoBruto = idAcessoBruto;
        this.idPortal = idPortal;
        this.ocorridoEm = ocorridoEm;
        this.dia = dia;
        this.visitanteDoDia = visitanteDoDia;
        this.tipoDeDispositivo = tipoDeDispositivo;
        this.robo = robo;
        this.origemTrafego = origemTrafego;
        this.processadoEm = processadoEm;
    }
}