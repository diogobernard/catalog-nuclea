package com.nuclea.catalog.gateway.mongo;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

import com.nuclea.catalog.gateway.FindComponentUsagesGateway;
import com.nuclea.catalog.model.component.ComponentUsages;
import com.nuclea.catalog.model.component.IntegrationRef;
import com.nuclea.catalog.model.component.ProductRef;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

@Component
public class MongoComponentUsagesGateway implements FindComponentUsagesGateway {
    private static final String RESOURCE = "components";
    private static final String SYSTEMS = "systems";
    private static final String PRODUCTS = "products";
    private static final String INTEGRATIONS = "integrations";
    private static final String PRODUCT_FIELD = "product";

    private final MongoOperations mongo;
    private final MongoFailureHandler failures;

    public MongoComponentUsagesGateway(MongoOperations mongo, MongoFailureHandler failures) {
        this.mongo = mongo;
        this.failures = failures;
    }

    @Override
    public ComponentUsages findUsages(String name) {
        var context = MongoOperationContext.begin(RESOURCE, "consultar usos", "componente=" + name);
        try {
            return new ComponentUsages(name, productsUsing(name), integrationsOf(name));
        } catch (DataAccessException failure) {
            throw failures.translate(context, failure);
        }
    }

    private List<ProductRef> productsUsing(String name) {
        Query systems = query(where("components.component").is(name));
        systems.fields().include(PRODUCT_FIELD);
        List<String> names = mongo.find(systems, SystemDocument.class, SYSTEMS).stream()
            .map(SystemDocument::product)
            .toList();
        Query products = query(where("_id").in(names)).with(Sort.by("_id"));
        return mongo.find(products, ProductRefDocument.class, PRODUCTS).stream()
            .map(ProductRefDocument::toDomain)
            .toList();
    }

    private List<IntegrationRef> integrationsOf(String name) {
        Criteria involvesComponent = new Criteria().orOperator(
            where("origin_id").is(name), where("destination_id").is(name));
        Query query = query(involvesComponent).with(Sort.by(PRODUCT_FIELD, "origin_id", "destination_id"));
        return mongo.find(query, IntegrationDocument.class, INTEGRATIONS).stream()
            .map(IntegrationDocument::toRef)
            .toList();
    }
}
