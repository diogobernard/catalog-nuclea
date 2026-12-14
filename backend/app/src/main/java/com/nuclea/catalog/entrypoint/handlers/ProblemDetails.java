package com.nuclea.catalog.entrypoint.handlers;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

final class ProblemDetails {
    static final String CODE = "code";

    private static final Map<String, String> TITLES = Map.ofEntries(
        Map.entry("invalid-request", "Requisição inválida"),
        Map.entry("product-not-found", "Produto não encontrado"),
        Map.entry("component-not-found", "Componente não encontrado"),
        Map.entry("system-not-found", "Sistema não encontrado"),
        Map.entry("integration-not-found", "Integração não encontrada"),
        Map.entry("term-not-found", "Termo não encontrado"),
        Map.entry("product-name-in-use", "Sigla em uso"),
        Map.entry("component-name-in-use", "Nome de componente em uso"),
        Map.entry("component-in-use", "Componente em uso"),
        Map.entry("chosen-version-in-use", "Versão escolhida em uso"),
        Map.entry("system-already-exists", "Sistema já existe"),
        Map.entry("component-has-integrations", "Componente com integrações"),
        Map.entry("duplicate-integration", "Integração repetida"),
        Map.entry("product-inactive", "Produto desativado"),
        Map.entry("term-key-in-use", "Chave de termo em uso"),
        Map.entry("unknown-product", "Produto inexistente"),
        Map.entry("unknown-components", "Componentes inexistentes"),
        Map.entry("duplicate-system-component", "Componente repetido no sistema"),
        Map.entry("version-not-available", "Versão indisponível"),
        Map.entry("missing-version-choice", "Escolha de versão pendente"),
        Map.entry("integration-outside-product", "Integração fora do produto"),
        Map.entry("invalid-permission", "Permissão inválida"),
        Map.entry("unknown-term", "Termo inexistente no dicionário"),
        Map.entry("database-unavailable", "Banco indisponível"),
        Map.entry("internal-error", "Erro inesperado"));

    private ProblemDetails() {
    }

    static ProblemDetail problem(HttpStatus status, String code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(TITLES.get(code));
        problem.setProperty(CODE, code);
        return problem;
    }

    static ResponseEntity<ProblemDetail> respond(ProblemDetail problem, HttpServletRequest request) {
        problem.setInstance(URI.create(request.getRequestURI()));
        return ResponseEntity.status(problem.getStatus())
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(problem);
    }
}
