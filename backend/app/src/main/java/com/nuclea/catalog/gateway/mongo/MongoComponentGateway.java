package com.nuclea.catalog.gateway.mongo;

import static org.springframework.data.mongodb.core.query.Criteria.where;

import com.nuclea.catalog.exception.ComponentNameInUseException;
import com.nuclea.catalog.gateway.DeleteComponentGateway;
import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.gateway.SaveComponentGateway;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

@Component
public final class MongoComponentGateway
        implements FindComponentsGateway, SaveComponentGateway, DeleteComponentGateway {
    private static final String RESOURCE = "components";
    private static final String ID_FIELD = "_id";
    private static final String COMPONENT_IDENTIFIER = "componente=";

    private final MongoOperations mongo;
    private final MongoGuard guard;

    public MongoComponentGateway(MongoOperations mongo, MongoGuard guard) {
        this.mongo = mongo;
        this.guard = guard;
    }

    @Override
    public CatalogComponent insert(CatalogComponent component) {
        MongoOperationContext context = begin("criar", component.name());
        try {
            return guard.call(context, () -> mongo.insert(ComponentDocument.fromDomain(component))).toDomain();
        } catch (DuplicateKeyException duplicate) {
            throw new ComponentNameInUseException(component.name(), duplicate);
        }
    }

    @Override
    public void update(CatalogComponent previous, CatalogComponent updated) {
        Update update = ComponentDocument.changes(previous, updated);
        if (update.getUpdateObject().isEmpty()) {
            return;
        }
        Query byName = Query.query(where(ID_FIELD).is(updated.name()));
        guard.run(begin("editar", updated.name()), () -> mongo.updateFirst(byName, update, ComponentDocument.class));
    }

    @Override
    public Optional<CatalogComponent> findByName(String name) {
        MongoOperationContext context = begin("consultar", name);
        ComponentDocument found = guard.call(context, () -> mongo.findById(name, ComponentDocument.class));
        return Optional.ofNullable(found).map(ComponentDocument::toDomain);
    }

    @Override
    public List<CatalogComponent> findByNames(Collection<String> names) {
        Query query = Query.query(where(ID_FIELD).in(names)).with(Sort.by(ID_FIELD));
        return find(begin("consultar", String.join(",", names)), query);
    }

    @Override
    public List<CatalogComponent> list(ComponentType typeOrNull) {
        Query query = new Query().with(Sort.by(ID_FIELD));
        if (typeOrNull != null) {
            query.addCriteria(where("type").is(typeOrNull.value()));
        }
        return find(MongoOperationContext.begin(RESOURCE, "listar", "tipo=" + typeOrNull), query);
    }

    @Override
    public void delete(String name) {
        Query byName = Query.query(where(ID_FIELD).is(name));
        guard.run(begin("excluir", name), () -> mongo.remove(byName, ComponentDocument.class));
    }

    private List<CatalogComponent> find(MongoOperationContext context, Query query) {
        return guard.call(context, () -> mongo.find(query, ComponentDocument.class)).stream()
            .map(ComponentDocument::toDomain)
            .toList();
    }

    private static MongoOperationContext begin(String operation, String name) {
        return MongoOperationContext.begin(RESOURCE, operation, COMPONENT_IDENTIFIER + name);
    }
}
