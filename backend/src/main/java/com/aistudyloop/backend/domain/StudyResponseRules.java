package com.aistudyloop.backend.domain;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

/**
 * Rules an AI response must meet before it reaches the app. The JSON is checked as-is and passed
 * through unchanged, so the Android contract ({@code plan}, {@code quizzes}) stays exact.
 */
public final class StudyResponseRules {
    public static final List<String> ANSWER_LABELS = List.of("A", "B", "C", "D");
    public static final int MAX_QUIZZES_PER_DAY = 10;

    private StudyResponseRules() {}

    /** Exactly {@code days} days numbered from 1, each with tasks and at least one well-formed quiz. */
    public static void requireValidPlan(JsonNode result, int days) {
        requireValidPlanRange(result, 1, days);
    }

    /** Exactly {@code fromDay..toDay} numbered consecutively, each with tasks and at least one well-formed quiz. */
    public static void requireValidPlanRange(JsonNode result, int fromDay, int toDay) {
        int count = toDay - fromDay + 1;
        var plan = result.path("plan");
        var quizzes = result.path("quizzes");
        if (count < 1 || !plan.isArray() || plan.size() != count || !quizzes.isArray() ||
                quizzes.size() < count || quizzes.size() > count * MAX_QUIZZES_PER_DAY) throw invalid();
        for (int i = 0; i < count; i++) requireDay(plan.get(i), fromDay + i);
        var covered = new boolean[count];
        for (var quiz : quizzes) {
            requireQuiz(quiz, fromDay, toDay);
            covered[quiz.path("day").intValue() - fromDay] = true;
        }
        for (boolean present : covered) if (!present) throw invalid();
    }

    /** Outline of {@code days} topics numbered from 1, used to keep chunked plans coherent. */
    public static void requireValidOutline(JsonNode result, int days) {
        var outline = result.path("outline");
        if (!outline.isArray() || outline.size() != days) throw invalid();
        for (int i = 0; i < days; i++) {
            var item = outline.get(i);
            var number = item.path("day");
            if (!number.isIntegralNumber() || !number.canConvertToInt() || number.intValue() != i + 1 ||
                    !nonempty(item.path("topic"))) throw invalid();
        }
    }

    public static void requireExplanation(JsonNode result) {
        if (!nonempty(result.path("explanation"))) throw invalid();
    }

    private static void requireDay(JsonNode day, int expectedNumber) {
        var number = day.path("day");
        var tasks = day.path("tasks");
        if (!number.isIntegralNumber() || !number.canConvertToInt() || number.intValue() != expectedNumber ||
                !nonempty(day.path("topic")) || !tasks.isArray() || tasks.isEmpty()) throw invalid();
        for (var task : tasks) if (!nonempty(task)) throw invalid();
    }

    /** Four options prefixed "A. " to "D. ", all different, and an answer A–D. */
    private static void requireQuiz(JsonNode quiz, int fromDay, int toDay) {
        var day = quiz.path("day");
        var options = quiz.path("options");
        if (!day.isIntegralNumber() || !day.canConvertToInt() || day.intValue() < fromDay || day.intValue() > toDay ||
                !nonempty(quiz.path("question")) || !nonempty(quiz.path("explanation")) ||
                !quiz.path("answer").isTextual() || !ANSWER_LABELS.contains(quiz.path("answer").textValue()) ||
                !options.isArray() || options.size() != ANSWER_LABELS.size()) throw invalid();
        var distinct = new HashSet<String>();
        for (int i = 0; i < ANSWER_LABELS.size(); i++) {
            var value = options.get(i);
            if (!nonempty(value) || !value.textValue().startsWith(ANSWER_LABELS.get(i) + ". ") ||
                    value.textValue().substring(3).isBlank()) throw invalid();
            distinct.add(value.textValue().substring(3).strip().toLowerCase(Locale.ROOT));
        }
        if (distinct.size() != ANSWER_LABELS.size()) throw invalid();
    }

    private static boolean nonempty(JsonNode value) { return value.isTextual() && !value.textValue().isBlank(); }

    private static InvalidStudyResponseException invalid() { return new InvalidStudyResponseException(); }
}
