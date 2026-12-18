package br.com.holos.auditoria.coletor.saida;

import br.com.holos.auditoria.coletor.dominio.Acesso;

public interface DestinoDeAcesso {
    void receber(Acesso acesso);
}