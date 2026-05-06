package com.webroker.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.Data;

@Data
@Configuration
@ConfigurationProperties(prefix = "alpha-vantage")
public class AlphaVantageConfig {
    private String apiKey;
    private String baseUrl;

    @Bean
    public RestClient alphaVantageRestClient() {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
