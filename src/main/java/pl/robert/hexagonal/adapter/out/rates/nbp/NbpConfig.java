package pl.robert.hexagonal.adapter.out.rates.nbp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import pl.robert.hexagonal.application.port.out.ExchangeRateProvider;

@Configuration
@ConditionalOnProperty(name = "rates.provider", havingValue = "nbp", matchIfMissing = true)
class NbpConfig {

    @Bean
    ExchangeRateProvider nbpExchangeRateProvider(RestClient.Builder builder,
                                                 @Value("${api.nbp.base-url}") String baseUrl) {
        return new NbpExchangeAdapter(builder.baseUrl(baseUrl).build());
    }
}
