package br.com.holos.auditoria.processador.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.ExponentialBackOff;
import tools.jackson.core.JacksonException;

@Configuration
public class KafkaConfig {
    @Bean
    NewTopic filaDeRejeitados(@Value("${processador.kafka.topico}") String topico) {
        return TopicBuilder.name(topico + ".DLT").partitions(3).replicas(1).build();
    }

    @Bean
    DefaultErrorHandler tratadorDeErro(KafkaOperations<?, ?> kafka) {
        DeadLetterPublishingRecoverer rejeitador = new DeadLetterPublishingRecoverer(kafka);

        ExponentialBackOff espera = new ExponentialBackOff(2000L, 2.0);
        espera.setMaxInterval(30_000L);
        espera.setMaxElapsedTime(300_000L);

        DefaultErrorHandler tratador = new DefaultErrorHandler(rejeitador, espera);

        tratador.addNotRetryableExceptions(JacksonException.class, IllegalArgumentException.class);
        return tratador;
    }
}