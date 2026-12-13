package pl.robert.hexagonal.adapter.in.messaging.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import pl.robert.hexagonal.adapter.in.messaging.ConversionEventListener;

@Slf4j
public class KafkaConversionEventListener implements ConversionEventListener {
    @KafkaListener(topics = "${messaging.kafka.topic:currency.conversions}")
    public void onConversion(String message) {
        log.info("Odebrano zdarzenie: {}", message);
    }
}
