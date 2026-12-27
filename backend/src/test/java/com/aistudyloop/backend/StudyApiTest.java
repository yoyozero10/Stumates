package com.aistudyloop.backend;

import com.aistudyloop.backend.infrastructure.ai.RouterAiGateway;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.match.MockRestRequestMatchers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"ai.api-key=test-secret", "ai.model=ag/gemini-3.8-flash-medium", "spring.config.import="})
@AutoConfigureMockMvc
@Import(StudyApiTest.RouterStub.class)
class StudyApiTest {
    private static final String URL = "http://127.0.0.1:20128/v1/chat/completions";
    private static final String INPUT = """
            {"goal":"Learn HTTP","material":"GET reads resources","timeframe":"1 days"}
            """;
    private static final String EXPLAIN = """
            {"question":"Read resource? A. GET B. POST","userAnswer":"B","correctAnswer":"A","context":"HTTP methods"}
            """;
    private static final String PLAN = """
            {"plan":[{"day":1,"topic":"HTTP","tasks":["HTTP methods"]}],
             "quizzes":[{"day":1,"question":"Read resource?","options":["A. GET","B. POST","C. DELETE","D. PATCH"],
                         "answer":"A","explanation":"GET reads resources."}]}
            """;
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired MockRestServiceServer upstream;
    @Autowired RouterAiGateway ai;

    @TestConfiguration(proxyBeanMethods = false)
    static class RouterStub {
        private final RestClient.Builder builder = RestClient.builder().baseUrl("http://127.0.0.1:20128/v1");
        @Bean MockRestServiceServer upstream() { return MockRestServiceServer.bindTo(builder).build(); }
        @Bean @Primary RestClient stubRestClient(MockRestServiceServer upstream) { return builder.build(); }
    }

    @AfterEach void verifyUpstream() { upstream.verify(); upstream.reset(); }

    private String envelope(String modelText) throws Exception {
        return mapper.writeValueAsString(Map.of("choices", new Object[]{Map.of("finish_reason", "stop", "message", Map.of("role", "assistant", "content", modelText))}));
    }

    private void stub(String modelText) throws Exception {
        upstream.expect(requestTo(URL)).andExpect(method(HttpMethod.POST)).andExpect(header("Authorization", "Bearer test-secret"))
                .andExpect(MockRestRequestMatchers.content().json("""
                        {"model":"ag/gemini-3.8-flash-medium","stream":false,"max_tokens":65536,"response_format":{"type":"json_schema","json_schema":{"schema":{"type":"object"}}}}
                        """))
                .andRespond(withSuccess(envelope(modelText), MediaType.APPLICATION_JSON));
    }

    @Test void generatePreservesAndroidContract() throws Exception {
        stub(PLAN);
        var response = mvc.perform(post("/api/generate").contentType(MediaType.APPLICATION_JSON).content(INPUT))
                .andExpect(status().isOk()).andReturn().getResponse();
        assertEquals(mapper.readTree(PLAN), mapper.readTree(response.getContentAsString(StandardCharsets.UTF_8)));
    }

