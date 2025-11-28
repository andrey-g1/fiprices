package fi.haagahelia.fiprices.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Common HTTP client configuration for calling external APIs,
 * such as the ENTSO-E Transparency Platform.
 */
@Configuration
public class WebClientConfig {

    @Bean
    public WebClient.Builder webClientBuilder() {
        // Increase max in-memory size for large XML responses from ENTSO-E since it can be quite big
        ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(2 * 1024 * 1024) // 2 MB
                )
                .build();

        return WebClient.builder()
                .exchangeStrategies(strategies);
    }
}