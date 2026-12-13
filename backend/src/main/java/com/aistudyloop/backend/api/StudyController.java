package com.aistudyloop.backend.api;

import com.aistudyloop.backend.application.StudyPlanService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** HTTP endpoints used by the Android app. Errors are JSON {@code {"error": "..."}} (see {@link ApiExceptionHandler}). */
@RestController
@RequiredArgsConstructor
public class StudyController {
    private final StudyPlanService service;

    /** Body: goal, timeframe ("N days"), optional material, pdfBase64, level, minutesPerDay. Returns {plan, quizzes}. */
    @PostMapping("/api/generate")
    JsonNode generate(@RequestBody JsonNode body) {
        return service.createPlan(StudyRequestParser.planRequest(body));
    }

    /** Body: question, userAnswer, correctAnswer, context. Returns {explanation}. */
    @PostMapping("/api/explain")
    JsonNode explain(@RequestBody JsonNode body) {
        return service.explainMistake(StudyRequestParser.explainRequest(body));
    }
}
