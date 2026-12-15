package pl.robert.hexagonal.adapter.in.messaging.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import pl.robert.hexagonal.adapter.in.messaging.ConversionEventListener;
import pl.robert.hexagonal.application.port.in.HandleConversionEventUseCase;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaConversionEventListener implements ConversionEventListener {

    private final HandleConversionEventUseCase handleConversionEventUseCase;

    @KafkaListener(
            topics = "${messaging.kafka.topic:currency.conversions}",
            groupId = "${spring.kafka.consumer.group-id}")
    public void onConversion(String message) {
        handleConversionEventUseCase.handle(new HandleConversionEventUseCase.ConversionEventCommand(message));
    }
}
