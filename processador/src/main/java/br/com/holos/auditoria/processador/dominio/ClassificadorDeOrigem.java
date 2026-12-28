package br.com.holos.auditoria.processador.dominio;

import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.List;
import java.util.Locale;

@Component
public class ClassificadorDeOrigem {

    private static final List<String> AGREGADOR = List.of("news.google.", "flipboard.", "msn.", "discover.");
    private static final List<String> BUSCA = List.of("google.", "bing.", "duckduckgo.", "yahoo.", "ecosia.", "brave.");
    private static final List<String> SOCIAL = List.of("facebook.", "instagram.", "twitter.", "x.com", "t.co",
            "linkedin.", "whatsapp.", "telegram.", "tiktok.", "reddit.", "threads.");

    public String de(String referencia) {
        if (referencia == null || referencia.isBlank()) {
            return "Direto";
        }
        String host;
        try {
            host = URI.create(referencia.trim()).getHost();
        } catch (IllegalArgumentException e) {
            return "Outro";
        }
        if (host == null) return "Outro";
        host = host.toLowerCase(Locale.ROOT);

        if (contem(host, AGREGADOR)) return "Agregador";   // antes da busca: news.google também casa com "google."
        if (contem(host, BUSCA)) return "Busca";
        if (contem(host, SOCIAL)) return "Social";
        return "Outro";
    }

    private static boolean contem(String host, List<String> marcas) {
        return marcas.stream().anyMatch(host::contains);
    }
}