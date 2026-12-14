package com.nuclea.catalog.entrypoint.model.search;

import com.nuclea.catalog.model.search.SearchResult;
import java.util.List;

public record SearchResponse(List<SearchItemResponse> items) {
    public static SearchResponse fromDomain(SearchResult result) {
        return new SearchResponse(result.items().stream().map(SearchItemResponse::fromDomain).toList());
    }
}
