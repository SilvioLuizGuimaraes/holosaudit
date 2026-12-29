package br.com.holos.auditoria.processador.saida;

import br.com.holos.auditoria.processador.dominio.Localizacao;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;

import java.math.BigDecimal;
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

    @Column(name = "pais") private String pais;
    @Column(name = "uf") private String uf;
    @Column(name = "codigoDoMunicipio") private Long codigoDoMunicipio;
    @Column(name = "nomeDoMunicipio") private String nomeDoMunicipio;
    @Column(name = "latitude") private BigDecimal latitude;
    @Column(name = "longitude") private BigDecimal longitude;
    @Column(name = "raioPrecisaoKm") private Integer raioPrecisaoKm;
    @Column(name = "asn") private Integer asn;
    @Column(name = "asnOrganizacao") private String asnOrganizacao;
    @Column(name = "versaoBaseGeo") private String versaoBaseGeo;

    protected AcessoProcessado() {}

    public AcessoProcessado(Long idAcessoBruto, Integer idPortal, Instant ocorridoEm, LocalDate dia,
                            byte[] visitanteDoDia, String tipoDeDispositivo, boolean robo,
                            String origemTrafego, Instant processadoEm, Localizacao local) {
        this.idAcessoBruto = idAcessoBruto;
        this.idPortal = idPortal;
        this.ocorridoEm = ocorridoEm;
        this.dia = dia;
        this.visitanteDoDia = visitanteDoDia;
        this.tipoDeDispositivo = tipoDeDispositivo;
        this.robo = robo;
        this.origemTrafego = origemTrafego;
        this.processadoEm = processadoEm;

        if (local != null) {
            this.pais = local.pais();
            this.uf = local.uf();
            this.codigoDoMunicipio = local.codigoDoMunicipio();
            this.nomeDoMunicipio = local.nomeDoMunicipio();
            this.latitude = local.latitude();
            this.longitude = local.longitude();
            this.raioPrecisaoKm = local.raioPrecisaoKm();
            this.asn = local.asn();
            this.asnOrganizacao = local.asnOrganizacao();
            this.versaoBaseGeo = local.versaoBase();
        }
    }

    public Long getId() { return id; }
}