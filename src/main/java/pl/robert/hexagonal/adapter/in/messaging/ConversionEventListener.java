package pl.robert.hexagonal.adapter.in.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;


public interface ConversionEventListener {
    public void onConversion(String message);
}
