package br.com.holos.auditoria.coletor.saida;

import br.com.holos.auditoria.coletor.dominio.Acesso;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class DestinoKafka implements DestinoDeAcesso {

    private static final Logger log = LoggerFactory.getLogger(DestinoKafka.class);

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;
    private final String topico;

    private final Counter publicados;
    private final Counter perdidos;

    public DestinoKafka(KafkaTemplate<String, String> kafka,
                        ObjectMapper json,
                        MeterRegistry metricas,
                        @Value("${coletor.kafka.topico:auditoria.acesso.bruto}") String topico) {
        this.kafka = kafka;
        this.json = json;
        this.topico = topico;
        this.publicados = Counter.builder("coletor.acessos.publicados")
                .description("Acessos entregues ao Kafka")
                .register(metricas);
        this.perdidos = Counter.builder("coletor.acessos.perdidos")
                .description("Acessos descartados por falha de entrega")
                .register(metricas);
    }

    @Override
    public void receber(Acesso acesso) {
        try {
            String mensagem = json.writeValueAsString(acesso);

            kafka.send(topico, String.valueOf(acesso.idPortal()), mensagem)
                    .whenComplete((resultado, erro) -> {
                        if (erro == null) {
                            publicados.increment();
                        } else {
                            perdidos.increment();
                            log.warn("Acesso do portal {} nao chegou ao Kafka", acesso.idPortal(), erro);
                        }
                    });

        } catch (Exception e) {
            perdidos.increment();
            log.warn("Acesso descartado: nao consegui entregar ao Kafka", e);
        }
    }
}
