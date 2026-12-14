package com.aistudyloop.backend.application;

/**
 * The AI provider could not be used. Messages are fixed and never contain upstream bodies,
 * which may include credentials or documents.
 */
public class AiException extends RuntimeException {
    private final boolean configured;

    private AiException(boolean configured, String message) {
        super(message);
        this.configured = configured;
    }

    public static AiException notConfigured() { return new AiException(false, "Server is missing AI_API_KEY"); }

    public static AiException unavailable() {
        return new AiException(true, "AI service unavailable or returned invalid JSON; please retry");
    }

    /** False when the server has no AI key (a server setup problem rather than an upstream failure). */
    public boolean isConfigured() { return configured; }
}
