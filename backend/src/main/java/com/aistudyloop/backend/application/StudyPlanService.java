package com.aistudyloop.backend.application;

import com.aistudyloop.backend.domain.ExplainRequest;
import com.aistudyloop.backend.domain.Explanation;
import com.aistudyloop.backend.domain.InvalidStudyResponseException;
import com.aistudyloop.backend.domain.PlanOutline;
import com.aistudyloop.backend.domain.StudyPlan;
import com.aistudyloop.backend.domain.StudyPlanRequest;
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

    public StudyPlan createPlan(StudyPlanRequest request) {
        return createPlan(request, event -> {});
    }

    public StudyPlan createPlan(StudyPlanRequest request, Consumer<Map<String, Object>> onEvent) {
        if (!request.isAutoDays() && request.days() <= CHUNK_DAYS) {
            onEvent.accept(Map.of("type", "stage", "stage", "writing", "totalDays", request.days(), "completedDays", 0));
            var plan = StudyResponseParser.plan(
                    ai.generateJson(StudyPrompts.plan(request, mapper), StudyPrompts.PLAN_SCHEMA, request.pdfBase64()));
            plan.requireDays(1, request.days());
            return plan;
        }
        return createChunkedPlan(request, onEvent);
    }

    public Explanation explainMistake(ExplainRequest request) {
        return StudyResponseParser.explanation(
                ai.generateJson(StudyPrompts.explanation(request, mapper), StudyPrompts.EXPLANATION_SCHEMA, null));
    }

    // Long plans exceed a single AI call timeout; generate a compact outline first, then fill 3-day chunks in parallel.
    // shortcut: 61-90 day plans run 3 waves of up to 10 parallel chunks and may still approach the 140s mobile call timeout.
    private StudyPlan createChunkedPlan(StudyPlanRequest request, Consumer<Map<String, Object>> onEvent) {
        int initialTotal = request.isAutoDays() ? 0 : request.days();
        onEvent.accept(Map.of("type", "stage", "stage", "outline", "totalDays", initialTotal, "completedDays", 0));
        var outline = generateOutline(request);
        int totalDays = outline.topics().size();
        var topics = outline.topics().stream().map(PlanOutline.Topic::topic).toList();
        onEvent.accept(Map.of("type", "outline", "totalDays", totalDays, "topics", topics));

        var ranges = dayRanges(totalDays);
        var completedDays = new AtomicInteger();
        var pool = Executors.newFixedThreadPool(Math.min(ranges.size(), MAX_PARALLEL_CHUNKS));
        try {
            List<Future<StudyPlan>> futures = ranges.stream()
                    .map(range -> pool.submit(() -> {
                        var chunk = generateChunk(request, range[0], range[1], outline);
                        int done = completedDays.addAndGet(range[1] - range[0] + 1);
                        onEvent.accept(Map.of("type", "chunk", "fromDay", range[0], "toDay", range[1],
                                "completedDays", done, "totalDays", totalDays));
                        return chunk;
                    }))
                    .toList();
            var merged = mergeChunks(futures, totalDays);
            onEvent.accept(Map.of("type", "stage", "stage", "finalizing", "totalDays", totalDays, "completedDays", totalDays));
            return merged;
        } finally {
            pool.shutdownNow();
        }
    }

    private PlanOutline generateOutline(StudyPlanRequest request) {
        var outline = StudyResponseParser.outline(
                ai.generateJson(StudyPrompts.outline(request, mapper), StudyPrompts.OUTLINE_SCHEMA, request.pdfBase64()));
        if (request.isAutoDays()) outline.requireDaysUpTo(StudyPlanRequest.MAX_DAYS);
        else outline.requireDays(request.days());
        return outline;
    }

    private StudyPlan generateChunk(StudyPlanRequest request, int fromDay, int toDay, PlanOutline outline) {
        RuntimeException last = null;
        for (int attempt = 0; attempt < CHUNK_ATTEMPTS; attempt++) {
            try {
                var chunk = StudyResponseParser.plan(ai.generateJson(
                        StudyPrompts.planChunk(request, fromDay, toDay, outline, mapper), StudyPrompts.PLAN_SCHEMA, request.pdfBase64()));
                chunk.requireDays(fromDay, toDay);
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

    private StudyPlan mergeChunks(List<Future<StudyPlan>> futures, int totalDays) {
        var merged = StudyPlan.merge(futures.stream().map(StudyPlanService::await).toList());
        merged.requireDays(1, totalDays);
        return merged;
    }

    private static List<int[]> dayRanges(int totalDays) {
        var ranges = new ArrayList<int[]>();
        for (int start = 1; start <= totalDays; start += CHUNK_DAYS) {
            ranges.add(new int[]{start, Math.min(start + CHUNK_DAYS - 1, totalDays)});
        }
        return ranges;
    }

    private static StudyPlan await(Future<StudyPlan> future) {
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
