package com.nuclea.catalog.entrypoint.handlers;

import static com.nuclea.catalog.entrypoint.handlers.ProblemAssertions.assertProblem;
import static com.nuclea.catalog.entrypoint.handlers.ProblemAssertions.request;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.entrypoint.model.ErrorFieldResponse;
import com.nuclea.catalog.gateway.mongo.DatabaseFailureException;
import com.nuclea.catalog.support.LogCapture;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.context.request.ServletWebRequest;

class ApiExceptionHandlerTest {
    private static final String MONGO_URI = "mongodb://<USUARIO_FICTICIO>:<DB_PASSWORD_FICTICIA>@localhost:27017/catalog";

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void campo_obrigatorio_ausente_vira_400_com_a_lista_de_erros() throws Exception {
        var bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        bindingResult.addError(new FieldError("request", "origin_id", "não deve estar em branco"));
        var parameter = new MethodParameter(Object.class.getMethod("toString"), -1);
        var error = new MethodArgumentNotValidException(parameter, bindingResult);

        var response = handler.handleMethodArgumentNotValid(
            error, new HttpHeaders(), HttpStatus.BAD_REQUEST, new ServletWebRequest(request()));

        var problem = assertInstanceOf(ProblemDetail.class, response.getBody());
        assertEquals(400, response.getStatusCode().value());
        assertEquals("invalid-request", problem.getProperties().get("code"));
        assertEquals(List.of(new ErrorFieldResponse("origin_id", "não deve estar em branco")), problem.getProperties().get("errors"));
    }

    @Test
    void json_malformado_vira_400_sem_repassar_detalhes_do_parser() {
        var error = new HttpMessageNotReadableException("Unexpected token", new MockHttpInputMessage(new byte[0]));

        var response = handler.handleHttpMessageNotReadable(
            error, new HttpHeaders(), HttpStatus.BAD_REQUEST, new ServletWebRequest(request()));

        var problem = assertInstanceOf(ProblemDetail.class, response.getBody());
        assertEquals(ApiExceptionHandler.MALFORMED_BODY, problem.getDetail());
        assertEquals("invalid-request", problem.getProperties().get("code"));
    }

    @Test
    void parametro_obrigatorio_ausente_vira_400_com_o_nome_do_parametro() {
        var error = new MissingServletRequestParameterException("product", "String");

        var response = handler.handleMissingServletRequestParameter(
            error, new HttpHeaders(), HttpStatus.BAD_REQUEST, new ServletWebRequest(request()));

        var problem = assertInstanceOf(ProblemDetail.class, response.getBody());
        assertEquals(400, response.getStatusCode().value());
        assertEquals("invalid-request", problem.getProperties().get("code"));
        assertEquals("O parâmetro product é obrigatório. Informe-o e envie novamente.", problem.getDetail());
        assertEquals(
            List.of(new ErrorFieldResponse("product", problem.getDetail())), problem.getProperties().get("errors"));
    }

    @Test
    void invariante_violada_vira_400_com_a_mensagem_do_modelo() {
        var error = new IllegalArgumentException("A sigla do produto \"PCR\" é inválida");

        var problem = assertProblem(handler.invariant(error, request()), 400, "invalid-request");

        assertEquals(error.getMessage(), problem.getDetail());
        assertEquals(List.of(new ErrorFieldResponse(null, error.getMessage())), problem.getProperties().get("errors"));
    }

    @Test
    void falha_de_banco_vira_503_sem_a_mensagem_do_driver() {
        var error = new DatabaseFailureException("Timed out connecting to " + MONGO_URI, new IllegalStateException());

        var problem = assertProblem(handler.databaseUnavailable(error, request()), 503, "database-unavailable");

        assertEquals(ApiExceptionHandler.DATABASE_UNAVAILABLE, problem.getDetail());
        assertFalse(problem.getDetail().contains("mongodb"));
    }

    @Test
    void erro_inesperado_vira_500_e_registra_a_mensagem_sanitizada_sem_stack_trace() {
        try (LogCapture capture = LogCapture.of(ApiExceptionHandler.class)) {
            var error = new IllegalStateException("Falha em " + MONGO_URI);

            var problem = assertProblem(handler.unexpected(error, request()), 500, "internal-error");

            assertEquals(ApiExceptionHandler.UNEXPECTED, problem.getDetail());
            assertEquals(1, capture.events().size());
            var event = capture.events().get(0);
            assertTrue(event.getFormattedMessage().contains("evento=erro_inesperado"));
            assertTrue(event.getFormattedMessage().contains("[REMOVIDO]"));
            assertFalse(event.getFormattedMessage().contains("DB_PASSWORD"));
            assertEquals(null, event.getThrowableProxy());
        }
    }
}
