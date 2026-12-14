package com.nuclea.catalog.entrypoint.model.systems;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.nuclea.catalog.model.system.ProductSystem;
import com.nuclea.catalog.model.system.SystemComponent;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SystemRequest(
        @NotBlank String product,
        @Valid @JsonSetter(contentNulls = Nulls.FAIL) List<SystemComponentRequest> components) {

    public ProductSystem toDomain() {
        List<SystemComponent> items = components == null
            ? List.of()
            : components.stream().map(SystemComponentRequest::toDomain).toList();
        return new ProductSystem(product, items);
    }
}
