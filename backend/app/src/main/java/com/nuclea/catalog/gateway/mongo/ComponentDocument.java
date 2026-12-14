package com.nuclea.catalog.gateway.mongo;

import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentType;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.query.Update;

@Document("components")
record ComponentDocument(@Id String name, String type, String description, ComponentInfoDocument info) {

    static ComponentDocument fromDomain(CatalogComponent component) {
        return new ComponentDocument(
            component.name(),
            component.type().value(),
            component.description(),
            ComponentInfoDocument.fromDomain(component.info()));
    }

    CatalogComponent toDomain() {
        ComponentType componentType = ComponentType.fromValue(type);
        return new CatalogComponent(name, componentType, description, info.toDomain(componentType, name));
    }

    static Update changes(CatalogComponent previous, CatalogComponent updated) {
        ComponentDocument before = fromDomain(previous);
        ComponentDocument after = fromDomain(updated);
        DocumentChanges changes = new DocumentChanges().diff("description", before.description, after.description);
        if (!before.type.equals(after.type)) {
            return changes.diff("type", before.type, after.type).diff("info", before.info, after.info).update();
        }
        return before.info.collectChanges(after.info, changes).update();
    }
}
