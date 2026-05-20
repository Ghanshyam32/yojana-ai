package com.ghanshyam.govt_scheme_project.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient geminiWebClient() {
        return WebClient.builder()
            .defaultHeader("Content-Type", "application/json")
            .codecs(config -> config.defaultCodecs()
                .maxInMemorySize(2 * 1024 * 1024)) // 2MB buffer for large responses
            .build();
    }
}