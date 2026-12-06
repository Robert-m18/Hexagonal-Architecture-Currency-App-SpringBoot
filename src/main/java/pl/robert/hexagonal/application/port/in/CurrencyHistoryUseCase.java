package pl.robert.hexagonal.application.port.in;

import pl.robert.hexagonal.domain.model.ConversionRecord;

import java.util.List;

public interface CurrencyHistoryUseCase {
  ConversionRecord save(ConversionRecord record);
  List<ConversionRecord> findRecent(int limit);
}
