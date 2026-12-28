package br.com.holos.auditoria.processador.dominio;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
public class ClassificadorDeUserAgent {

    public record Resultado(boolean robo, String dispositivo) {}

    private static final List<String> ROBO = List.of(
            "bot", "crawler", "spider", "slurp", "curl", "wget", "python-requests",
            "java/", "go-http", "scrapy", "headless", "lighthouse", "pingdom",
            "facebookexternalhit", "whatsapp", "telegram", "preview", "monitor");

    private static final List<String> TABLET = List.of("ipad", "tablet", "kindle", "silk", "playbook");
    private static final List<String> CELULAR = List.of("mobi", "iphone", "ipod", "windows phone", "blackberry");
    private static final List<String> COMPUTADOR = List.of("windows nt", "macintosh", "x11", "cros");

    public Resultado de(String userAgent) {
        if (userAgent == null || userAgent.isBlank()) {
            return new Resultado(false, "??");
        }
        String ua = userAgent.toLowerCase(Locale.ROOT);
        return new Resultado(contem(ua, ROBO), dispositivo(ua));
    }

    private String dispositivo(String ua) {
        if (contem(ua, TABLET)) return "Tablet";
        if (contem(ua, CELULAR)) return "Celular";
        if (ua.contains("android")) return "Tablet";
        if (contem(ua, COMPUTADOR)) return "Computador";
        return "??";
    }

    private static boolean contem(String ua, List<String> marcas) {
        return marcas.stream().anyMatch(ua::contains);
    }
}
