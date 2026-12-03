package pl.robert.hexagonal.adapter.out.rates.nbp;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import pl.robert.hexagonal.application.port.out.ExchangeRateProvider;
import pl.robert.hexagonal.domain.exceptions.RateUnavailableException;
import pl.robert.hexagonal.domain.exceptions.UnknownCurrencyException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


public class NbpExchangeAdapter implements ExchangeRateProvider {

    private record NbpResponse(String table, String currency, String code, List<NbpRate> rates) {}
    private record NbpRate(String no, LocalDate effectiveDate, BigDecimal mid) {}


    private final RestClient restClient;

    public NbpExchangeAdapter(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public BigDecimal getRateToPln(String currencyCode) {
        try {
            NbpResponse response = restClient.get()
                    .uri("/exchangerates/rates/a/{code}/?format=json", currencyCode.toLowerCase())
                    .retrieve()
                    .body(NbpResponse.class);

            if (response == null || response.rates() == null || response.rates().isEmpty()) {
                throw new RateUnavailableException("Empty response from NBP for " + currencyCode);
            }
            return response.rates().getFirst().mid();
        }catch (HttpClientErrorException.NotFound e) {
            throw  new UnknownCurrencyException(currencyCode, e);
        } catch (RestClientException e) {
            throw new RateUnavailableException("Cannot fetch rate for " + currencyCode, e);
        }
    }
}
