package com.nuclea.catalog.entrypoint.model.components;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nuclea.catalog.model.component.StackItem;
import java.util.List;

public record StackItemResponse(
        String name,
        String version,
        @JsonProperty("available_versions") List<String> availableVersions) {

    public static StackItemResponse fromDomain(StackItem item) {
        return switch (item) {
            case StackItem.FixedVersion fixed -> new StackItemResponse(fixed.name(), fixed.version(), null);
            case StackItem.AvailableVersions available ->
                new StackItemResponse(available.name(), null, available.versions());
        };
    }
}
