package com.nuclea.catalog.entrypoint.model.systems;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.nuclea.catalog.model.system.ChosenVersion;
import com.nuclea.catalog.model.system.SystemComponent;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record SystemComponentRequest(
        @NotBlank String component,
        String version,
        @Valid @JsonSetter(contentNulls = Nulls.FAIL) List<ChosenVersionRequest> stack) {

    public SystemComponent toDomain() {
        List<ChosenVersion> choices = stack == null
            ? List.of()
            : stack.stream().map(ChosenVersionRequest::toDomain).toList();
        return new SystemComponent(component, version, choices);
    }
}
