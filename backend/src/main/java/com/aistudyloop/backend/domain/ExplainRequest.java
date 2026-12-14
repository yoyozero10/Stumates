package com.aistudyloop.backend.domain;

/** A wrong answer to explain: the question with its options, both answers, and the lesson context. */
public record ExplainRequest(String question, String userAnswer, String correctAnswer, String context) {
    public static final int MAX_FIELD_LENGTH = 20_000;
}
