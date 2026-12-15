package br.com.holos.auditoria.coletor.dominio;

import java.time.Instant;


public record Acesso(
        int idPortal,
        Instant recebidoEm,
        String ip,
        String userAgent,
        String caminho,
        String referencia,
        String idioma
) {}
