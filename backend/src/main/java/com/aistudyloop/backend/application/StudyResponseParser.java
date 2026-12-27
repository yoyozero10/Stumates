package com.aistudyloop.backend.application;

import com.aistudyloop.backend.domain.Explanation;
import com.aistudyloop.backend.domain.InvalidStudyResponseException;
import com.aistudyloop.backend.domain.PlanOutline;
import com.aistudyloop.backend.domain.StudyPlan;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Turns AI JSON into domain objects. Checks JSON types strictly (no coercion); the domain checks the rules. */
final class StudyResponseParser {
    private StudyResponseParser() {}

    static StudyPlan plan(JsonNode result) {
        return new StudyPlan(
                list(result.path("plan"), day -> new StudyPlan.Day(
                        integer(day.path("day")), text(day.path("topic")), list(day.path("tasks"), StudyResponseParser::text))),
                list(result.path("quizzes"), quiz -> new StudyPlan.Quiz(
                        integer(quiz.path("day")), text(quiz.path("question")), list(quiz.path("options"), StudyResponseParser::text),
                        text(quiz.path("answer")), text(quiz.path("explanation")))));
    }

    static PlanOutline outline(JsonNode result) {
        return new PlanOutline(list(result.path("outline"),
                item -> new PlanOutline.Topic(integer(item.path("day")), text(item.path("topic")))));
    }

    static Explanation explanation(JsonNode result) { return new Explanation(text(result.path("explanation"))); }

    private static <T> List<T> list(JsonNode value, Function<JsonNode, T> item) {
        if (!value.isArray()) throw new InvalidStudyResponseException();
        var items = new ArrayList<T>(value.size());
        value.forEach(node -> items.add(item.apply(node)));
        return List.copyOf(items);
    }

    private static int integer(JsonNode value) {
        if (!value.isIntegralNumber() || !value.canConvertToInt()) throw new InvalidStudyResponseException();
        return value.intValue();
    }

    private static String text(JsonNode value) {
        if (!value.isTextual()) throw new InvalidStudyResponseException();
        return value.textValue();
    }
}
