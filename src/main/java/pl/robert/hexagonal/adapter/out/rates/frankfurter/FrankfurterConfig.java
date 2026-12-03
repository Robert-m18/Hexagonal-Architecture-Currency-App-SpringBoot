package pl.robert.hexagonal.adapter.out.rates.frankfurter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import pl.robert.hexagonal.application.port.out.ExchangeRateProvider;

@Configuration
public class FrankfurterConfig {

    @Bean
    @ConditionalOnProperty(name = "rates.provider", havingValue = "frankfurter")
    ExchangeRateProvider frankfuterExchangeRateProvider(RestClient.Builder builder,
                                                         @Value("${api.frankfurter.base-url}") String baseUrl) {
        return new FrankfurterExchangeAdapter(builder.baseUrl(baseUrl).build());

    }
}
