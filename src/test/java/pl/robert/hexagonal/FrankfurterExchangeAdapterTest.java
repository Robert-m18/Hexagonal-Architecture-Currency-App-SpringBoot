package pl.robert.hexagonal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import pl.robert.hexagonal.adapter.out.rates.frankfurter.FrankfurterExchangeAdapter;
import pl.robert.hexagonal.domain.exceptions.RateUnavailableException;
import pl.robert.hexagonal.domain.exceptions.UnknownCurrencyException;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class FrankfurterExchangeAdapterTest {

    private MockRestServiceServer server;
    private FrankfurterExchangeAdapter adapter;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://test");
        server = MockRestServiceServer.bindTo(builder).build();
        adapter = new FrankfurterExchangeAdapter(builder.build());
    }

    @Test
    void parsesRate() {
        server.expect(requestTo("http://test/rate/EUR/PLN"))
                .andRespond(withSuccess("""
                      {"date":"2026-12-02","base":"EUR","quote":"PLN","rate":4.2315}
                      """, MediaType.APPLICATION_JSON));

        assertThat(adapter.getRateToPln("EUR")).isEqualByComparingTo("4.2315");
        server.verify();
    }

    @Test
    void unprocessableEntityMapsToUnknownCurrency() {
        server.expect(requestTo("http://test/rate/XYZ/PLN"))
                .andRespond(withStatus(HttpStatus.UNPROCESSABLE_CONTENT));

        assertThatThrownBy(() -> adapter.getRateToPln("XYZ"))
                .isInstanceOf(UnknownCurrencyException.class);
    }

    @Test
    void notFoundMapsToUnknownCurrency() {
        server.expect(requestTo("http://test/rate/XYZ/PLN"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> adapter.getRateToPln("XYZ"))
                .isInstanceOf(UnknownCurrencyException.class);
    }

    @Test
    void serverErrorMapsToRateUnavailable() {
        server.expect(requestTo("http://test/rate/EUR/PLN"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> adapter.getRateToPln("EUR"))
                .isInstanceOf(RateUnavailableException.class);
    }

    @Test
    void missingRateMapsToRateUnavailable() {
        server.expect(requestTo("http://test/rate/EUR/PLN"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> adapter.getRateToPln("EUR"))
                .isInstanceOf(RateUnavailableException.class);
    }
}
