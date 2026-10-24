package com.esprit.tn.bankassistant;

import org.springframework.boot.restclient.RestClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.time.Duration;

@Configuration
public class OllamaHttpClientConfig {

    @Bean
    RestClientCustomizer ollamaReadTimeoutCustomizer() {
        return builder -> {
            SimpleClientHttpRequestFactory requestFactory =
                    new SimpleClientHttpRequestFactory();
            requestFactory.setConnectTimeout(Duration.ofSeconds(10));
            requestFactory.setReadTimeout(Duration.ofSeconds(180));
            builder.requestFactory(requestFactory);
        };
    }
}
