package com.aistudyloop.backend.api;

import static com.aistudyloop.backend.domain.StudyPlanRequest.*;

import com.aistudyloop.backend.domain.ExplainRequest;
import com.aistudyloop.backend.domain.InvalidStudyRequestException;
import com.aistudyloop.backend.domain.StudyPlanRequest;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.regex.Pattern;

/** Turns request JSON into domain requests: checks JSON types and text lengths; the domain checks the rest. */
final class StudyRequestParser {
    private static final Pattern TIMEFRAME = Pattern.compile("^(\\d{1,3}) days?$");
    private static final int MAX_TIMEFRAME_LENGTH = 20;

    private StudyRequestParser() {}

    static StudyPlanRequest planRequest(JsonNode body) {
        requireObject(body);
        var goal = text(body, "goal", MAX_GOAL_LENGTH, true);
        var material = text(body, "material", MAX_MATERIAL_LENGTH, false);
        var timeframe = text(body, "timeframe", MAX_TIMEFRAME_LENGTH, false);
        var pdf = text(body, "pdfBase64", MAX_PDF_BASE64_LENGTH, false);
        var level = text(body, "level", MAX_LEVEL_LENGTH, false);
        return new StudyPlanRequest(goal, material, days(timeframe), pdf, level, minutesPerDay(body.path("minutesPerDay")));
    }

    static ExplainRequest explainRequest(JsonNode body) {
        requireObject(body);
        return new ExplainRequest(
                text(body, "question", ExplainRequest.MAX_FIELD_LENGTH, true),
                text(body, "userAnswer", ExplainRequest.MAX_FIELD_LENGTH, true),
                text(body, "correctAnswer", ExplainRequest.MAX_FIELD_LENGTH, true),
                text(body, "context", ExplainRequest.MAX_FIELD_LENGTH, true));
    }

    /** "N days" → N, null/blank → null (AI decides), or 0 (rejected by the domain) when the format is wrong. */
    private static Integer days(String timeframe) {
        if (timeframe == null || timeframe.isBlank()) return null;
        var match = TIMEFRAME.matcher(timeframe.trim());
        return match.matches() ? Integer.parseInt(match.group(1)) : 0;
    }

    private static int minutesPerDay(JsonNode value) {
        if (value.isMissingNode()) return DEFAULT_MINUTES_PER_DAY;
        if (!value.isIntegralNumber() || !value.canConvertToInt()) throw new InvalidStudyRequestException("Invalid minutesPerDay (1–240)");
        return value.intValue();
    }

    private static void requireObject(JsonNode body) {
        if (body == null || !body.isObject()) throw new InvalidStudyRequestException("Expected a JSON object");
    }

    /** A string field of at most {@code max} chars; optional fields may be missing or null. */
    private static String text(JsonNode body, String field, int max, boolean required) {
        var value = body.path(field);
        if (!required && (value.isMissingNode() || value.isNull())) return null;
        if (!value.isTextual() || value.textValue().length() > max || (required && value.textValue().isBlank()))
            throw new InvalidStudyRequestException("Invalid " + field);
        return value.textValue();
    }
}
