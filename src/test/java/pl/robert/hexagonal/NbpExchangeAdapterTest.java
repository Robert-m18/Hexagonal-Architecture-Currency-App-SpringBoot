package pl.robert.hexagonal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import pl.robert.hexagonal.adapter.out.rates.nbp.NbpExchangeAdapter;
import pl.robert.hexagonal.domain.exceptions.RateUnavailableException;
import pl.robert.hexagonal.domain.exceptions.UnknownCurrencyException;

import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class NbpExchangeAdapterTest {

    private MockRestServiceServer server;
    private NbpExchangeAdapter adapter;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://test");
        server = MockRestServiceServer.bindTo(builder).build();   // bindTo PRZED build()
        adapter = new NbpExchangeAdapter(builder.build());
    }

    @Test
    void parsesRateFromNbpResponse() {
        String json = """
                {"table":"A","currency":"euro","code":"EUR",
                 "rates":[{"no":"234/A/NBP/2026","effectiveDate":"2026-12-02","mid":4.4320}]}
                """;
        server.expect(requestTo("http://test/exchangerates/rates/a/eur/?format=json"))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        BigDecimal rate = adapter.getRateToPln("EUR");

        assertThat(rate).isEqualByComparingTo("4.4320");
        server.verify();
    }

    @Test
    void notFoundMapsToUnknownCurrency() {
        server.expect(requestTo("http://test/exchangerates/rates/a/xyz/?format=json"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> adapter.getRateToPln("XYZ"))
                .isInstanceOf(UnknownCurrencyException.class);
    }

    @Test
    void serverErrorMapsToRateUnavailable() {
        server.expect(requestTo("http://test/exchangerates/rates/a/eur/?format=json"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> adapter.getRateToPln("EUR"))
                .isInstanceOf(RateUnavailableException.class);
    }

    @Test
    void emptyRatesMapsToRateUnavailable() {
        server.expect(requestTo("http://test/exchangerates/rates/a/eur/?format=json"))
                .andRespond(withSuccess("""
                      {"table":"A","currency":"euro","code":"EUR","rates":[]}
                      """, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> adapter.getRateToPln("EUR"))
                .isInstanceOf(RateUnavailableException.class);
    }
}
