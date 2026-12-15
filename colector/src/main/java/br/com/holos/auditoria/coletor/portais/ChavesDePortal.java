package br.com.holos.auditoria.coletor.portais;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class ChavesDePortal {

    private static final Logger log = LoggerFactory.getLogger(ChavesDePortal.class);
    private final JdbcClient jdbc;
    private volatile Map<String, Integer> porChave = Map.of();

    public ChavesDePortal(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Integer idDoPortal(String chave) {
        return chave == null ? null : porChave.get(chave);
    }

    public int quantasEmMemoria() {
        return porChave.size();
    }

    @PostConstruct
    void carregarNaSubida() {
        recarregar();
    }

    @Scheduled(fixedDelayString = "${coletor.chaves.intervalo-recarga:60s}")
    public void recarregar() {
        try {
            Map<String, Integer> novo = new HashMap<>();
            jdbc.sql("SELECT chaveDoSite, idPortal FROM auditoriaPortal WHERE idAtivo = 1")
                    .query(rs -> {
                        novo.put(rs.getString("chaveDoSite"), rs.getInt("idPortal"));
                    });
            porChave = Map.copyOf(novo);
            log.debug("Chaves de portal recarregadas: {}", porChave.size());
        } catch (Exception e) {
            log.warn("Nao consegui recarregar as chaves de portal; sigo com {} em memoria",
                    porChave.size(), e);
        }
    }
}