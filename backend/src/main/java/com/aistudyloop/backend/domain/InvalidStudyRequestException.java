package com.aistudyloop.backend.domain;

/** The learner's request breaks a rule (missing field, out-of-range value, bad PDF). */
public class InvalidStudyRequestException extends RuntimeException {
    public InvalidStudyRequestException(String message) { super(message); }
}
