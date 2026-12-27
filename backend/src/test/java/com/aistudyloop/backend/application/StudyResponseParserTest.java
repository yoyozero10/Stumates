package com.aistudyloop.backend.application;

import com.aistudyloop.backend.domain.InvalidStudyResponseException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.*;

class StudyResponseParserTest {
    private static final String PLAN = """
            {"plan":[{"day":1,"topic":"HTTP","tasks":["Read"]}],
             "quizzes":[{"day":1,"question":"Q?","options":["A. 1","B. 2","C. 3","D. 4"],"answer":"A","explanation":"Because"}]}
            """;
    private final ObjectMapper mapper = new ObjectMapper();

    private JsonNode json(String text) {
        try { return mapper.readTree(text); } catch (Exception error) { throw new AssertionError(error); }
    }

    private static void assertInvalid(Executable action) { assertThrows(InvalidStudyResponseException.class, action); }

    @Test void planSerializesBackToTheSameJson() {
        assertEquals(json(PLAN), mapper.valueToTree(StudyResponseParser.plan(json(PLAN))));
    }

    @Test void rejectsWrongJsonTypesInsteadOfCoercing() {
        for (var broken : new String[]{"{}", PLAN.replace("\"day\":1", "\"day\":\"1\""), PLAN.replace("\"day\":1", "\"day\":1.5"),
                PLAN.replace("\"day\":1", "\"day\":4294967297"), PLAN.replace("[\"Read\"]", "\"Read\""),
                PLAN.replace("[\"Read\"]", "[1]"), PLAN.replace("\"HTTP\"", "null"), PLAN.replace("\"answer\":\"A\",", "")}) {
            assertInvalid(() -> StudyResponseParser.plan(json(broken)));
        }
    }

    @Test void rejectsMissingOutlineAndExplanation() {
        assertInvalid(() -> StudyResponseParser.outline(json("{\"outline\":{}}")));
        assertInvalid(() -> StudyResponseParser.explanation(json("{}")));
        assertInvalid(() -> StudyResponseParser.explanation(json("{\"explanation\":1}")));
    }
}
