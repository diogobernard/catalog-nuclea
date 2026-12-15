package com.nuclea.catalog.entrypoint.model.search;

import com.nuclea.catalog.model.search.SearchFilters;
import org.springframework.web.bind.annotation.BindParam;

public record SearchRequest(
        String product,
        String component,
        String technology,
        String version,
        @BindParam("include_inactive") Boolean includeInactive,
        Integer page) {

    public SearchFilters toDomain() {
        if (page != null && page < 1) {
            throw new IllegalArgumentException("A página deve ser positiva.");
        }
        return new SearchFilters(product, component, technology, version, Boolean.TRUE.equals(includeInactive), page);
    }
}
