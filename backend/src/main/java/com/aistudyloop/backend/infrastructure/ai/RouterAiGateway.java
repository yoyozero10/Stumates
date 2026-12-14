package com.aistudyloop.backend.infrastructure.ai;

import com.aistudyloop.backend.application.AiException;
import com.aistudyloop.backend.application.AiGateway;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** {@link AiGateway} over 9router's OpenAI-compatible Chat Completions API. */
@Component
@RequiredArgsConstructor
public class RouterAiGateway implements AiGateway {
    private static final int MAX_TOKENS = 65536;

    private final RestClient restClient;
    private final ObjectMapper mapper;
    @Value("${ai.api-key}") private String apiKey;
    @Value("${ai.model}") private String model;

    @Override
    public JsonNode generateJson(String prompt, Map<String, Object> schema, String pdfBase64) {
        if (apiKey == null || apiKey.isBlank()) throw AiException.notConfigured();
        try {
            var response = restClient.post().uri("/chat/completions")
                    .headers(headers -> headers.setBearerAuth(apiKey))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request(prompt, schema, pdfBase64))
                    .retrieve()
                    .body(JsonNode.class);
            return parseAnswer(response);
        } catch (RestClientException | JsonProcessingException | IllegalArgumentException error) {
            // Never forward upstream bodies or exception messages: they may contain credentials or documents.
            throw AiException.unavailable();
        }
    }

    private Map<String, Object> request(String prompt, Map<String, Object> schema, String pdfBase64) throws JsonProcessingException {
        var parts = new ArrayList<Map<String, Object>>();
        parts.add(Map.of("type", "text", "text", prompt));
        if (pdfBase64 != null) parts.add(Map.of("type", "file", "file", Map.of(
                "filename", "material.pdf", "file_data", "data:application/pdf;base64," + pdfBase64)));
        // Some 9router adapters ignore response_format, so the schema is also in the system prompt and validated locally.
        var system = "Return ONLY a valid JSON object matching this schema. No markdown or extra text.\n" + mapper.writeValueAsString(schema);
        return Map.of("model", model, "stream", false, "max_tokens", MAX_TOKENS,
                "messages", List.of(Map.of("role", "system", "content", system), Map.of("role", "user", "content", parts)),
                "response_format", Map.of("type", "json_schema", "json_schema", Map.of("name", "study_response", "schema", schema)));
    }

    /** Accepts only a complete ("stop"), non-refused answer whose content is a single JSON object. */
    private JsonNode parseAnswer(JsonNode response) throws JsonProcessingException {
        if (response == null) throw new IllegalArgumentException();
        var choice = response.path("choices").path(0);
        var message = choice.path("message");
        var content = message.path("content");
        if (!"stop".equals(choice.path("finish_reason").asText()) || !content.isTextual() ||
                !message.path("refusal").asText("").isBlank()) throw new IllegalArgumentException();
        JsonNode result = mapper.reader().with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).readTree(content.textValue());
        if (result == null || !result.isObject()) throw new IllegalArgumentException();
        return result;
    }
}
