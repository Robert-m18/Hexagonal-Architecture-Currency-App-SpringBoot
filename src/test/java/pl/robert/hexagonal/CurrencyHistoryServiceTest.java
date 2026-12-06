package pl.robert.hexagonal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.robert.hexagonal.application.port.out.ConversionHistoryRepository;
import pl.robert.hexagonal.application.port.service.CurrencyHistoryService;
import pl.robert.hexagonal.domain.model.ConversionRecord;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CurrencyHistoryServiceTest {

    @Mock
    ConversionHistoryRepository repository;

    private CurrencyHistoryService service;

    private static final Instant NOW = Instant.parse("2026-12-06T10:00:00Z");

    @BeforeEach
    void setUp(){
        service = new CurrencyHistoryService(repository, Clock.fixed(NOW, ZoneOffset.UTC));
    }


    @Test
    void saveSetsCreatedFromClock(){
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        ConversionRecord record = new ConversionRecord(null, "USD",
                new BigDecimal("100.00"),
                new BigDecimal("4.234500"),
                new BigDecimal("423.45"), Instant.EPOCH);

        ConversionRecord saved = service.save(record);
        assertThat(saved.createdAt()).isEqualTo(NOW);
        assertThat(saved.currency()).isNotNull();
        assertThat(saved.amount()).isNotNull();
        assertThat(saved.rate()).isNotNull();
        assertThat(saved.resultPln()).isNotNull();

    }

}
