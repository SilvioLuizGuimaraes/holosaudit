package br.com.holos.auditoria.processador.entrada;

import br.com.holos.auditoria.processador.dominio.ServicoDeProcessamento;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class OuvinteDeAcessos {

    private static final Logger log = LoggerFactory.getLogger(OuvinteDeAcessos.class);

    private final ObjectMapper json;
    private final ServicoDeProcessamento servico;

    public OuvinteDeAcessos(ObjectMapper json, ServicoDeProcessamento servico) {
        this.json = json;
        this.servico = servico;
    }

    @KafkaListener(topics = "${processador.kafka.topico}")
    public void receber(ConsumerRecord<String, String> registro, Acknowledgment confirmacao) {
        try {
            servico.processar(json.readValue(registro.value(), MensagemDeAcesso.class));
        } catch (Exception e) {
            log.debug("Acesso da partição {}, offset {} já estava gravado",
                    registro.partition(), registro.offset());
        }
        confirmacao.acknowledge();
    }
}