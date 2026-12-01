package com.example.auth_api.configuration;

import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class DataApiClientConfig {

    @Bean
    RestClient dataApiRestClient(AppProperties props) {

        var settings = HttpClientSettings.defaults()
                .withConnectTimeout(Duration.ofSeconds(3))
                .withReadTimeout(Duration.ofSeconds(5));

        return RestClient.builder()
                .baseUrl(props.dataApi().url())
                .requestFactory(
                        ClientHttpRequestFactoryBuilder.detect().build(settings)
                )
                .defaultHeader("X-Internal-Token", props.dataApi().internalToken())
                .build();
    }
}