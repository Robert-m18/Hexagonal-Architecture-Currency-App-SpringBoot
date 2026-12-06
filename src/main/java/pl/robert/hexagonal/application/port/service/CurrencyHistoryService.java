package pl.robert.hexagonal.application.port.service;



import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.robert.hexagonal.application.port.in.CurrencyHistoryUseCase;
import pl.robert.hexagonal.application.port.out.ConversionHistoryRepository;
import pl.robert.hexagonal.domain.model.ConversionRecord;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class CurrencyHistoryService implements CurrencyHistoryUseCase {

    private final ConversionHistoryRepository conversionHistoryRepository;
    private final Clock clock;

    public CurrencyHistoryService(ConversionHistoryRepository conversionHistoryRepository, Clock clock) {
        this.conversionHistoryRepository = conversionHistoryRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ConversionRecord save(ConversionRecord record) {
        ConversionRecord cRecord = new ConversionRecord(
                record.id(),
                record.currency(),
                record.amount(),
                record.rate(),
                record.resultPln(),
                Instant.now(clock)
        );
        return conversionHistoryRepository.save(cRecord);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConversionRecord> findRecent(int limit) {
        return conversionHistoryRepository.findRecent(limit);
    }
}
