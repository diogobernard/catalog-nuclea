package com.nuclea.catalog.entrypoint.model.components;

import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ComponentRequest(
        @NotBlank String name,
        @NotBlank String type,
        String description,
        @NotNull @Valid InfoRequest info) {

    public CatalogComponent toDomain() {
        ComponentType componentType = ComponentType.fromValue(type);
        return new CatalogComponent(name, componentType, description, info.toDomain(componentType));
    }
}
