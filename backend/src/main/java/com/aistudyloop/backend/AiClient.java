package com.aistudyloop.backend;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class AiClient {
    private final RestClient restClient;
    private final ObjectMapper mapper;
    @Value("${ai.api-key}") private String apiKey;
    @Value("${ai.model}") private String model;

    JsonNode generate(String prompt, Map<String, Object> schema, String pdfBase64) {
        if (apiKey == null || apiKey.isBlank())
            throw new ApiFailure(HttpStatus.SERVICE_UNAVAILABLE, "Server is missing AI_API_KEY");
        try {
            var parts = new ArrayList<Map<String, Object>>();
            parts.add(Map.of("type", "text", "text", prompt));
            if (pdfBase64 != null) parts.add(Map.of("type", "file", "file", Map.of(
                    "filename", "material.pdf", "file_data", "data:application/pdf;base64," + pdfBase64)));
            // ponytail: some 9router adapters ignore response_format; keep the schema in the prompt and validate locally.
            var request = Map.of("model", model, "stream", false, "max_tokens", 65536, "messages", List.of(
                    Map.of("role", "system", "content", "Return ONLY a valid JSON object matching this schema. No markdown or extra text.\n" + mapper.writeValueAsString(schema)),
                    Map.of("role", "user", "content", parts)),
                    "response_format", Map.of("type", "json_schema", "json_schema", Map.of("name", "study_response", "schema", schema)));
            var response = restClient.post().uri("/chat/completions")
                    .headers(headers -> headers.setBearerAuth(apiKey)).contentType(MediaType.APPLICATION_JSON)
                    .body(request).retrieve().body(JsonNode.class);
            if (response == null) throw new IllegalArgumentException();
            var choice = response.path("choices").path(0);
            var content = choice.path("message").path("content");
            if (!"stop".equals(choice.path("finish_reason").asText()) || !content.isTextual() ||
                    !choice.path("message").path("refusal").asText("").isBlank()) throw new IllegalArgumentException();
            JsonNode result = mapper.reader().with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).readTree(content.textValue());
            if (result == null || !result.isObject()) throw new IllegalArgumentException();
            return result;
        } catch (RestClientException | JsonProcessingException | IllegalArgumentException error) {
            // Never forward upstream bodies or exception messages: they may contain credentials or documents.
            throw new ApiFailure(HttpStatus.BAD_GATEWAY, "AI service unavailable or returned invalid JSON; please retry");
        }
    }
}
