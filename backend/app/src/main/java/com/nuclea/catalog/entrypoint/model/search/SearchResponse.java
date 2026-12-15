package com.nuclea.catalog.entrypoint.model.search;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nuclea.catalog.model.search.SearchFilters;
import com.nuclea.catalog.model.search.SearchResult;
import java.util.List;

public record SearchResponse(List<SearchItemResponse> items, @JsonProperty("has_next") Boolean hasNext) {
    public static SearchResponse page(SearchResult result) {
        var items = result.items().stream().limit(SearchFilters.PAGE_SIZE).map(SearchItemResponse::fromDomain).toList();
        return new SearchResponse(items, result.items().size() > SearchFilters.PAGE_SIZE);
    }

    public static SearchResponse fromDomain(SearchResult result) {
        return new SearchResponse(result.items().stream().map(SearchItemResponse::fromDomain).toList(), null);
    }
}
