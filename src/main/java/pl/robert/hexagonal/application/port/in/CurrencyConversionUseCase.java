package pl.robert.hexagonal.application.port.in;

import java.math.BigDecimal;

public interface CurrencyConversionUseCase {
    BigDecimal convertToPln(BigDecimal amount, String currency);
}
