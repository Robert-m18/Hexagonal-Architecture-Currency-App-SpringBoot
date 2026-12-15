package pl.robert.hexagonal.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pl.robert.hexagonal.adapter.in.messaging.ConversionEventListener;
import pl.robert.hexagonal.adapter.in.messaging.kafka.KafkaConversionEventListener;
import pl.robert.hexagonal.application.port.in.HandleConversionEventUseCase;

@Configuration
public class ConversionEventListenerConfig {

    @Bean
    @ConditionalOnProperty(name = "messaging.provider", havingValue = "kafka")
    ConversionEventListener KafkaConversionEventListener(HandleConversionEventUseCase service) {
        return new KafkaConversionEventListener(service);
    }

}




