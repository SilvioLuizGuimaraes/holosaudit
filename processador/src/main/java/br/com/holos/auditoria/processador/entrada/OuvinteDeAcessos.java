package br.com.holos.auditoria.processador.entrada;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class OuvinteDeAcessos {

    private static final Logger log = LoggerFactory.getLogger(OuvinteDeAcessos.class);

    private final ObjectMapper json;

    public OuvinteDeAcessos(ObjectMapper json) {
        this.json = json;
    }

    @KafkaListener(topics = "${processador.kafka.topico}")
    public void receber(ConsumerRecord<String, String> registro, Acknowledgment confirmacao) {
        try {
            MensagemDeAcesso acesso = json.readValue(registro.value(), MensagemDeAcesso.class);
            log.info("Acesso do portal {} | partição {} | offset {} | caminho {}",
                    acesso.idPortal(), registro.partition(), registro.offset(), acesso.caminho());
        } catch (JacksonException e) {
            // Provisório: na etapa 3 essa mensagem vai para a fila de rejeitados (DLT)
            log.warn("Mensagem ilegível na partição {}, offset {}. Pulando por enquanto",
                    registro.partition(), registro.offset(), e);
        }
        // Confirma só depois de terminar. Na etapa 2, "terminar" vai ser gravar no banco
        confirmacao.acknowledge();
    }
}