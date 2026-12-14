package com.nuclea.catalog.entrypoint.model.search;

import com.nuclea.catalog.entrypoint.model.TechnologyVersionResponse;
import com.nuclea.catalog.model.search.SearchResultItem;
import java.util.List;

public record SearchItemResponse(
        String product, String component, String type, List<TechnologyVersionResponse> technologies) {

    public static SearchItemResponse fromDomain(SearchResultItem item) {
        return new SearchItemResponse(
            item.product(),
            item.component(),
            item.type().value(),
            item.technologies().stream().map(TechnologyVersionResponse::fromDomain).toList());
    }
}
