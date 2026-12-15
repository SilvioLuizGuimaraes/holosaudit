package br.com.holos.auditoria.coletor.controller;

import br.com.holos.auditoria.coletor.dominio.ServicoDeColeta;
import br.com.holos.auditoria.coletor.dto.ColetaRecebida;
import br.com.holos.auditoria.coletor.web.IpDoCliente;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.ObjectMapper;

import java.util.Base64;

@RestController
public class ColetaController  {

    private static final Logger log = LoggerFactory.getLogger(ColetaController.class);

    private static final byte[] PIXEL = Base64.getDecoder().decode(
            "R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7");

    private static final int CORPO_MAXIMO = 8 * 1024;

    private final ServicoDeColeta servico;
    private final IpDoCliente ipDoCliente;
    private final ObjectMapper json;

    public ColetaController(ServicoDeColeta servico, IpDoCliente ipDoCliente, ObjectMapper json) {
        this.servico = servico;
        this.ipDoCliente = ipDoCliente;
        this.json = json;
    }

    @PostMapping(path = "/coleta", consumes = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<Void> receber(@RequestBody(required = false) String corpo,
                                        HttpServletRequest requisicao) {
        processar(corpo, requisicao);
        return ResponseEntity.noContent()
                .cacheControl(CacheControl.noStore())
                .build();
    }

    @GetMapping(path = "/coleta")
    public ResponseEntity<byte[]> receberPorPixel(
            @RequestParam(name = "d", required = false) String dados,
            HttpServletRequest requisicao) {
        processar(dados, requisicao);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_GIF)
                .cacheControl(CacheControl.noStore())
                .body(PIXEL);
    }

    private void processar(String corpo, HttpServletRequest requisicao) {
        try {
            if (corpo == null || corpo.isBlank() || corpo.length() > CORPO_MAXIMO) {
                return;
            }
            ColetaRecebida recebida = json.readValue(corpo, ColetaRecebida.class);
            servico.registrar(recebida,
                    ipDoCliente.de(requisicao),
                    requisicao.getHeader("User-Agent"));

        } catch (Exception e) {
            log.debug("Pacote de coleta descartado", e);
        }
    }
}
