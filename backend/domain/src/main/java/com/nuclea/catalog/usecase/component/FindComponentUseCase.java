package com.nuclea.catalog.usecase.component;

import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.model.component.CatalogComponent;
import java.util.Optional;

public final class FindComponentUseCase implements FindComponent {
    private final FindComponentsGateway components;

    public FindComponentUseCase(FindComponentsGateway components) {
        this.components = components;
    }

    @Override
    public Optional<CatalogComponent> execute(String name) {
        return components.findByName(name);
    }
}
