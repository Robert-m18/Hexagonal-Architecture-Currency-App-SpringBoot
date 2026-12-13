package pl.robert.hexagonal.application.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import pl.robert.hexagonal.application.port.in.CurrencyConversionUseCase;
import pl.robert.hexagonal.application.port.in.CurrencyHistoryUseCase;
import pl.robert.hexagonal.application.port.out.ConversionEventPublisher;
import pl.robert.hexagonal.application.port.out.ExchangeRateProvider;
import pl.robert.hexagonal.domain.model.ConversionRecord;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

@Service
public class CurrencyConversionService implements CurrencyConversionUseCase {
    private final ExchangeRateProvider exchangeRateProvider;
    private final CurrencyHistoryUseCase currencyHistoryUseCase; // <--- Wstrzykujesz drugi serwis (przez port)
    private final ConversionEventPublisher eventPublisher;
    public CurrencyConversionService(ExchangeRateProvider exchangeRateProvider,
                                     CurrencyHistoryUseCase currencyHistoryUseCase,
                                     ConversionEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
        this.exchangeRateProvider = exchangeRateProvider;
        this.currencyHistoryUseCase = currencyHistoryUseCase;
    }

    @Override
    public BigDecimal convertToPln(BigDecimal amount, String currency) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (currency == null || !currency.matches("[A-Za-z]{3}")) {
            throw new IllegalArgumentException("Currency must be a 3-letter code");
        }
        String code = currency.toUpperCase(Locale.ROOT);
        BigDecimal rate = exchangeRateProvider.getRateToPln(code);
        BigDecimal result = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        ConversionRecord conversionRecord = new ConversionRecord(
                null, code, amount, rate, result, null
        );
        // Od razu tutaj zapisujesz do historii! Masz pod ręką rate, amount i result:
        currencyHistoryUseCase.save(conversionRecord);

        eventPublisher.publish(conversionRecord);

        return result;
    }
}

