package com.aistudyloop.backend.domain;

/** The AI's explanation of a wrong answer; never blank. */
public record Explanation(String explanation) {
    public Explanation {
        if (explanation == null || explanation.isBlank()) throw new InvalidStudyResponseException();
    }
}
