package com.aistudyloop.backend;

import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@SpringBootApplication
// ponytail: single-user local backend; add authentication and quotas before exposing it to multiple users.
public class StudyLoopApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudyLoopApplication.class, args);
    }

    @Bean
    RestClient aiRestClient(RestClient.Builder builder, @Value("${ai.base-url}") String baseUrl) {
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10)).build());
        factory.setReadTimeout(Duration.ofSeconds(120));
        return builder.baseUrl(baseUrl).requestFactory(factory).build();
    }
}
