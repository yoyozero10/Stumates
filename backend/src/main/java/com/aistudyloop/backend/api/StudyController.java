package com.aistudyloop.backend.api;

import com.aistudyloop.backend.application.AiException;
import com.aistudyloop.backend.application.StudyPlanService;
import com.aistudyloop.backend.domain.Explanation;
import com.aistudyloop.backend.domain.InvalidStudyResponseException;
import com.aistudyloop.backend.domain.StudyPlan;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

/** HTTP endpoints used by the Android app. Errors are JSON {@code {"error": "..."}} (see {@link ApiExceptionHandler}). */
@RestController
@RequiredArgsConstructor
public class StudyController {
    private static final MediaType NDJSON = MediaType.parseMediaType("application/x-ndjson");

    private final StudyPlanService service;
    private final ObjectMapper mapper;

    /** Body: goal, timeframe ("N days"), optional material, pdfBase64, level, minutesPerDay. Returns {plan, quizzes}. */
    @PostMapping("/api/generate")
    StudyPlan generate(@RequestBody JsonNode body) {
        return service.createPlan(StudyRequestParser.planRequest(body));
    }

    /** Same input as /api/generate; streams NDJSON progress lines ending with {type:"result", plan, quizzes} or {type:"error", error}. */
    @PostMapping("/api/generate-stream")
    ResponseEntity<StreamingResponseBody> generateStream(@RequestBody JsonNode body) {
        var request = StudyRequestParser.planRequest(body);
        StreamingResponseBody stream = out -> {
            var lock = new Object();
            try {
                var result = service.createPlan(request, event -> writeEvent(out, lock, event));
                writeEvent(out, lock, Map.of("type", "result", "plan", result.plan(), "quizzes", result.quizzes()));
            } catch (AiException | InvalidStudyResponseException error) {
                writeEvent(out, lock, Map.of("type", "error", "error", error.getMessage()));
            } catch (RuntimeException error) {
                writeEvent(out, lock, Map.of("type", "error", "error", "Internal server error"));
            }
        };
        return ResponseEntity.ok().contentType(NDJSON).body(stream);
    }

    /** Body: question, userAnswer, correctAnswer, context. Returns {explanation}. */
    @PostMapping("/api/explain")
    Explanation explain(@RequestBody JsonNode body) {
        return service.explainMistake(StudyRequestParser.explainRequest(body));
    }

    private void writeEvent(OutputStream out, Object lock, Object payload) {
        synchronized (lock) {
            try {
                out.write(mapper.writeValueAsBytes(payload));
                out.write('\n');
                out.flush();
            } catch (IOException error) {
                throw new UncheckedIOException(error);
            }
        }
    }
}
