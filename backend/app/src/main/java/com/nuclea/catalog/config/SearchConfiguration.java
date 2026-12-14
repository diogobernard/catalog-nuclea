package com.nuclea.catalog.config;

import com.nuclea.catalog.gateway.FindDictionaryTermGateway;
import com.nuclea.catalog.gateway.SearchCatalogGateway;
import com.nuclea.catalog.usecase.search.SearchCatalog;
import com.nuclea.catalog.usecase.search.SearchCatalogUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class SearchConfiguration {
    @Bean
    SearchCatalog searchCatalog(FindDictionaryTermGateway terms, SearchCatalogGateway search) {
        return new SearchCatalogUseCase(terms, search);
    }
}
