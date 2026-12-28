package br.com.holos.auditoria.coletor.dominio;

import java.time.Instant;
import java.util.UUID;


public record Acesso(
        UUID id,
        int idPortal,
        Instant recebidoEm,
        String ip,
        String userAgent,
        String caminho,
        String referencia,
        String idioma
) {}
