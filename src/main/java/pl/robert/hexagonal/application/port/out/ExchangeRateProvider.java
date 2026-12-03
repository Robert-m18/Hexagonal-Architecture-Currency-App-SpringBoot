package pl.robert.hexagonal.application.port.out;

import java.math.BigDecimal;


public interface ExchangeRateProvider {
    BigDecimal getRateToPln(String currency);
}
