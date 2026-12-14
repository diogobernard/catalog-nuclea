package com.nuclea.catalog.gateway.mongo;

import com.nuclea.catalog.model.component.ApplicationInfo;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentInfo;
import com.nuclea.catalog.model.component.ComponentKind;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.component.ExternalInfo;
import com.nuclea.catalog.model.component.Language;
import com.nuclea.catalog.model.component.ResourceInfo;
import com.nuclea.catalog.model.component.StackItem;
import com.nuclea.catalog.model.search.SearchCandidate;
import java.util.List;
import java.util.Objects;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Field;

record SearchRow(
        @Id String name,
        String type,
        String description,
        Info info,
        SystemItemDocument item,
        String product,
        Boolean active) {

    SearchCandidate toCandidate() {
        ComponentType componentType = ComponentType.fromValue(type);
        var component = new CatalogComponent(name, componentType, description, info.toDomain(componentType));
        boolean productActive = active == null || active;
        return new SearchCandidate(product, productActive, component, item == null ? null : item.toDomain());
    }

    record Info(Language language, List<Stack> stack, String technology, String kind, String version) {
        ComponentInfo toDomain(ComponentType type) {
            return switch (type) {
                case APPLICATION -> new ApplicationInfo(language, stackItems());
                case DATABASE, MESSAGING -> new ResourceInfo(technology, ComponentKind.fromValue(kind), version);
                case EXTERNAL -> new ExternalInfo(ComponentKind.fromValue(kind));
            };
        }

        private List<StackItem> stackItems() {
            return Objects.requireNonNullElse(stack, List.<Stack>of()).stream().map(Stack::toDomain).toList();
        }
    }

    record Stack(String name, String version, @Field("available_versions") List<String> availableVersions) {
        StackItem toDomain() {
            if (availableVersions == null) {
                return new StackItem.FixedVersion(name, version);
            }
            return new StackItem.AvailableVersions(name, availableVersions);
        }
    }
}
