package com.aistudyloop.backend.domain;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;

/**
 * A roadmap written by the AI: numbered days and their quizzes. Component names are the JSON
 * contract with the Android app ({@code plan}, {@code quizzes}).
 */
public record StudyPlan(List<Day> plan, List<Quiz> quizzes) {
    public static final List<String> ANSWER_LABELS = List.of("A", "B", "C", "D");
    public static final int MAX_QUIZZES_PER_DAY = 10;

    public record Day(int day, String topic, List<String> tasks) {}

    public record Quiz(int day, String question, List<String> options, String answer, String explanation) {}

    public StudyPlan {
        plan = List.copyOf(plan);
        quizzes = List.copyOf(quizzes);
    }

    /** Joins consecutive parts of one roadmap, keeping their order. */
    public static StudyPlan merge(List<StudyPlan> parts) {
        return new StudyPlan(
                parts.stream().flatMap(part -> part.plan().stream()).toList(),
                parts.stream().flatMap(part -> part.quizzes().stream()).toList());
    }

    /** Requires exactly {@code fromDay..toDay} in order, each with tasks and at least one well-formed quiz. */
    public void requireDays(int fromDay, int toDay) {
        int count = toDay - fromDay + 1;
        if (count < 1 || plan.size() != count || quizzes.size() < count || quizzes.size() > count * MAX_QUIZZES_PER_DAY)
            throw new InvalidStudyResponseException();
        for (int i = 0; i < count; i++) requireDay(plan.get(i), fromDay + i);
        var covered = new HashSet<Integer>();
        for (var quiz : quizzes) {
            requireQuiz(quiz, fromDay, toDay);
            covered.add(quiz.day());
        }
        if (covered.size() != count) throw new InvalidStudyResponseException();
    }

    private static void requireDay(Day day, int expectedNumber) {
        if (day.day() != expectedNumber || day.topic().isBlank() || day.tasks().isEmpty() ||
                day.tasks().stream().anyMatch(String::isBlank)) throw new InvalidStudyResponseException();
    }

    /** Four options prefixed "A. " to "D. ", all different, and an answer A–D. */
    private static void requireQuiz(Quiz quiz, int fromDay, int toDay) {
        if (quiz.day() < fromDay || quiz.day() > toDay || quiz.question().isBlank() || quiz.explanation().isBlank() ||
                !ANSWER_LABELS.contains(quiz.answer()) || quiz.options().size() != ANSWER_LABELS.size())
            throw new InvalidStudyResponseException();
        var distinct = new HashSet<String>();
        for (int i = 0; i < ANSWER_LABELS.size(); i++) {
            var prefix = ANSWER_LABELS.get(i) + ". ";
            var option = quiz.options().get(i);
            if (!option.startsWith(prefix) || option.substring(prefix.length()).isBlank())
                throw new InvalidStudyResponseException();
            distinct.add(option.substring(prefix.length()).strip().toLowerCase(Locale.ROOT));
        }
        if (distinct.size() != ANSWER_LABELS.size()) throw new InvalidStudyResponseException();
    }
}
