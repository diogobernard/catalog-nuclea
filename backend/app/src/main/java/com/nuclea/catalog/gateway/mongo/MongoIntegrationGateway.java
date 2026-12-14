package com.nuclea.catalog.gateway.mongo;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

import com.nuclea.catalog.exception.DuplicateIntegrationException;
import com.nuclea.catalog.gateway.DeleteIntegrationGateway;
import com.nuclea.catalog.gateway.FindIntegrationsGateway;
import com.nuclea.catalog.gateway.SaveIntegrationGateway;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.integration.IntegrationKey;
import java.util.List;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

@Component
public class MongoIntegrationGateway
        implements FindIntegrationsGateway, SaveIntegrationGateway, DeleteIntegrationGateway {
    private static final String RESOURCE = "integrations";
    private static final String PRODUCT_FIELD = "product";
    private static final String ORIGIN_FIELD = "origin_id";
    private static final String DESTINATION_FIELD = "destination_id";
    private static final Sort ORDER = Sort.by(ORIGIN_FIELD, DESTINATION_FIELD);

    private final MongoOperations mongo;
    private final MongoFailureHandler failures;

    public MongoIntegrationGateway(MongoOperations mongo, MongoFailureHandler failures) {
        this.mongo = mongo;
        this.failures = failures;
    }

    @Override
    public boolean exists(IntegrationKey key) {
        var context = MongoOperationContext.begin(RESOURCE, "consultar", identifiersOf(key));
        try {
            Criteria sameLink = where(PRODUCT_FIELD).is(key.product())
                .and(ORIGIN_FIELD).is(key.originId())
                .and(DESTINATION_FIELD).is(key.destinationId());
            return mongo.exists(query(sameLink), RESOURCE);
        } catch (DataAccessException failure) {
            throw failures.translate(context, failure);
        }
    }

    @Override
    public Integration insert(Integration integration) {
        var context = MongoOperationContext.begin(RESOURCE, "criar", identifiersOf(integration.key()));
        try {
            return mongo.insert(IntegrationDocument.fromDomain(integration), RESOURCE).toDomain();
        } catch (DuplicateKeyException duplicate) {
            throw new DuplicateIntegrationException(integration.key(), duplicate);
        } catch (DataAccessException failure) {
            throw failures.translate(context, failure);
        }
    }

    @Override
    public void update(Integration previous, Integration updated) {
        Update changes = IntegrationDocument.changes(previous, updated);
        if (changes.getUpdateObject().isEmpty()) {
            return;
        }
        var context = MongoOperationContext.begin(RESOURCE, "editar", "integracao=" + updated.id());
        try {
            mongo.updateFirst(byId(updated.id()), changes, IntegrationDocument.class, RESOURCE);
        } catch (DuplicateKeyException duplicate) {
            throw new DuplicateIntegrationException(updated.key(), duplicate);
        } catch (DataAccessException failure) {
            throw failures.translate(context, failure);
        }
    }

    @Override
    public Optional<Integration> findById(String id) {
        if (!ObjectId.isValid(id)) {
            return Optional.empty();
        }
        var context = MongoOperationContext.begin(RESOURCE, "consultar", "integracao=" + id);
        try {
            return Optional.ofNullable(mongo.findOne(byId(id), IntegrationDocument.class, RESOURCE))
                .map(IntegrationDocument::toDomain);
        } catch (DataAccessException failure) {
            throw failures.translate(context, failure);
        }
    }

    @Override
    public List<Integration> findByProduct(String product) {
        return list("listar", "product=" + product, query(where(PRODUCT_FIELD).is(product)));
    }

    @Override
    public List<Integration> findByProductAndComponent(String product, String component) {
        Criteria involvesComponent = new Criteria().orOperator(
            where(ORIGIN_FIELD).is(component), where(DESTINATION_FIELD).is(component));
        Query query = query(where(PRODUCT_FIELD).is(product).andOperator(involvesComponent));
        return list("listar", "product=" + product + " componente=" + component, query);
    }

    @Override
    public void delete(String id) {
        var context = MongoOperationContext.begin(RESOURCE, "excluir", "integracao=" + id);
        try {
            mongo.remove(byId(id), IntegrationDocument.class, RESOURCE);
        } catch (DataAccessException failure) {
            throw failures.translate(context, failure);
        }
    }

    private List<Integration> list(String operation, String identifiers, Query query) {
        var context = MongoOperationContext.begin(RESOURCE, operation, identifiers);
        try {
            return mongo.find(query.with(ORDER), IntegrationDocument.class, RESOURCE).stream()
                .map(IntegrationDocument::toDomain)
                .toList();
        } catch (DataAccessException failure) {
            throw failures.translate(context, failure);
        }
    }

    private static Query byId(String id) {
        return query(where("_id").is(new ObjectId(id)));
    }

    private static String identifiersOf(IntegrationKey key) {
        return "product=" + key.product() + " origin_id=" + key.originId() + " destination_id=" + key.destinationId();
    }
}
