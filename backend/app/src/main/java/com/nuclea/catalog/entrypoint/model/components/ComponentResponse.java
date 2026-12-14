package com.nuclea.catalog.entrypoint.model.components;

import com.nuclea.catalog.model.component.CatalogComponent;

public record ComponentResponse(String name, String type, String description, InfoResponse info) {
    public static ComponentResponse fromDomain(CatalogComponent component) {
        return new ComponentResponse(
            component.name(),
            component.type().value(),
            component.description(),
            InfoResponse.fromDomain(component.info()));
    }
}
