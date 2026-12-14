package com.nuclea.catalog.entrypoint.model.patch;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
public final class PatchContext {
    private final JsonMapper mapper;
    private final Validator validator;

    public PatchContext(JsonMapper mapper, Validator validator) {
        this.mapper = mapper;
        this.validator = validator;
    }

    public JsonMapper mapper() {
        return mapper;
    }

    public JsonNode merge(Object currentResponse, JsonNode body) {
        if (body == null || !body.isObject()) {
            throw new IllegalArgumentException("O corpo da alteração deve ser um objeto JSON com os campos a alterar");
        }
        JsonNode current = mapper.valueToTree(currentResponse);
        return JsonMergePatch.apply(current, body);
    }

    public void requireUnchanged(JsonNode merged, String field, String expected) {
        if (!merged.path(field).isString() || !expected.equals(merged.path(field).asString())) {
            throw new IllegalArgumentException(
                "O campo " + field + " é o identificador e não pode ser alterado; mantenha o valor " + expected);
        }
    }

    public void requireKept(JsonNode merged, String field) {
        if (merged.path(field).isNull() || merged.path(field).isMissingNode()) {
            throw new IllegalArgumentException("O campo " + field + " é obrigatório e não pode ser removido");
        }
    }

    public void requireValid(Object request) {
        Set<ConstraintViolation<Object>> violations = validator.validate(request);
        if (violations.isEmpty()) {
            return;
        }
        String fields = violations.stream()
            .map(violation -> violation.getPropertyPath().toString())
            .sorted()
            .collect(Collectors.joining(", "));
        throw new IllegalArgumentException("Há campos obrigatórios ausentes ou vazios após a alteração: " + fields);
    }
}
