package com.nuclea.catalog.usecase.component;

import com.nuclea.catalog.exception.ComponentNotFoundException;
import com.nuclea.catalog.gateway.FindComponentUsagesGateway;
import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.model.component.ComponentUsages;

public final class FindComponentUsagesUseCase implements FindComponentUsages {
    private final FindComponentsGateway finder;
    private final FindComponentUsagesGateway usages;

    public FindComponentUsagesUseCase(FindComponentsGateway finder, FindComponentUsagesGateway usages) {
        this.finder = finder;
        this.usages = usages;
    }

    @Override
    public ComponentUsages execute(String name) {
        if (finder.findByName(name).isEmpty()) {
            throw new ComponentNotFoundException(name);
        }
        return usages.findUsages(name);
    }
}
