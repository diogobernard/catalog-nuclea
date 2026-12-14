package com.nuclea.catalog.entrypoint.handlers;

import com.nuclea.catalog.entrypoint.model.ErrorFieldResponse;
import com.nuclea.catalog.gateway.mongo.DatabaseFailureException;
import com.nuclea.catalog.gateway.mongo.LogSanitizer;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    static final String ERRORS = "errors";
    static final String INVALID_REQUEST = "invalid-request";
    static final String MALFORMED_BODY =
        "O corpo da requisição não é um JSON válido ou tem valores com tipo incorreto. Corrija o corpo e envie novamente.";
    static final String DATABASE_UNAVAILABLE =
        "O banco do catálogo não respondeu. Tente novamente em instantes; se estava gravando, consulte o registro antes de repetir.";
    static final String UNEXPECTED =
        "Ocorreu um erro inesperado. Tente novamente; se persistir, informe a equipe responsável.";

    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException error, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<ErrorFieldResponse> fields = error.getBindingResult().getFieldErrors().stream()
            .map(field -> new ErrorFieldResponse(field.getField(), field.getDefaultMessage()))
            .toList();
        ProblemDetail problem = ProblemDetails.problem(
            HttpStatus.BAD_REQUEST, INVALID_REQUEST, "Há campos inválidos na requisição. Corrija-os e envie novamente.");
        problem.setProperty(ERRORS, fields);
        return handleExceptionInternal(error, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException error, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = ProblemDetails.problem(HttpStatus.BAD_REQUEST, INVALID_REQUEST, MALFORMED_BODY);
        return handleExceptionInternal(error, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(
            MissingServletRequestParameterException error, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String detail = "O parâmetro " + error.getParameterName() + " é obrigatório. Informe-o e envie novamente.";
        ProblemDetail problem = ProblemDetails.problem(HttpStatus.BAD_REQUEST, INVALID_REQUEST, detail);
        problem.setProperty(ERRORS, List.of(new ErrorFieldResponse(error.getParameterName(), detail)));
        return handleExceptionInternal(error, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ProblemDetail> invariant(IllegalArgumentException error, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetails.problem(HttpStatus.BAD_REQUEST, INVALID_REQUEST, error.getMessage());
        problem.setProperty(ERRORS, List.of(new ErrorFieldResponse(null, error.getMessage())));
        return ProblemDetails.respond(problem, request);
    }

    @ExceptionHandler(DatabaseFailureException.class)
    ResponseEntity<ProblemDetail> databaseUnavailable(DatabaseFailureException error, HttpServletRequest request) {
        ProblemDetail problem =
            ProblemDetails.problem(HttpStatus.SERVICE_UNAVAILABLE, "database-unavailable", DATABASE_UNAVAILABLE);
        return ProblemDetails.respond(problem, request);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ProblemDetail> unexpected(Exception error, HttpServletRequest request) {
        LOG.error("evento=erro_inesperado recurso=api tipoErro={} mensagemOriginal=\"{}\"",
            error.getClass().getSimpleName(), LogSanitizer.sanitize(error.getMessage()));
        ProblemDetail problem = ProblemDetails.problem(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error", UNEXPECTED);
        return ProblemDetails.respond(problem, request);
    }
}
