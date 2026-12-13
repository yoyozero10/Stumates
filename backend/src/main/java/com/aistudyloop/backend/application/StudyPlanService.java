package com.aistudyloop.backend.application;

import com.aistudyloop.backend.domain.ExplainRequest;
import com.aistudyloop.backend.domain.StudyPlanRequest;
import com.aistudyloop.backend.domain.StudyResponseRules;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Use cases: generate a roadmap and explain a wrong answer. Every AI answer is validated before it is returned. */
@Service
@RequiredArgsConstructor
public class StudyPlanService {
    private final AiGateway ai;
    private final ObjectMapper mapper;

    public JsonNode createPlan(StudyPlanRequest request) {
        var result = ai.generateJson(StudyPrompts.plan(request, mapper), StudyPrompts.PLAN_SCHEMA, request.pdfBase64());
        StudyResponseRules.requireValidPlan(result, request.days());
        return result;
    }

    public JsonNode explainMistake(ExplainRequest request) {
        var result = ai.generateJson(StudyPrompts.explanation(request, mapper), StudyPrompts.EXPLANATION_SCHEMA, null);
        StudyResponseRules.requireExplanation(result);
        return result;
    }
}
