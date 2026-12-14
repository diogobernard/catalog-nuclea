package com.nuclea.catalog.gateway;

import com.nuclea.catalog.model.search.SearchCandidate;
import com.nuclea.catalog.model.search.SearchFilters;
import java.util.List;

public interface SearchCatalogGateway {
    List<SearchCandidate> findCandidates(SearchFilters filters);
}
