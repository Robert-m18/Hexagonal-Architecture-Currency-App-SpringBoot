package pl.robert.hexagonal.adapter.out.rates.frankfurter;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import pl.robert.hexagonal.application.port.out.ExchangeRateProvider;
import pl.robert.hexagonal.domain.exceptions.RateUnavailableException;
import pl.robert.hexagonal.domain.exceptions.UnknownCurrencyException;

import java.math.BigDecimal;
import java.time.LocalDate;

public class FrankfurterExchangeAdapter implements ExchangeRateProvider {

    private record FrankfurterRate(LocalDate date, String base, String quote, BigDecimal rate) {}

    private final RestClient restClient;

    public FrankfurterExchangeAdapter(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public BigDecimal getRateToPln(String currencyCode) {
        try {
            FrankfurterRate response = restClient.get()
                    .uri("/rate/{base}/PLN", currencyCode)
                    .retrieve()
                    .body(FrankfurterRate.class);

            if (response == null || response.rate() == null) {
                throw new RateUnavailableException("Empty response from Frankfurter for " + currencyCode);
            }
            return response.rate();
        } catch (HttpClientErrorException.NotFound | HttpClientErrorException.UnprocessableContent e) {
            throw new UnknownCurrencyException(currencyCode, e);
        } catch (RestClientException e) {
            throw new RateUnavailableException("Cannot fetch rate for " + currencyCode, e);
        }
    }
}
