package com.nuclea.catalog.gateway.mongo;

import com.nuclea.catalog.model.component.StackItem;
import java.util.List;
import org.springframework.data.mongodb.core.mapping.Field;

record StackItemDocument(String name, String version, @Field("available_versions") List<String> availableVersions) {

    static StackItemDocument fromDomain(StackItem item) {
        return switch (item) {
            case StackItem.FixedVersion fixed -> new StackItemDocument(fixed.name(), fixed.version(), null);
            case StackItem.AvailableVersions available ->
                new StackItemDocument(available.name(), null, available.versions());
        };
    }

    boolean isWellFormed() {
        return hasAvailableVersions() || (version != null && !version.isBlank());
    }

    StackItem toDomain() {
        if (hasAvailableVersions()) {
            return new StackItem.AvailableVersions(name, availableVersions);
        }
        return new StackItem.FixedVersion(name, version);
    }

    private boolean hasAvailableVersions() {
        return availableVersions != null && !availableVersions.isEmpty();
    }
}
