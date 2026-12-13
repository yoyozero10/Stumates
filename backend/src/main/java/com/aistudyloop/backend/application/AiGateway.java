package com.aistudyloop.backend.application;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;

/** Port to the AI provider. Implementations return a JSON object or throw an {@link AiException}. */
public interface AiGateway {
    /**
     * @param schema    JSON Schema the answer must follow
     * @param pdfBase64 optional PDF sent with the prompt, or null
     */
    JsonNode generateJson(String prompt, Map<String, Object> schema, String pdfBase64);
}
