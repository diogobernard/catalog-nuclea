package com.nuclea.catalog.entrypoint.handlers;

import static com.nuclea.catalog.entrypoint.handlers.ProblemAssertions.assertProblem;
import static com.nuclea.catalog.entrypoint.handlers.ProblemAssertions.request;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.nuclea.catalog.exception.ComponentNotFoundException;
import com.nuclea.catalog.exception.IntegrationNotFoundException;
import com.nuclea.catalog.exception.ProductNotFoundException;
import com.nuclea.catalog.exception.SystemNotFoundException;
import com.nuclea.catalog.exception.TermNotFoundException;
import org.junit.jupiter.api.Test;

class NotFoundExceptionHandlerTest {
    private final NotFoundExceptionHandler handler = new NotFoundExceptionHandler();

    @Test
    void produto_inexistente_vira_404() {
        var error = new ProductNotFoundException("pcr");

        var problem = assertProblem(handler.product(error, request()), 404, "product-not-found");

        assertEquals(error.getMessage(), problem.getDetail());
        assertNull(problem.getProperties().get("usages"));
    }

    @Test
    void componente_inexistente_vira_404() {
        assertProblem(handler.component(new ComponentNotFoundException("x"), request()), 404, "component-not-found");
    }

    @Test
    void produto_sem_sistema_vira_404() {
        assertProblem(handler.system(new SystemNotFoundException("pcr"), request()), 404, "system-not-found");
    }

    @Test
    void integracao_inexistente_vira_404() {
        assertProblem(handler.integration(new IntegrationNotFoundException("1"), request()), 404, "integration-not-found");
    }

    @Test
    void termo_inexistente_vira_404() {
        assertProblem(handler.term(new TermNotFoundException("technology:x"), request()), 404, "term-not-found");
    }
}
