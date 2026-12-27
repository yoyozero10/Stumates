package com.aistudyloop.backend.domain;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;

/**
 * A request for a roadmap of {@code days} days (or {@code null} to let the AI decide within 1..90).
 * Text lengths are checked while parsing; the constructor enforces ranges and that {@code pdfBase64}
 * (optional) is a real PDF of at most 5 MB.
 */
public record StudyPlanRequest(String goal, String material, Integer days, String pdfBase64, String level, int minutesPerDay) {
    public static final int MAX_GOAL_LENGTH = 500;
    public static final int MAX_MATERIAL_LENGTH = 100_000;
    public static final int MAX_LEVEL_LENGTH = 100;
    public static final int MAX_DAYS = 90;
    public static final int MAX_MINUTES_PER_DAY = 240;
    public static final int MAX_PDF_BYTES = 5_000_000;
    /** Base64 length of a 5 MB file, rounded up. */
    public static final int MAX_PDF_BASE64_LENGTH = 7_000_000;
    public static final String DEFAULT_LEVEL = "Mới bắt đầu";
    public static final int DEFAULT_MINUTES_PER_DAY = 25;

    public StudyPlanRequest {
        if (goal == null || goal.isBlank()) throw new InvalidStudyRequestException("Invalid goal");
        if (material == null) material = "";
        if (level == null) level = DEFAULT_LEVEL;
        if (level.isBlank()) throw new InvalidStudyRequestException("Invalid level");
        if (days != null && (days < 1 || days > MAX_DAYS)) throw new InvalidStudyRequestException("Invalid timeframe (1–90 days)");
        if (minutesPerDay < 1 || minutesPerDay > MAX_MINUTES_PER_DAY)
            throw new InvalidStudyRequestException("Invalid minutesPerDay (1–240)");
        if (pdfBase64 != null) requirePdf(pdfBase64);
    }

    public boolean isAutoDays() {
        return days == null;
    }

    private static void requirePdf(String base64) {
        try {
            var bytes = Base64.getDecoder().decode(base64);
            var canonical = Base64.getEncoder().encodeToString(bytes).equals(base64);
            var magic = Arrays.equals(Arrays.copyOf(bytes, 5), "%PDF-".getBytes(StandardCharsets.US_ASCII));
            if (bytes.length <= MAX_PDF_BYTES && canonical && magic) return;
        } catch (IllegalArgumentException notBase64) {
            // fall through
        }
        throw new InvalidStudyRequestException("Invalid PDF (max 5 MB)");
    }
}
