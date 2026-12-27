package com.aistudyloop.backend.application;

import com.aistudyloop.backend.domain.InvalidStudyResponseException;
import com.aistudyloop.backend.domain.StudyPlanRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StudyPlanServiceTest {
    private static final Pattern RANGE = Pattern.compile("từ (\\d+) đến (\\d+)");
    private final ObjectMapper mapper = new ObjectMapper();

    @Test void shortPlanUsesSingleCallWithoutOutline() {
        var calls = new AtomicInteger();
        var events = new CopyOnWriteArrayList<Map<String, Object>>();
        var service = new StudyPlanService((prompt, schema, pdf) -> {
            calls.incrementAndGet();
            return validChunk(1, 3);
        }, mapper);

        var result = service.createPlan(new StudyPlanRequest("Learn Python", "", 3, null, "Basic", 25), events::add);
        assertEquals(1, calls.get());
        assertEquals(3, result.plan().size());
        assertEquals(3, result.quizzes().size());
        assertEquals(List.of("stage"), events.stream().map(e -> e.get("type")).toList());
    }

    @Test void longPlanGeneratesOutlineEmitsProgressAndMergesChunksInOrder() {
        var outlineCalls = new AtomicInteger();
        var chunkCalls = new AtomicInteger();
        var events = new CopyOnWriteArrayList<Map<String, Object>>();
        var service = new StudyPlanService((prompt, schema, pdf) -> {
            if (schema == StudyPrompts.OUTLINE_SCHEMA) {
                outlineCalls.incrementAndGet();
                return validOutline(8);
            }
            chunkCalls.incrementAndGet();
            var match = RANGE.matcher(prompt);
            assertTrue(match.find(), "Chunk prompt must contain day range");
            return validChunk(Integer.parseInt(match.group(1)), Integer.parseInt(match.group(2)));
        }, mapper);

        var result = service.createPlan(new StudyPlanRequest("Learn Python", "", 8, null, "Basic", 25), events::add);
        assertEquals(1, outlineCalls.get());
        assertEquals(3, chunkCalls.get());
        assertEquals(8, result.plan().size());
        assertEquals(8, result.quizzes().size());
        for (int i = 0; i < 8; i++) {
            assertEquals(i + 1, result.plan().get(i).day());
            assertEquals(i + 1, result.quizzes().get(i).day());
        }
        var types = events.stream().map(e -> e.get("type")).toList();
        assertEquals(List.of("stage", "outline", "chunk", "chunk", "chunk", "stage"), types);
    }

    @Test void autoDaysLetsAiChooseOutlineLengthAndGeneratesChunks() {
        var events = new CopyOnWriteArrayList<Map<String, Object>>();
        var service = new StudyPlanService((prompt, schema, pdf) -> {
            if (schema == StudyPrompts.OUTLINE_SCHEMA) return validOutline(5);
            var match = RANGE.matcher(prompt);
            assertTrue(match.find(), "Chunk prompt must contain day range");
            return validChunk(Integer.parseInt(match.group(1)), Integer.parseInt(match.group(2)));
        }, mapper);

        var result = service.createPlan(new StudyPlanRequest("Learn Python", "", null, null, "Basic", 25), events::add);
        assertEquals(5, result.plan().size());
        assertEquals(5, result.quizzes().size());
        assertEquals(0, events.get(0).get("totalDays"));
        assertEquals("outline", events.get(1).get("type"));
        assertEquals(5, events.get(1).get("totalDays"));
        assertEquals(List.of("stage", "outline", "chunk", "chunk", "stage"), events.stream().map(e -> e.get("type")).toList());
    }

    @Test void autoDaysRejectsEmptyOrOverLimitOutline() {
        var emptyService = new StudyPlanService((prompt, schema, pdf) -> validOutline(0), mapper);
        assertThrows(InvalidStudyResponseException.class,
                () -> emptyService.createPlan(new StudyPlanRequest("Learn Python", "", null, null, "Basic", 25)));

        var tooLongService = new StudyPlanService((prompt, schema, pdf) -> validOutline(91), mapper);
        assertThrows(InvalidStudyResponseException.class,
                () -> tooLongService.createPlan(new StudyPlanRequest("Learn Python", "", null, null, "Basic", 25)));
    }

    @Test void retriesChunkOnceOnInvalidAiResponse() {
        var chunkTwoAttempts = new AtomicInteger();
        var service = new StudyPlanService((prompt, schema, pdf) -> {
            if (schema == StudyPrompts.OUTLINE_SCHEMA) return validOutline(5);
            var match = RANGE.matcher(prompt);
            assertTrue(match.find());
            int from = Integer.parseInt(match.group(1));
            int to = Integer.parseInt(match.group(2));
            if (from == 4 && chunkTwoAttempts.incrementAndGet() == 1) {
                return mapper.createObjectNode().putArray("plan").objectNode();
            }
            return validChunk(from, to);
        }, mapper);

        var result = service.createPlan(new StudyPlanRequest("Learn Python", "", 5, null, "Basic", 25));
        assertEquals(2, chunkTwoAttempts.get());
        assertEquals(5, result.plan().size());
    }

    @Test void invalidOutlineFailsBeforeSpawningChunks() {
        var calls = new AtomicInteger();
        var service = new StudyPlanService((prompt, schema, pdf) -> {
            calls.incrementAndGet();
            return validOutline(2);
        }, mapper);

        assertThrows(InvalidStudyResponseException.class,
                () -> service.createPlan(new StudyPlanRequest("Learn Python", "", 8, null, "Basic", 25)));
        assertEquals(1, calls.get());
    }

    @Test void unconfiguredKeyFailsImmediatelyWithoutRetry() {
        var chunkAttempts = new AtomicInteger();
        var service = new StudyPlanService((prompt, schema, pdf) -> {
            if (schema == StudyPrompts.OUTLINE_SCHEMA) return validOutline(5);
            chunkAttempts.incrementAndGet();
            throw AiException.notConfigured();
        }, mapper);

        var error = assertThrows(AiException.class,
                () -> service.createPlan(new StudyPlanRequest("Learn Python", "", 5, null, "Basic", 25)));
        assertFalse(error.isConfigured());
        assertTrue(chunkAttempts.get() <= 2);
    }

    private JsonNode validOutline(int days) {
        var root = mapper.createObjectNode();
        var outline = root.putArray("outline");
        for (int d = 1; d <= days; d++) outline.addObject().put("day", d).put("topic", "Topic " + d);
        return root;
    }

    private JsonNode validChunk(int fromDay, int toDay) {
        var root = mapper.createObjectNode();
        var plan = root.putArray("plan");
        var quizzes = root.putArray("quizzes");
        for (int d = fromDay; d <= toDay; d++) {
            var day = plan.addObject().put("day", d).put("topic", "Topic " + d);
            day.putArray("tasks").add("Task " + d);
            var quiz = quizzes.addObject().put("day", d).put("question", "Q " + d + "?");
            var opts = quiz.putArray("options");
            opts.add("A. One").add("B. Two").add("C. Three").add("D. Four");
            quiz.put("answer", "A").put("explanation", "Exp " + d);
        }
        return root;
    }
}
