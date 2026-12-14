package com.nuclea.catalog.entrypoint.handlers;

import com.nuclea.catalog.exception.ComponentNotFoundException;
import com.nuclea.catalog.exception.IntegrationNotFoundException;
import com.nuclea.catalog.exception.ProductNotFoundException;
import com.nuclea.catalog.exception.SystemNotFoundException;
import com.nuclea.catalog.exception.TermNotFoundException;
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
public class NotFoundExceptionHandler {
    @ExceptionHandler(ProductNotFoundException.class)
    ResponseEntity<ProblemDetail> product(ProductNotFoundException error, HttpServletRequest request) {
        return respond("product-not-found", error, request);
    }

    @ExceptionHandler(ComponentNotFoundException.class)
    ResponseEntity<ProblemDetail> component(ComponentNotFoundException error, HttpServletRequest request) {
        return respond("component-not-found", error, request);
    }

    @ExceptionHandler(SystemNotFoundException.class)
    ResponseEntity<ProblemDetail> system(SystemNotFoundException error, HttpServletRequest request) {
        return respond("system-not-found", error, request);
    }

    @ExceptionHandler(IntegrationNotFoundException.class)
    ResponseEntity<ProblemDetail> integration(IntegrationNotFoundException error, HttpServletRequest request) {
        return respond("integration-not-found", error, request);
    }

    @ExceptionHandler(TermNotFoundException.class)
    ResponseEntity<ProblemDetail> term(TermNotFoundException error, HttpServletRequest request) {
        return respond("term-not-found", error, request);
    }

    private static ResponseEntity<ProblemDetail> respond(String code, RuntimeException error, HttpServletRequest request) {
        return ProblemDetails.respond(ProblemDetails.problem(HttpStatus.NOT_FOUND, code, error.getMessage()), request);
    }
}
