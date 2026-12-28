package br.com.holos.auditoria.processador.dominio;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

@Component
public class GeradorDeVisitante {

    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    private final byte[] segredo;

    public GeradorDeVisitante(@Value("${processador.visitante.segredo}") String segredo) {
        this.segredo = segredo.getBytes(StandardCharsets.UTF_8);
    }

    public LocalDate diaDoAcesso(Instant recebidoEm) {
        return recebidoEm.atZone(FUSO).toLocalDate();
    }

    public byte[] de(LocalDate dia, int idPortal, String ip, String userAgent) {
        String dados = dia + "|" + idPortal + "|" + texto(ip) + "|" + texto(userAgent);
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(segredo, "HmacSHA256"));
            return mac.doFinal(dados.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Nao consegui gerar o codigo do visitante", e);
        }
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }
}
