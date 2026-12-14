package com.nuclea.catalog.usecase.system;

import com.nuclea.catalog.model.system.PendingChoice;
import com.nuclea.catalog.model.system.ProductSystem;
import java.util.List;

public record SystemView(ProductSystem system, List<PendingChoice> pendingChoices) {
    public SystemView {
        pendingChoices = List.copyOf(pendingChoices);
    }
}
