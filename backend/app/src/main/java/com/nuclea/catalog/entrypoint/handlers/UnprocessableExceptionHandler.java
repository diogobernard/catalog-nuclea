package com.nuclea.catalog.entrypoint.handlers;

import com.nuclea.catalog.entrypoint.model.PendingChoiceResponse;
import com.nuclea.catalog.exception.DuplicateSystemComponentException;
import com.nuclea.catalog.exception.IntegrationOutsideProductException;
import com.nuclea.catalog.exception.InvalidPermissionException;
import com.nuclea.catalog.exception.MissingProtocolException;
import com.nuclea.catalog.exception.MissingVersionChoiceException;
import com.nuclea.catalog.exception.UnknownComponentsException;
import com.nuclea.catalog.exception.UnknownDictionaryTermException;
import com.nuclea.catalog.exception.UnknownProductException;
import com.nuclea.catalog.exception.VersionNotAvailableException;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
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
public class UnprocessableExceptionHandler {
    @ExceptionHandler(UnknownProductException.class)
    ResponseEntity<ProblemDetail> unknownProduct(UnknownProductException error, HttpServletRequest request) {
        return respond(problem("unknown-product", error), request);
    }

    @ExceptionHandler(UnknownComponentsException.class)
    ResponseEntity<ProblemDetail> unknownComponents(UnknownComponentsException error, HttpServletRequest request) {
        ProblemDetail problem = problem("unknown-components", error);
        problem.setProperty("components", error.components());
        return respond(problem, request);
    }

    @ExceptionHandler(DuplicateSystemComponentException.class)
    ResponseEntity<ProblemDetail> duplicateComponent(DuplicateSystemComponentException error, HttpServletRequest request) {
        ProblemDetail problem = problem("duplicate-system-component", error);
        problem.setProperty("components", error.components());
        return respond(problem, request);
    }

    @ExceptionHandler(VersionNotAvailableException.class)
    ResponseEntity<ProblemDetail> versionNotAvailable(VersionNotAvailableException error, HttpServletRequest request) {
        ProblemDetail problem = problem("version-not-available", error);
        problem.setProperty("component", error.component());
        problem.setProperty("technology", error.technology());
        problem.setProperty("version", error.version());
        problem.setProperty("available_versions", error.availableVersions());
        return respond(problem, request);
    }

    @ExceptionHandler(MissingVersionChoiceException.class)
    ResponseEntity<ProblemDetail> missingChoice(MissingVersionChoiceException error, HttpServletRequest request) {
        ProblemDetail problem = problem("missing-version-choice", error);
        problem.setProperty("pending", error.pending().stream().map(PendingChoiceResponse::fromDomain).toList());
        return respond(problem, request);
    }

    @ExceptionHandler(IntegrationOutsideProductException.class)
    ResponseEntity<ProblemDetail> outsideProduct(IntegrationOutsideProductException error, HttpServletRequest request) {
        ProblemDetail problem = problem("integration-outside-product", error);
        problem.setProperty("components", error.components());
        return respond(problem, request);
    }

    @ExceptionHandler(MissingProtocolException.class)
    ResponseEntity<ProblemDetail> missingProtocol(MissingProtocolException error, HttpServletRequest request) {
        return respond(problem("missing-protocol", error), request);
    }

    @ExceptionHandler(InvalidPermissionException.class)
    ResponseEntity<ProblemDetail> invalidPermission(InvalidPermissionException error, HttpServletRequest request) {
        return respond(problem("invalid-permission", error), request);
    }

    @ExceptionHandler(UnknownDictionaryTermException.class)
    ResponseEntity<ProblemDetail> unknownTerm(UnknownDictionaryTermException error, HttpServletRequest request) {
        ProblemDetail problem = problem("unknown-term", error);
        problem.setProperty("field", error.field());
        problem.setProperty("categories", error.categories().stream().map(DictionaryCategory::value).toList());
        problem.setProperty("value", error.value());
        return respond(problem, request);
    }

    private static ProblemDetail problem(String code, RuntimeException error) {
        return ProblemDetails.problem(HttpStatus.UNPROCESSABLE_ENTITY, code, error.getMessage());
    }

    private static ResponseEntity<ProblemDetail> respond(ProblemDetail problem, HttpServletRequest request) {
        return ProblemDetails.respond(problem, request);
    }
}
