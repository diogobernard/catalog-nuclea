package com.nuclea.catalog.gateway.mongo;

import com.mongodb.MongoException;
import com.nuclea.catalog.gateway.SearchCatalogGateway;
import com.nuclea.catalog.model.search.SearchCandidate;
import com.nuclea.catalog.model.search.SearchFilters;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;
import org.springframework.dao.DataAccessException;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.stereotype.Component;

@Component
public class MongoSearchCatalogGateway implements SearchCatalogGateway {
    private static final String RESOURCE = "components";

    private final MongoOperations mongo;
    private final MongoFailureHandler failures;

    public MongoSearchCatalogGateway(MongoOperations mongo, MongoFailureHandler failures) {
        this.mongo = mongo;
        this.failures = failures;
    }

    @Override
    public List<SearchCandidate> findCandidates(SearchFilters filters) {
        var context = MongoOperationContext.begin("search", "buscar", identifiersOf(filters));
        try {
            List<SearchCandidate> candidates = new ArrayList<>();
            for (Document row : mongo.getCollection(RESOURCE).aggregate(SearchPipeline.stages(filters))) {
                candidates.add(mongo.getConverter().read(SearchRow.class, row).toCandidate());
            }
            return candidates;
        } catch (DataAccessException | MongoException failure) {
            throw failures.translate(context, failure);
        }
    }

    private static String identifiersOf(SearchFilters filters) {
        return "product=" + filters.product() + " componente=" + filters.component()
            + " tecnologia=" + filters.technology() + " versao=" + filters.version();
    }
}
