package com.aistudyloop.backend.domain;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StudyResponseRulesTest {
    private final ObjectMapper mapper = new ObjectMapper();

    private ObjectNode validPlan(int days) throws Exception {
        ObjectNode root = mapper.createObjectNode();
        ArrayNode plan = root.putArray("plan");
        ArrayNode quizzes = root.putArray("quizzes");
        for (int d = 1; d <= days; d++) {
            ObjectNode day = plan.addObject();
            day.put("day", d);
            day.put("topic", "Topic " + d);
            day.putArray("tasks").add("Task " + d);

            ObjectNode quiz = quizzes.addObject();
            quiz.put("day", d);
            quiz.put("question", "Question for day " + d + "?");
            ArrayNode options = quiz.putArray("options");
            options.add("A. Option one");
            options.add("B. Option two");
            options.add("C. Option three");
            options.add("D. Option four");
            quiz.put("answer", "A");
            quiz.put("explanation", "Explanation for day " + d);
        }
        return root;
    }

    @Test void acceptsValidMultiDayPlanAndExplanation() throws Exception {
        assertDoesNotThrow(() -> StudyResponseRules.requireValidPlan(validPlan(3), 3));
        assertDoesNotThrow(() -> StudyResponseRules.requireExplanation(mapper.readTree("{\"explanation\":\"Clear note.\"}")));
    }

    @Test void rejectsDuplicateOptionsIgnoringCaseAndWhitespace() throws Exception {
        ObjectNode root = validPlan(1);
        ArrayNode options = (ArrayNode) root.path("quizzes").get(0).path("options");
        options.set(1, "B.   option ONE  ");
        assertThrows(InvalidStudyResponseException.class, () -> StudyResponseRules.requireValidPlan(root, 1));
    }

    @Test void rejectsExcessQuizzesBeyondMaxPerDay() throws Exception {
        ObjectNode root = validPlan(1);
        ArrayNode quizzes = (ArrayNode) root.path("quizzes");
        for (int i = 0; i < StudyResponseRules.MAX_QUIZZES_PER_DAY; i++) {
            quizzes.add(quizzes.get(0).deepCopy());
        }
        assertThrows(InvalidStudyResponseException.class, () -> StudyResponseRules.requireValidPlan(root, 1));
    }

    @Test void rejectsBlankTaskOrMissingDayCoverage() throws Exception {
        ObjectNode blankTask = validPlan(1);
        ((ArrayNode) blankTask.path("plan").get(0).path("tasks")).add("   ");
        assertThrows(InvalidStudyResponseException.class, () -> StudyResponseRules.requireValidPlan(blankTask, 1));

        ObjectNode missingDay = validPlan(2);
        ((ObjectNode) missingDay.path("quizzes").get(1)).put("day", 1);
        assertThrows(InvalidStudyResponseException.class, () -> StudyResponseRules.requireValidPlan(missingDay, 2));
    }

    @Test void rejectsBlankExplanation() throws Exception {
        var blank = mapper.readTree("{\"explanation\":\"   \"}");
        assertThrows(InvalidStudyResponseException.class, () -> StudyResponseRules.requireExplanation(blank));
    }

    @Test void studyPlanRequestValidatesBoundariesAndPdfHeader() {
        var validPdf = Base64.getEncoder().encodeToString("%PDF-1.7\nbody".getBytes(StandardCharsets.US_ASCII));
        var req = new StudyPlanRequest("Learn Kotlin", null, 1, validPdf, null, 25);
        assertEquals("", req.material());
        assertEquals(StudyPlanRequest.DEFAULT_LEVEL, req.level());

        assertDoesNotThrow(() -> new StudyPlanRequest("Goal", "", 90, null, "Intermediate", 240));
        assertThrows(InvalidStudyRequestException.class, () -> new StudyPlanRequest("  ", "", 5, null, "Basic", 20));
        assertThrows(InvalidStudyRequestException.class, () -> new StudyPlanRequest("Goal", "", 0, null, "Basic", 20));
        assertThrows(InvalidStudyRequestException.class, () -> new StudyPlanRequest("Goal", "", 91, null, "Basic", 20));
        assertThrows(InvalidStudyRequestException.class, () -> new StudyPlanRequest("Goal", "", 5, null, "Basic", 0));
        assertThrows(InvalidStudyRequestException.class, () -> new StudyPlanRequest("Goal", "", 5, null, "Basic", 241));

        var notPdf = Base64.getEncoder().encodeToString("HELLO-WORLD".getBytes(StandardCharsets.US_ASCII));
        assertThrows(InvalidStudyRequestException.class, () -> new StudyPlanRequest("Goal", "", 5, notPdf, "Basic", 20));
    }
}
