package br.com.holos.auditoria.processador.dominio;

import java.math.BigDecimal;
public record Localizacao(
        String pais,
        String uf,
        Long codigoDoMunicipio,
        String nomeDoMunicipio,
        BigDecimal latitude,
        BigDecimal longitude,
        Integer raioPrecisaoKm,
        Integer asn,
        String asnOrganizacao,
        String versaoBase) {
}