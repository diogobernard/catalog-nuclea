package com.nuclea.catalog.entrypoint.search;

import com.nuclea.catalog.entrypoint.model.search.SearchRequest;
import com.nuclea.catalog.entrypoint.model.search.SearchResponse;
import com.nuclea.catalog.usecase.search.SearchCatalog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SearchController {
    private final SearchCatalog searchCatalog;

    public SearchController(SearchCatalog searchCatalog) {
        this.searchCatalog = searchCatalog;
    }

    @GetMapping("/search")
    public SearchResponse search(SearchRequest request) {
        var result = searchCatalog.execute(request.toDomain());
        return request.page() == null ? SearchResponse.fromDomain(result) : SearchResponse.page(result);
    }
}
