package ru.drip.spring.reports.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class ReportsClientConfig {
    @Bean
    RestClient financeRestClient(@Value("${finance-service.url}") String financeServiceUrl) {
        return RestClient.builder().baseUrl(financeServiceUrl).build();
    }
}
