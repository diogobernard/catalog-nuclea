package com.nuclea.catalog.model.search;

import java.util.List;

public record SearchResult(List<SearchResultItem> items) {
    public SearchResult {
        items = List.copyOf(items);
    }

    public static SearchResult empty() {
        return new SearchResult(List.of());
    }
}
