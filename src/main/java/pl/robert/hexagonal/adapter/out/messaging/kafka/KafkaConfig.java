package pl.robert.hexagonal.adapter.out.messaging.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import pl.robert.hexagonal.application.port.out.ConversionEventPublisher;

@Configuration
@ConditionalOnProperty(name = "messaging.provider", havingValue = "kafka", matchIfMissing = true)
public class KafkaConfig {
    @Bean
    NewTopic conversionsTopic(@Value("${messaging.kafka.topic}") String topic) {
        return TopicBuilder.name(topic).partitions(3).replicas(1).build();
    }

    @Bean
    ConversionEventPublisher conversionEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${messaging.kafka.topic:currency.conversions}") String topic) {
        return new KafkaConversionEventPublisher(kafkaTemplate, topic);
    }
}