    @Test void generateStreamEmitsNdjsonEventsAndResult() throws Exception {
        stub(PLAN);
        var async = mvc.perform(post("/api/generate-stream").contentType(MediaType.APPLICATION_JSON).content(INPUT))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.request().asyncStarted())
                .andReturn();
        var response = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch(async))
                .andExpect(status().isOk()).andReturn().getResponse();
        var lines = response.getContentAsString(StandardCharsets.UTF_8).trim().split("\n");
        assertEquals(2, lines.length);
        assertEquals("stage", mapper.readTree(lines[0]).path("type").textValue());
        var result = mapper.readTree(lines[1]);
        assertEquals("result", result.path("type").textValue());
        assertEquals(mapper.readTree(PLAN).path("plan"), result.path("plan"));
    }

    @Test void generatesFromGoalAndStudyBudgetWithoutMaterial() throws Exception {
        upstream.expect(requestTo(URL))
                .andExpect(jsonPath("$.messages[1].content[0].text",
                        org.hamcrest.Matchers.allOf(org.hamcrest.Matchers.containsString("\"level\":\"Know HTTP basics\""),
                                org.hamcrest.Matchers.containsString("\"minutesPerDay\":15"))))
                .andRespond(withSuccess(envelope(PLAN), MediaType.APPLICATION_JSON));
        var response = mvc.perform(post("/api/generate").contentType(MediaType.APPLICATION_JSON).content("""
                {"goal":"Learn HTTP","timeframe":"1 days","level":"Know HTTP basics","minutesPerDay":15}
                """)).andExpect(status().isOk()).andReturn().getResponse();
        assertEquals(mapper.readTree(PLAN), mapper.readTree(response.getContentAsString(StandardCharsets.UTF_8)));
    }

    @Test void generatesAutoDaysWhenTimeframeOmitted() throws Exception {
        stub("""
                {"outline":[{"day":1,"topic":"HTTP"}]}
                """);
        stub(PLAN);
        var response = mvc.perform(post("/api/generate").contentType(MediaType.APPLICATION_JSON).content("""
                {"goal":"Learn HTTP","material":"GET reads resources"}
                """)).andExpect(status().isOk()).andReturn().getResponse();
        assertEquals(mapper.readTree(PLAN), mapper.readTree(response.getContentAsString(StandardCharsets.UTF_8)));
    }

    @Test void explainPreservesContract() throws Exception {
        stub("{\"explanation\":\"Dùng GET để đọc tài nguyên.\"}");
        var response = mvc.perform(post("/api/explain").contentType(MediaType.APPLICATION_JSON).content(EXPLAIN))
                .andExpect(status().isOk()).andReturn().getResponse();
        assertEquals("Dùng GET để đọc tài nguyên.", mapper.readTree(response.getContentAsString(StandardCharsets.UTF_8)).path("explanation").textValue());
    }

    @Test void pdfGoesToRouterAsFileContent() throws Exception {
        var pdf = Base64.getEncoder().encodeToString("%PDF-1.4\nexample".getBytes(StandardCharsets.US_ASCII));
        upstream.expect(requestTo(URL)).andExpect(header("Authorization", "Bearer test-secret"))
                .andExpect(MockRestRequestMatchers.content().json(mapper.writeValueAsString(Map.of(
                        "messages", new Object[]{Map.of(), Map.of("role", "user", "content", new Object[]{Map.of(), Map.of("type", "file", "file", Map.of("filename", "material.pdf", "file_data", "data:application/pdf;base64," + pdf))})}))))
                .andRespond(withSuccess(envelope(PLAN), MediaType.APPLICATION_JSON));
        var input = (ObjectNode) mapper.readTree(INPUT);
        input.put("material", "").put("pdfBase64", pdf);
        mvc.perform(post("/api/generate").contentType(MediaType.APPLICATION_JSON).content(input.toString())).andExpect(status().isOk());
    }

    static Stream<String> invalidInputs() {
        return Stream.of("{broken", "null", "[]", "{}", INPUT + " {}",
                INPUT.replace("1 days", "0 days"), INPUT.replace("1 days", "91 days"), INPUT.replace("1 days", "one day"),
                INPUT.replace("\"Learn HTTP\"", "123"),
                INPUT.replace("\"timeframe\"", "\"level\":\"  \",\"timeframe\""),
                INPUT.replace("\"timeframe\"", "\"minutesPerDay\":0,\"timeframe\""),
                INPUT.replace("\"timeframe\"", "\"minutesPerDay\":241,\"timeframe\""),
                INPUT.replace("\"timeframe\"", "\"minutesPerDay\":\"25\",\"timeframe\""),
                INPUT.replace("Learn HTTP", "x".repeat(501)), INPUT.replace("GET reads resources", "x".repeat(100_001)),
                INPUT.replace("\"timeframe\"", "\"pdfBase64\":\"bad\",\"timeframe\""),
                INPUT.replace("\"timeframe\"", "\"pdfBase64\":\"bm90IGEgcGRm\",\"timeframe\""));
    }

    @ParameterizedTest @MethodSource("invalidInputs")
    void rejectsInvalidInputWithoutCallingRouter(String input) throws Exception {
        mvc.perform(post("/api/generate").contentType(MediaType.APPLICATION_JSON).content(input)).andExpect(status().isBadRequest());
    }

    @Test void validatesPdfSizeExplainFieldsAndBodyLimit() throws Exception {
        var bytes = new byte[5_000_001];
        System.arraycopy("%PDF-".getBytes(StandardCharsets.US_ASCII), 0, bytes, 0, 5);
        var input = (ObjectNode) mapper.readTree(INPUT);
        input.put("pdfBase64", Base64.getEncoder().encodeToString(bytes));
        mvc.perform(post("/api/generate").contentType(MediaType.APPLICATION_JSON).content(input.toString())).andExpect(status().isBadRequest());
        mvc.perform(post("/api/generate").contentType(MediaType.APPLICATION_JSON).content("x".repeat(7_500_001))).andExpect(status().isPayloadTooLarge());
        for (var field : new String[]{"question", "userAnswer", "correctAnswer", "context"}) {
            var explain = (ObjectNode) mapper.readTree(EXPLAIN);
            explain.remove(field);
            mvc.perform(post("/api/explain").contentType(MediaType.APPLICATION_JSON).content(explain.toString())).andExpect(status().isBadRequest());
        }
    }

    @Test void missingKeyReturns503ForBothEndpoints() throws Exception {
        ReflectionTestUtils.setField(ai, "apiKey", "");
        try {
            mvc.perform(post("/api/generate").contentType(MediaType.APPLICATION_JSON).content(INPUT)).andExpect(status().isServiceUnavailable());
            mvc.perform(post("/api/explain").contentType(MediaType.APPLICATION_JSON).content(EXPLAIN)).andExpect(status().isServiceUnavailable());
        } finally { ReflectionTestUtils.setField(ai, "apiKey", "test-secret"); }
    }

    @Test void routingUsesJsonErrors() throws Exception {
        mvc.perform(get("/api/generate")).andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/unknown").contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isNotFound());
        mvc.perform(post("/api/generate").contentType(MediaType.TEXT_PLAIN).content(INPUT)).andExpect(status().isUnsupportedMediaType());
    }

    @Test void upstreamFailuresAndTimeoutsDoNotExposeSecrets() throws Exception {
        for (var response : new org.springframework.test.web.client.ResponseCreator[]{
                withStatus(HttpStatus.TOO_MANY_REQUESTS).body("test-secret"), withException(new SocketTimeoutException("test-secret"))}) {
            upstream.expect(requestTo(URL)).andRespond(response);
            var result = mvc.perform(post("/api/generate").contentType(MediaType.APPLICATION_JSON).content(INPUT))
                    .andExpect(status().isBadGateway()).andReturn().getResponse().getContentAsString();
            assertFalse(result.contains("test-secret"));
            upstream.verify(); upstream.reset();
        }
    }

    static Stream<String> invalidModelResults() {
        return Stream.of("{broken", "null", "[]", PLAN + " {}", PLAN.replace("\"day\":1", "\"day\":2"),
                PLAN.replace("\"answer\":\"A\"", "\"answer\":\"E\""), PLAN.replace("B. POST", "B. GET"),
                PLAN.replace("\"tasks\":[\"HTTP methods\"]", "\"tasks\":[]"), PLAN.replace("D. PATCH", "X. PATCH"));
    }

    static Stream<String> invalidEnvelopes() {
        return Stream.of("{}", "{\"choices\":[]}",
                "{\"choices\":[{\"finish_reason\":\"length\",\"message\":{\"content\":\"{}\"}}]}",
                "{\"choices\":[{\"finish_reason\":\"stop\",\"message\":{\"content\":null}}]}",
                "{\"choices\":[{\"finish_reason\":\"stop\",\"message\":{\"content\":\"{}\",\"refusal\":\"refused\"}}]}");
    }

    @ParameterizedTest @MethodSource("invalidEnvelopes")
    void rejectsTruncatedRefusedOrMissingContent(String envelope) throws Exception {
        upstream.expect(requestTo(URL)).andRespond(withSuccess(envelope, MediaType.APPLICATION_JSON));
        mvc.perform(post("/api/generate").contentType(MediaType.APPLICATION_JSON).content(INPUT)).andExpect(status().isBadGateway());
    }

    @ParameterizedTest @MethodSource("invalidModelResults")
    void rejectsMalformedOrIncompleteModelResponses(String result) throws Exception {
        stub(result);
        mvc.perform(post("/api/generate").contentType(MediaType.APPLICATION_JSON).content(INPUT)).andExpect(status().isBadGateway());
    }

    @Test void everyDayMustHaveQuizAndExplanationMustBeNonempty() throws Exception {
        var result = (ObjectNode) mapper.readTree(PLAN);
        var plan = result.withArray("plan");
        var second = plan.get(0).deepCopy();
        ((ObjectNode) second).put("day", 2);
        plan.add(second);
        result.withArray("quizzes").add(result.path("quizzes").get(0).deepCopy());
        stub(result.toString());
        mvc.perform(post("/api/generate").contentType(MediaType.APPLICATION_JSON).content(INPUT.replace("1 days", "2 days"))).andExpect(status().isBadGateway());
        upstream.verify(); upstream.reset();
        stub("{\"explanation\":\"\"}");
        mvc.perform(post("/api/explain").contentType(MediaType.APPLICATION_JSON).content(EXPLAIN)).andExpect(status().isBadGateway());
    }
}
