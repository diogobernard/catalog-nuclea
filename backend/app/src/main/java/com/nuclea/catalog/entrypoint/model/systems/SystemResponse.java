package com.nuclea.catalog.entrypoint.model.systems;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nuclea.catalog.entrypoint.model.PendingChoiceResponse;
import com.nuclea.catalog.model.system.ProductSystem;
import com.nuclea.catalog.usecase.system.SystemView;
import java.util.List;

public record SystemResponse(
        String product,
        List<SystemComponentResponse> components,
        @JsonProperty("pending_choices") List<PendingChoiceResponse> pendingChoices) {

    public static SystemResponse fromDomain(ProductSystem system) {
        List<SystemComponentResponse> items = system.components().stream().map(SystemComponentResponse::fromDomain).toList();
        return new SystemResponse(system.product(), items, List.of());
    }

    public static SystemResponse fromDomain(SystemView view) {
        List<PendingChoiceResponse> pending = view.pendingChoices().stream().map(PendingChoiceResponse::fromDomain).toList();
        SystemResponse system = fromDomain(view.system());
        return new SystemResponse(system.product(), system.components(), pending);
    }
}
