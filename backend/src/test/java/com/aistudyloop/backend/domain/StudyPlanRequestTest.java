package com.aistudyloop.backend.domain;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StudyPlanRequestTest {
    @Test void studyPlanRequestValidatesBoundariesAndPdfHeader() {
        var validPdf = Base64.getEncoder().encodeToString("%PDF-1.7\nbody".getBytes(StandardCharsets.US_ASCII));
        var req = new StudyPlanRequest("Learn Kotlin", null, 1, validPdf, null, 25);
        assertEquals("", req.material());
        assertEquals(StudyPlanRequest.DEFAULT_LEVEL, req.level());

        assertDoesNotThrow(() -> new StudyPlanRequest("Goal", "", 90, null, "Intermediate", 240));
        var autoReq = new StudyPlanRequest("Goal", "", null, null, "Intermediate", 25);
        assertTrue(autoReq.isAutoDays());
        assertThrows(InvalidStudyRequestException.class, () -> new StudyPlanRequest("  ", "", 5, null, "Basic", 20));
        assertThrows(InvalidStudyRequestException.class, () -> new StudyPlanRequest("Goal", "", 0, null, "Basic", 20));
        assertThrows(InvalidStudyRequestException.class, () -> new StudyPlanRequest("Goal", "", 91, null, "Basic", 20));
        assertThrows(InvalidStudyRequestException.class, () -> new StudyPlanRequest("Goal", "", 5, null, "Basic", 0));
        assertThrows(InvalidStudyRequestException.class, () -> new StudyPlanRequest("Goal", "", 5, null, "Basic", 241));

        var notPdf = Base64.getEncoder().encodeToString("HELLO-WORLD".getBytes(StandardCharsets.US_ASCII));
        assertThrows(InvalidStudyRequestException.class, () -> new StudyPlanRequest("Goal", "", 5, notPdf, "Basic", 20));
    }
}
