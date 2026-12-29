package br.com.holos.auditoria.processador.dominio;

import br.com.holos.auditoria.processador.entrada.MensagemDeAcesso;
import br.com.holos.auditoria.processador.saida.AcessoBruto;
import br.com.holos.auditoria.processador.saida.AcessoBrutoRepository;
import br.com.holos.auditoria.processador.saida.AcessoProcessado;
import br.com.holos.auditoria.processador.saida.AcessoProcessadoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;

@Service
public class ServicoDeProcessamento {

    private static final Logger log = LoggerFactory.getLogger(ServicoDeProcessamento.class);

    private final AcessoBrutoRepository brutos;
    private final AcessoProcessadoRepository acessos;
    private final ClassificadorDeUserAgent userAgents;
    private final ClassificadorDeOrigem origens;
    private final GeradorDeVisitante visitantes;
    private final Clock relogio;
    private final LocalizadorDeIp localizador;

    public ServicoDeProcessamento(AcessoBrutoRepository brutos, AcessoProcessadoRepository acessos,
                                  ClassificadorDeUserAgent userAgents, ClassificadorDeOrigem origens,
                                  GeradorDeVisitante visitantes, Clock relogio, LocalizadorDeIp localizador) {
        this.brutos = brutos;
        this.acessos = acessos;
        this.userAgents = userAgents;
        this.origens = origens;
        this.visitantes = visitantes;
        this.relogio = relogio;
        this.localizador = localizador;
    }

    @Transactional
    public void processar(MensagemDeAcesso mensagem) {
        if (mensagem.id() == null) {
            log.warn("Mensagem antiga, sem id, descartada. Recrie o tópico para limpar as de teste");
            return;
        }
        if (brutos.existsByIdMensagem(mensagem.id())) {
            log.debug("Acesso {} já estava gravado, nada a fazer", mensagem.id());
            return;
        }

        LocalDate dia = visitantes.diaDoAcesso(mensagem.recebidoEm());
        byte[] visitante = visitantes.de(dia, mensagem.idPortal(), mensagem.ip(), mensagem.userAgent());
        ClassificadorDeUserAgent.Resultado aparelho = userAgents.de(mensagem.userAgent());
        Instant agora = Instant.now(relogio);

        AcessoBruto bruto = brutos.save(new AcessoBruto(
                mensagem.id(), mensagem.idPortal(), mensagem.recebidoEm(), mensagem.ip(), visitante,
                mensagem.userAgent(), mensagem.caminho(), mensagem.referencia(), mensagem.idioma(), agora));

        Localizacao local = localizador.de(mensagem.ip()).orElse(null);

        acessos.save(new AcessoProcessado(
                bruto.getId(), mensagem.idPortal(), mensagem.recebidoEm(), dia, visitante,
                aparelho.dispositivo(), aparelho.robo(), origens.de(mensagem.referencia()), agora, local));
    }
}
