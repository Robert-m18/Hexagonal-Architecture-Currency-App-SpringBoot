package pl.robert.hexagonal.application.port.service;

import org.springframework.stereotype.Service;
import pl.robert.hexagonal.application.port.in.CurrencyConversionUseCase;
import pl.robert.hexagonal.application.port.out.ExchangeRateProvider;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

@Service
public class CurrencyConversionService implements CurrencyConversionUseCase {
    private final ExchangeRateProvider exchangeRateProvider;

    public CurrencyConversionService(ExchangeRateProvider exchangeRateProvider) {
        this.exchangeRateProvider = exchangeRateProvider;
    }
    public BigDecimal convertToPln(BigDecimal amount, String currency) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (currency == null || !currency.matches("[A-Za-z]{3}")) {
            throw new IllegalArgumentException("Currency must be a 3-letter code");
        }
        String code = currency.toUpperCase(Locale.ROOT);
        BigDecimal rate = exchangeRateProvider.getRateToPln(code);
        return amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
}
