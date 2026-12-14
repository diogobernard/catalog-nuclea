package com.nuclea.catalog.entrypoint.handlers;

import com.nuclea.catalog.entrypoint.model.IntegrationRefResponse;
import com.nuclea.catalog.entrypoint.model.UsagesResponse;
import com.nuclea.catalog.exception.ChosenVersionInUseException;
import com.nuclea.catalog.exception.ComponentHasIntegrationsException;
import com.nuclea.catalog.exception.ComponentInUseException;
import com.nuclea.catalog.exception.ComponentNameInUseException;
import com.nuclea.catalog.exception.DuplicateIntegrationException;
import com.nuclea.catalog.exception.ProductInactiveException;
import com.nuclea.catalog.exception.ProductNameInUseException;
import com.nuclea.catalog.exception.SystemAlreadyExistsException;
import com.nuclea.catalog.exception.TermKeyInUseException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ConflictExceptionHandler {
    @ExceptionHandler(ProductNameInUseException.class)
    ResponseEntity<ProblemDetail> productName(ProductNameInUseException error, HttpServletRequest request) {
        return respond(problem("product-name-in-use", error), request);
    }

    @ExceptionHandler(ComponentNameInUseException.class)
    ResponseEntity<ProblemDetail> componentName(ComponentNameInUseException error, HttpServletRequest request) {
        return respond(problem("component-name-in-use", error), request);
    }

    @ExceptionHandler(ComponentInUseException.class)
    ResponseEntity<ProblemDetail> componentInUse(ComponentInUseException error, HttpServletRequest request) {
        ProblemDetail problem = problem("component-in-use", error);
        problem.setProperty("usages", UsagesResponse.fromDomain(error.usages()));
        return respond(problem, request);
    }

    @ExceptionHandler(ChosenVersionInUseException.class)
    ResponseEntity<ProblemDetail> chosenVersion(ChosenVersionInUseException error, HttpServletRequest request) {
        ProblemDetail problem = problem("chosen-version-in-use", error);
        problem.setProperty("technology", error.technology());
        problem.setProperty("version", error.version());
        problem.setProperty("products", error.products());
        return respond(problem, request);
    }

    @ExceptionHandler(SystemAlreadyExistsException.class)
    ResponseEntity<ProblemDetail> systemExists(SystemAlreadyExistsException error, HttpServletRequest request) {
        return respond(problem("system-already-exists", error), request);
    }

    @ExceptionHandler(ComponentHasIntegrationsException.class)
    ResponseEntity<ProblemDetail> hasIntegrations(ComponentHasIntegrationsException error, HttpServletRequest request) {
        ProblemDetail problem = problem("component-has-integrations", error);
        problem.setProperty("integrations", error.integrations().stream().map(IntegrationRefResponse::fromDomain).toList());
        return respond(problem, request);
    }

    @ExceptionHandler(DuplicateIntegrationException.class)
    ResponseEntity<ProblemDetail> duplicateIntegration(DuplicateIntegrationException error, HttpServletRequest request) {
        return respond(problem("duplicate-integration", error), request);
    }

    @ExceptionHandler(ProductInactiveException.class)
    ResponseEntity<ProblemDetail> productInactive(ProductInactiveException error, HttpServletRequest request) {
        return respond(problem("product-inactive", error), request);
    }

    @ExceptionHandler(TermKeyInUseException.class)
    ResponseEntity<ProblemDetail> termKey(TermKeyInUseException error, HttpServletRequest request) {
        ProblemDetail problem = problem("term-key-in-use", error);
        problem.setProperty("existing_id", error.existingId());
        return respond(problem, request);
    }

    private static ProblemDetail problem(String code, RuntimeException error) {
        return ProblemDetails.problem(HttpStatus.CONFLICT, code, error.getMessage());
    }

    private static ResponseEntity<ProblemDetail> respond(ProblemDetail problem, HttpServletRequest request) {
        return ProblemDetails.respond(problem, request);
    }
}
