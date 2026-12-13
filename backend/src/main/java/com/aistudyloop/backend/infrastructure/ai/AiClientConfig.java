package com.aistudyloop.backend.infrastructure.ai;

import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
class AiClientConfig {
    /** 10 s to connect, 120 s for the AI to answer. */
    @Bean
    RestClient aiRestClient(RestClient.Builder builder, @Value("${ai.base-url}") String baseUrl) {
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build());
        factory.setReadTimeout(Duration.ofSeconds(120));
        return builder.baseUrl(baseUrl).requestFactory(factory).build();
    }
}
