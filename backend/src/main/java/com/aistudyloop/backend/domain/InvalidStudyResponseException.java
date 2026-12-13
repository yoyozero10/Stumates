package com.aistudyloop.backend.domain;

/** The AI answered, but the result is not a complete, well-formed study response. */
public class InvalidStudyResponseException extends RuntimeException {
    public InvalidStudyResponseException() { super("AI returned an invalid or incomplete study response; please retry"); }
}
