package com.aistudyloop.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Packages: {@code api} (HTTP), {@code application} (use cases, AI port), {@code domain} (requests and
 * response rules), {@code infrastructure} (9router client).
 */
@SpringBootApplication
// Single-user local backend: add authentication and quotas before exposing it to multiple users.
public class StudyLoopApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudyLoopApplication.class, args);
    }
}
