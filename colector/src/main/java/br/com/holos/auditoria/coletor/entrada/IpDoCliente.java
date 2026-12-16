package br.com.holos.auditoria.coletor.entrada;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class IpDoCliente {
    private static final int TAMANHO_MAXIMO = 45;
    private final Set<String> proxiesConfiaveis;

    public IpDoCliente(@Value("${coletor.proxies-confiaveis:}") String proxies) {
        this.proxiesConfiaveis = Arrays.stream(proxies.split(","))
                .map(String::trim)
                .filter(p -> !p.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    public String de(HttpServletRequest requisicao) {
        String daConexao = requisicao.getRemoteAddr();

        if (!proxiesConfiaveis.contains(daConexao)) {
            return daConexao;
        }

        String encaminhado = requisicao.getHeader("X-Forwarded-For");
        if (encaminhado == null || encaminhado.isBlank()) {
            return daConexao;
        }

        int virgula = encaminhado.indexOf(',');
        String primeiro = (virgula < 0 ? encaminhado : encaminhado.substring(0, virgula)).trim();

        if (primeiro.isEmpty() || primeiro.length() > TAMANHO_MAXIMO) {
            return daConexao;
        }
        return primeiro;
    }
}