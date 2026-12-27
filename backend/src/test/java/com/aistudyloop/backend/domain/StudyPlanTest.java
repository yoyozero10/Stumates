package com.aistudyloop.backend.domain;

import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StudyPlanTest {
    private static final List<String> OPTIONS = List.of("A. Option one", "B. Option two", "C. Option three", "D. Option four");

    private static StudyPlan.Day day(int number, String... tasks) { return new StudyPlan.Day(number, "Topic " + number, List.of(tasks)); }

    private static StudyPlan.Quiz quiz(int day, List<String> options, String answer) {
        return new StudyPlan.Quiz(day, "Question for day " + day + "?", options, answer, "Explanation for day " + day);
    }

    private static StudyPlan plan(int fromDay, int toDay) {
        return new StudyPlan(IntStream.rangeClosed(fromDay, toDay).mapToObj(d -> day(d, "Task " + d)).toList(),
                IntStream.rangeClosed(fromDay, toDay).mapToObj(d -> quiz(d, OPTIONS, "A")).toList());
    }

    private static void assertInvalid(StudyPlan plan, int days) {
        assertThrows(InvalidStudyResponseException.class, () -> plan.requireDays(1, days));
    }

    @Test void acceptsValidPlanAndRange() {
        assertDoesNotThrow(() -> plan(1, 3).requireDays(1, 3));
        assertDoesNotThrow(() -> plan(4, 6).requireDays(4, 6));
        assertInvalid(plan(4, 6), 3);
    }

    @Test void mergeKeepsPartsInOrder() {
        var merged = StudyPlan.merge(List.of(plan(1, 3), plan(4, 5)));
        assertDoesNotThrow(() -> merged.requireDays(1, 5));
        assertInvalid(StudyPlan.merge(List.of(plan(4, 5), plan(1, 3))), 5);
    }

    @Test void rejectsMalformedQuiz() {
        assertInvalid(new StudyPlan(List.of(day(1, "Task")), List.of(quiz(1, List.of("A. Option one", "B.   option ONE  ", "C. 3", "D. 4"), "A"))), 1);
        assertInvalid(new StudyPlan(List.of(day(1, "Task")), List.of(quiz(1, OPTIONS, "E"))), 1);
        assertInvalid(new StudyPlan(List.of(day(1, "Task")), List.of(quiz(1, OPTIONS.subList(0, 3), "A"))), 1);
    }

    @Test void rejectsExcessQuizzesBeyondMaxPerDay() {
        assertInvalid(new StudyPlan(List.of(day(1, "Task")),
                Collections.nCopies(StudyPlan.MAX_QUIZZES_PER_DAY + 1, quiz(1, OPTIONS, "A"))), 1);
    }

    @Test void rejectsBlankTaskOrMissingDayCoverage() {
        assertInvalid(new StudyPlan(List.of(day(1, "Task", "   ")), List.of(quiz(1, OPTIONS, "A"))), 1);
        assertInvalid(new StudyPlan(List.of(day(1, "Task"), day(2, "Task")), List.of(quiz(1, OPTIONS, "A"), quiz(1, OPTIONS, "A"))), 2);
    }

    @Test void rejectsBlankExplanation() {
        assertDoesNotThrow(() -> new Explanation("Clear note."));
        assertThrows(InvalidStudyResponseException.class, () -> new Explanation("   "));
    }
}
