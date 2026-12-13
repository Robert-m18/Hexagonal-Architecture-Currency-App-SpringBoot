package pl.robert.hexagonal.application.port.out;

import pl.robert.hexagonal.domain.model.ConversionRecord;

public interface ConversionEventPublisher {
    void publish(ConversionRecord record);
}
