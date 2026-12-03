package pl.robert.hexagonal.application.port.out;

import pl.robert.hexagonal.domain.model.ConversionRecord;

import java.util.List;


public interface ConversionHistoryRepository {
    ConversionRecord save(ConversionRecord record);
    List<ConversionRecord> findRecent(int limit);
}
