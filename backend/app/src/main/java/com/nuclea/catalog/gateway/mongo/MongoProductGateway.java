package com.nuclea.catalog.gateway.mongo;

import static org.springframework.data.mongodb.core.query.Criteria.where;

import com.nuclea.catalog.exception.ProductNameInUseException;
import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.gateway.SaveProductGateway;
import com.nuclea.catalog.model.product.Product;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

@Component
public final class MongoProductGateway implements FindProductGateway, SaveProductGateway {
    private static final String RESOURCE = "products";
    private static final String ID_FIELD = "_id";
    private static final String PRODUCT_IDENTIFIER = "produto=";

    private final MongoOperations mongo;
    private final MongoGuard guard;

    public MongoProductGateway(MongoOperations mongo, MongoGuard guard) {
        this.mongo = mongo;
        this.guard = guard;
    }

    @Override
    public Product insert(Product product) {
        MongoOperationContext context = begin("criar", PRODUCT_IDENTIFIER + product.name());
        try {
            return guard.call(context, () -> mongo.insert(ProductDocument.fromDomain(product))).toDomain();
        } catch (DuplicateKeyException duplicate) {
            throw new ProductNameInUseException(product.name(), duplicate);
        }
    }

    @Override
    public void update(Product previous, Product updated) {
        Update update = ProductDocument.changes(previous, updated);
        if (update.getUpdateObject().isEmpty()) {
            return;
        }
        MongoOperationContext context = begin("editar", PRODUCT_IDENTIFIER + updated.name());
        Query byName = Query.query(where(ID_FIELD).is(updated.name()));
        guard.run(context, () -> mongo.updateFirst(byName, update, ProductDocument.class));
    }

    @Override
    public Optional<Product> findByName(String name) {
        MongoOperationContext context = begin("consultar", PRODUCT_IDENTIFIER + name);
        ProductDocument found = guard.call(context, () -> mongo.findById(name, ProductDocument.class));
        return Optional.ofNullable(found).map(ProductDocument::toDomain);
    }

    @Override
    public List<Product> list(boolean includeInactive) {
        Query query = new Query().with(Sort.by(ID_FIELD));
        if (!includeInactive) {
            query.addCriteria(where("active").ne(false));
        }
        MongoOperationContext context = begin("listar", "incluirDesativados=" + includeInactive);
        return guard.call(context, () -> mongo.find(query, ProductDocument.class)).stream()
            .map(ProductDocument::toDomain)
            .toList();
    }

    private static MongoOperationContext begin(String operation, String identifiers) {
        return MongoOperationContext.begin(RESOURCE, operation, identifiers);
    }
}
