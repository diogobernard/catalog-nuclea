package com.nuclea.catalog.entrypoint.handlers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

final class ProblemAssertions {
    static final String PATH = "/systems";

    private ProblemAssertions() {
    }

    static MockHttpServletRequest request() {
        return new MockHttpServletRequest("POST", PATH);
    }

    static ProblemDetail assertProblem(ResponseEntity<ProblemDetail> response, int status, String code) {
        ProblemDetail problem = response.getBody();
        assertNotNull(problem);
        assertEquals(status, response.getStatusCode().value());
        assertEquals(status, problem.getStatus());
        assertEquals(MediaType.APPLICATION_PROBLEM_JSON, response.getHeaders().getContentType());
        assertEquals(code, problem.getProperties().get("code"));
        assertEquals(PATH, problem.getInstance().toString());
        assertNotNull(problem.getTitle());
        return problem;
    }
}
