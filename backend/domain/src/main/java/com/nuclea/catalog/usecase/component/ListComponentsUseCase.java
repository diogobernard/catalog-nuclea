package com.nuclea.catalog.usecase.component;

import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentType;
import java.util.List;

public final class ListComponentsUseCase implements ListComponents {
    private final FindComponentsGateway components;

    public ListComponentsUseCase(FindComponentsGateway components) {
        this.components = components;
    }

    @Override
    public List<CatalogComponent> execute(ComponentType typeOrNull) {
        return components.list(typeOrNull);
    }
}
