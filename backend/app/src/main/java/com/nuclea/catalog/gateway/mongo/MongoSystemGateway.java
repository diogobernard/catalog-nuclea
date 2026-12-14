package com.nuclea.catalog.gateway.mongo;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

import com.nuclea.catalog.exception.SystemAlreadyExistsException;
import com.nuclea.catalog.gateway.FindSystemGateway;
import com.nuclea.catalog.gateway.SaveSystemGateway;
import com.nuclea.catalog.model.system.ProductSystem;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

@Component
public class MongoSystemGateway implements FindSystemGateway, SaveSystemGateway {
    private static final String RESOURCE = "systems";
    private static final String PRODUCT_FIELD = "product";
    private static final String COMPONENT_FIELD = "components.component";

    private final MongoOperations mongo;
    private final MongoFailureHandler failures;

    public MongoSystemGateway(MongoOperations mongo, MongoFailureHandler failures) {
        this.mongo = mongo;
        this.failures = failures;
    }

    @Override
    public ProductSystem insert(ProductSystem system) {
        var context = MongoOperationContext.begin(RESOURCE, "criar", "product=" + system.product());
        try {
            return mongo.insert(SystemDocument.fromDomain(system), RESOURCE).toDomain();
        } catch (DuplicateKeyException duplicate) {
            throw new SystemAlreadyExistsException(system.product(), duplicate);
        } catch (DataAccessException failure) {
            throw failures.translate(context, failure);
        }
    }

    @Override
    public void update(ProductSystem previous, ProductSystem updated) {
        Update changes = SystemDocument.changes(previous, updated);
        if (changes.getUpdateObject().isEmpty()) {
            return;
        }
        var context = MongoOperationContext.begin(RESOURCE, "editar", "product=" + updated.product());
        try {
            mongo.updateFirst(byProduct(updated.product()), changes, SystemDocument.class, RESOURCE);
        } catch (DataAccessException failure) {
            throw failures.translate(context, failure);
        }
    }

    @Override
    public Optional<ProductSystem> findByProduct(String product) {
        var context = MongoOperationContext.begin(RESOURCE, "consultar", "product=" + product);
        try {
            return Optional.ofNullable(mongo.findOne(byProduct(product), SystemDocument.class, RESOURCE))
                .map(SystemDocument::toDomain);
        } catch (DataAccessException failure) {
            throw failures.translate(context, failure);
        }
    }

    @Override
    public List<ProductSystem> findByComponent(String component) {
        var context = MongoOperationContext.begin(RESOURCE, "listar", "componente=" + component);
        try {
            Query query = query(where(COMPONENT_FIELD).is(component));
            return mongo.find(query, SystemDocument.class, RESOURCE).stream().map(SystemDocument::toDomain).toList();
        } catch (DataAccessException failure) {
            throw failures.translate(context, failure);
        }
    }

    private static Query byProduct(String product) {
        return query(where(PRODUCT_FIELD).is(product));
    }
}
