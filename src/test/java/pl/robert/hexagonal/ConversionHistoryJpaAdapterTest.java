package pl.robert.hexagonal;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import pl.robert.hexagonal.adapter.out.persistence.ConversionHistoryJpaAdapter;
import pl.robert.hexagonal.application.port.out.ConversionHistoryRepository;
import pl.robert.hexagonal.config.TestcontainersConfiguration;
import pl.robert.hexagonal.domain.model.ConversionRecord;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=validate")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({TestcontainersConfiguration.class, ConversionHistoryJpaAdapter.class})
class ConversionHistoryJpaAdapterTest {

    @Autowired ConversionHistoryRepository repository;
    @Autowired
    EntityManager em;

    private ConversionRecord record(String currency, Instant createdAt) {
        return new ConversionRecord(null, currency,
                new BigDecimal("100.00"), new BigDecimal("4.234500"),
                new BigDecimal("423.45"), createdAt);
    }

    @Test
    void savesRecordAndReadsBackAllFields() {
        ConversionRecord saved = repository.save(
                record("USD", Instant.parse("2026-12-01T10:00:00Z")));
        em.flush();
        em.clear(); // wymusza prawdziwy odczyt z bazy

        List<ConversionRecord> result = repository.findRecent(10);

        assertThat(saved.id()).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.getFirst())
                .usingRecursiveComparison()
                .withComparatorForType(BigDecimal::compareTo, BigDecimal.class)
                .isEqualTo(saved);
    }

    @Test
    void findRecentReturnsNewestFirstAndRespectsLimit() {
        repository.save(record("USD", Instant.parse("2026-12-01T10:00:00Z")));
        repository.save(record("EUR", Instant.parse("2026-12-03T10:00:00Z")));
        repository.save(record("GBP", Instant.parse("2026-12-02T10:00:00Z")));
        em.flush();
        em.clear();

        List<ConversionRecord> result = repository.findRecent(2);

        assertThat(result).extracting(ConversionRecord::currency)
                .containsExactly("EUR", "GBP");
    }
}
