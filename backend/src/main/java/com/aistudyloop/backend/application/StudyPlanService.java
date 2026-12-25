package com.aistudyloop.backend.application;

import com.aistudyloop.backend.domain.ExplainRequest;
import com.aistudyloop.backend.domain.InvalidStudyResponseException;
import com.aistudyloop.backend.domain.StudyPlanRequest;
import com.aistudyloop.backend.domain.StudyResponseRules;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Use cases: generate a roadmap and explain a wrong answer. Every AI answer is validated before it is returned. */
@Service
@RequiredArgsConstructor
public class StudyPlanService {
    static final int CHUNK_DAYS = 3;
    private static final int MAX_PARALLEL_CHUNKS = 10;
    private static final int CHUNK_ATTEMPTS = 2;

    private final AiGateway ai;
    private final ObjectMapper mapper;

    public JsonNode createPlan(StudyPlanRequest request) {
        return createPlan(request, event -> {});
    }

    public JsonNode createPlan(StudyPlanRequest request, Consumer<Map<String, Object>> onEvent) {
        if (request.days() <= CHUNK_DAYS) {
            onEvent.accept(Map.of("type", "stage", "stage", "writing", "totalDays", request.days(), "completedDays", 0));
            var result = ai.generateJson(StudyPrompts.plan(request, mapper), StudyPrompts.PLAN_SCHEMA, request.pdfBase64());
            StudyResponseRules.requireValidPlan(result, request.days());
            return result;
        }
        return createChunkedPlan(request, onEvent);
    }

    public JsonNode explainMistake(ExplainRequest request) {
        var result = ai.generateJson(StudyPrompts.explanation(request, mapper), StudyPrompts.EXPLANATION_SCHEMA, null);
        StudyResponseRules.requireExplanation(result);
        return result;
    }

    // Long plans exceed a single AI call timeout; generate a compact outline first, then fill 3-day chunks in parallel.
    // shortcut: 61-90 day plans run 3 waves of up to 10 parallel chunks and may still approach the 140s mobile call timeout.
    private JsonNode createChunkedPlan(StudyPlanRequest request, Consumer<Map<String, Object>> onEvent) {
        onEvent.accept(Map.of("type", "stage", "stage", "outline", "totalDays", request.days(), "completedDays", 0));
        var outline = generateOutline(request);
        var topics = new ArrayList<String>(outline.size());
        outline.forEach(item -> topics.add(item.path("topic").asText()));
        onEvent.accept(Map.of("type", "outline", "totalDays", request.days(), "topics", topics));

        var ranges = dayRanges(request.days());
        var completedDays = new AtomicInteger();
        var pool = Executors.newFixedThreadPool(Math.min(ranges.size(), MAX_PARALLEL_CHUNKS));
        try {
            List<Future<JsonNode>> futures = ranges.stream()
                    .map(range -> pool.submit(() -> {
                        var chunk = generateChunk(request, range[0], range[1], outline);
                        int done = completedDays.addAndGet(range[1] - range[0] + 1);
                        onEvent.accept(Map.of("type", "chunk", "fromDay", range[0], "toDay", range[1],
                                "completedDays", done, "totalDays", request.days()));
                        return chunk;
                    }))
                    .toList();
            var merged = mergeChunks(futures, request.days());
            onEvent.accept(Map.of("type", "stage", "stage", "finalizing", "totalDays", request.days(), "completedDays", request.days()));
            return merged;
        } finally {
            pool.shutdownNow();
        }
    }

    private JsonNode generateOutline(StudyPlanRequest request) {
        var outline = ai.generateJson(StudyPrompts.outline(request, mapper), StudyPrompts.OUTLINE_SCHEMA, request.pdfBase64());
        StudyResponseRules.requireValidOutline(outline, request.days());
        return outline.path("outline");
    }

    private JsonNode generateChunk(StudyPlanRequest request, int fromDay, int toDay, JsonNode outline) {
        RuntimeException last = null;
        for (int attempt = 0; attempt < CHUNK_ATTEMPTS; attempt++) {
            try {
                var chunk = ai.generateJson(StudyPrompts.planChunk(request, fromDay, toDay, outline, mapper),
                        StudyPrompts.PLAN_SCHEMA, request.pdfBase64());
                StudyResponseRules.requireValidPlanRange(chunk, fromDay, toDay);
                return chunk;
            } catch (AiException error) {
                if (!error.isConfigured()) throw error;
                last = error;
            } catch (InvalidStudyResponseException error) {
                last = error;
            }
        }
        throw last;
    }

    private JsonNode mergeChunks(List<Future<JsonNode>> futures, int totalDays) {
        var merged = mapper.createObjectNode();
        var plan = merged.putArray("plan");
        var quizzes = merged.putArray("quizzes");
        for (var future : futures) {
            var chunk = await(future);
            chunk.path("plan").forEach(plan::add);
            chunk.path("quizzes").forEach(quizzes::add);
        }
        StudyResponseRules.requireValidPlan(merged, totalDays);
        return merged;
    }

    private static List<int[]> dayRanges(int totalDays) {
        var ranges = new ArrayList<int[]>();
        for (int start = 1; start <= totalDays; start += CHUNK_DAYS) {
            ranges.add(new int[]{start, Math.min(start + CHUNK_DAYS - 1, totalDays)});
        }
        return ranges;
    }

    private static JsonNode await(Future<JsonNode> future) {
        try {
            return future.get();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw AiException.unavailable();
        } catch (ExecutionException failed) {
            if (failed.getCause() instanceof RuntimeException runtime) throw runtime;
            throw AiException.unavailable();
        }
    }
}
