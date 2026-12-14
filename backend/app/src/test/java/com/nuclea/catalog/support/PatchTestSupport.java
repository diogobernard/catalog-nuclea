package com.nuclea.catalog.support;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.nuclea.catalog.entrypoint.model.patch.PatchContext;
import jakarta.validation.Validation;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public final class PatchTestSupport {
    private static final JsonMapper MAPPER = JsonMapper.builder()
        .changeDefaultPropertyInclusion(current -> current.withValueInclusion(JsonInclude.Include.NON_EMPTY))
        .build();

    private PatchTestSupport() {
    }

    public static JsonMapper mapper() {
        return MAPPER;
    }

    public static PatchContext context() {
        return new PatchContext(MAPPER, Validation.buildDefaultValidatorFactory().getValidator());
    }

    public static JsonNode json(String text) {
        return MAPPER.readTree(text);
    }
}
