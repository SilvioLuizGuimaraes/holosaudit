package br.com.holos.auditoria.coletor.portais;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ChavesDePortal {

    private static final Logger log = LoggerFactory.getLogger(ChavesDePortal.class);
    private final JdbcClient jdbc;
    private volatile Map<String, Integer> porChave = Map.of();
    private final PortalRepository portalRepository;

    public ChavesDePortal(JdbcClient jdbc, PortalRepository portalRepository) {
        this.jdbc = jdbc;
        this.portalRepository = portalRepository;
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
            Map<String, Integer> novo = portalRepository.findByAtivoTrue().stream()
                    .collect(Collectors.toMap(Portal::getChave, Portal::getId));

            if (novo.isEmpty() && !porChave.isEmpty()) {
                log.error("A consulta de portais voltou vazia; mantendo as {} chaves anteriores",
                        porChave.size());
                return;
            }

            porChave = Map.copyOf(novo);
            log.debug("Chaves de portal recarregadas: {}", porChave.size());

        } catch (Exception e) {
            log.warn("Nao consegui recarregar as chaves de portal; sigo com {} em memoria",
                    porChave.size(), e);
        }
    }
}