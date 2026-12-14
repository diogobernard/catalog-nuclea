package com.nuclea.catalog.entrypoint.model;

import com.nuclea.catalog.model.component.ComponentUsages;
import java.util.List;

public record UsagesResponse(
        String component, List<ProductRefResponse> products, List<IntegrationRefResponse> integrations) {

    public static UsagesResponse fromDomain(ComponentUsages usages) {
        return new UsagesResponse(
            usages.component(),
            usages.products().stream().map(ProductRefResponse::fromDomain).toList(),
            usages.integrations().stream().map(IntegrationRefResponse::fromDomain).toList());
    }
}
