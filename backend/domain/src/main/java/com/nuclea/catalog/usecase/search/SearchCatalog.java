package com.nuclea.catalog.usecase.search;

import com.nuclea.catalog.model.search.SearchFilters;
import com.nuclea.catalog.model.search.SearchResult;

public interface SearchCatalog {
    SearchResult execute(SearchFilters filters);
}
