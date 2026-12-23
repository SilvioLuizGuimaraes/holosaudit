package br.com.holos.auditoria.processador.entrada;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MensagemDeAcesso(
        UUID id,
        int idPortal,
        Instant recebidoEm,
        String ip,
        String userAgent,
        String caminho,
        String referencia,
        String idioma) {
}