package com.nuclea.catalog.usecase.component;

import com.nuclea.catalog.exception.ComponentInUseException;
import com.nuclea.catalog.exception.ComponentNotFoundException;
import com.nuclea.catalog.gateway.DeleteComponentGateway;
import com.nuclea.catalog.gateway.FindComponentUsagesGateway;
import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.model.component.ComponentUsages;

public final class DeleteComponentUseCase implements DeleteComponent {
    private final FindComponentsGateway finder;
    private final FindComponentUsagesGateway usages;
    private final DeleteComponentGateway deleter;

    public DeleteComponentUseCase(
            FindComponentsGateway finder, FindComponentUsagesGateway usages, DeleteComponentGateway deleter) {
        this.finder = finder;
        this.usages = usages;
        this.deleter = deleter;
    }

    @Override
    public void execute(String name) {
        if (finder.findByName(name).isEmpty()) {
            throw new ComponentNotFoundException(name);
        }
        ComponentUsages found = usages.findUsages(name);
        if (found.isUsed()) {
            throw new ComponentInUseException(found);
        }
        deleter.delete(name);
    }
}
