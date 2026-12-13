package pl.robert.hexagonal.adapter.out.messaging.kafka;

import pl.robert.hexagonal.application.port.out.ConversionEventPublisher;
import pl.robert.hexagonal.domain.model.ConversionRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;


@Slf4j
@RequiredArgsConstructor
public class KafkaConversionEventPublisher implements ConversionEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic;



    @Override
    public void publish(ConversionRecord record) {
        String message = record.amount() + " " + record.currency() + " = " + record.resultPln() + " PLN";

        kafkaTemplate.send(topic, record.currency(), message)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Nie wysłano zdarzenia: {}", message, ex);
                    }
                });
    }
}
