package pl.robert.hexagonal.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;
import pl.robert.hexagonal.application.port.in.HandleConversionEventUseCase;

import java.time.Clock;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConversionEventService implements HandleConversionEventUseCase {

    private final Clock clock;

    @Override
    public void handle(ConversionEventCommand event) {
        log.info("[{}] Handling conversion event: {}", LocalDateTime.now(clock), event.message());
    }
}
