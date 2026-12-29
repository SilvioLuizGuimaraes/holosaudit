package br.com.holos.auditoria.processador.dominio;

import java.util.Optional;

@FunctionalInterface
public interface LocalizadorDeIp {
    Optional<Localizacao> de(String ip);
}
