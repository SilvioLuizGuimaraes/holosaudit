package br.com.holos.auditoria.coletor.dominio;

import br.com.holos.auditoria.coletor.entrada.ColetaRecebida;
import br.com.holos.auditoria.coletor.portais.ChavesDePortal;
import br.com.holos.auditoria.coletor.saida.DestinoDeAcesso;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
public class ServicoDeColeta {

    private static final Logger log = LoggerFactory.getLogger(ServicoDeColeta.class);

    private static final int MAX_CAMINHO = 1000;
    private static final int MAX_REFERENCIA = 1000;
    private static final int MAX_IDIOMA = 35;
    private static final int MAX_USER_AGENT = 512;

    private final ChavesDePortal chaves;
    private final DestinoDeAcesso destino;
    private final Clock relogio;

    public ServicoDeColeta(ChavesDePortal chaves, DestinoDeAcesso destino, Clock relogio) {
        this.chaves = chaves;
        this.destino = destino;
        this.relogio = relogio;
    }

    public void registrar(ColetaRecebida recebida, String ip, String userAgent) {
        if (recebida == null || !recebida.temChave()) {
            return;
        }

        Integer idPortal = chaves.idDoPortal(recebida.chave());
        if (idPortal == null) {
            log.debug("Chave desconhecida descartada");
            return;
        }

        destino.receber(new Acesso(
                UUID.randomUUID(),
                idPortal,
                Instant.now(relogio),
                ip,
                cortar(userAgent, MAX_USER_AGENT),
                cortar(recebida.caminho(), MAX_CAMINHO),
                cortar(recebida.referencia(), MAX_REFERENCIA),
                cortar(recebida.idioma(), MAX_IDIOMA)
        ));
    }

    private static String cortar(String valor, int maximo) {
        if (valor == null || valor.isEmpty()) {
            return null;
        }
        return valor.length() <= maximo ? valor : valor.substring(0, maximo);
    }
}
