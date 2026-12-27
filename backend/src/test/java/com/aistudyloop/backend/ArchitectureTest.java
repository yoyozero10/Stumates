package com.aistudyloop.backend;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Keeps the layers of ARCHITECTURE.md apart: fails when a file imports from a layer it must not know. */
class ArchitectureTest {
    private static final Path ROOT = Path.of("src/main/java/com/aistudyloop/backend");

    private static List<String> violations(String folder, String... forbidden) throws IOException {
        try (var files = Files.walk(ROOT.resolve(folder))) {
            var sources = files.filter(file -> file.toString().endsWith(".java")).toList();
            assertFalse(sources.isEmpty(), "No sources in " + folder);
            var found = new java.util.ArrayList<String>();
            for (var file : sources) {
                Files.readAllLines(file).stream()
                        .filter(line -> Stream.of(forbidden).anyMatch(name -> line.matches("import (static )?" + name.replace(".", "\\.") + ".*")))
                        .forEach(line -> found.add(file.getFileName() + ": " + line));
            }
            return found;
        }
    }

    @Test void domainIsPlainJava() throws IOException {
        assertEquals(List.of(), violations("domain", "org.springframework.", "com.fasterxml.",
                "com.aistudyloop.backend.api", "com.aistudyloop.backend.application", "com.aistudyloop.backend.infrastructure"));
    }

    @Test void applicationDoesNotKnowHttpOrInfrastructure() throws IOException {
        assertEquals(List.of(), violations("application", "org.springframework.web", "org.springframework.http",
                "com.aistudyloop.backend.api", "com.aistudyloop.backend.infrastructure"));
    }

    @Test void apiDoesNotKnowInfrastructure() throws IOException {
        assertEquals(List.of(), violations("api", "com.aistudyloop.backend.infrastructure"));
    }
}
