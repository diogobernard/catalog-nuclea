package com.nuclea.catalog.entrypoint.model.components;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nuclea.catalog.model.component.StackItem;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record StackItemRequest(
        @NotBlank String name,
        String version,
        @JsonProperty("available_versions") List<String> availableVersions) {

    public StackItem toDomain() {
        boolean hasVersion = version != null && !version.isBlank();
        boolean hasAvailableVersions = availableVersions != null && !availableVersions.isEmpty();
        if (hasVersion == hasAvailableVersions) {
            throw new IllegalArgumentException(
                "O item de stack " + name + " deve ter version (versão fixa) ou available_versions "
                    + "(versões escolhidas por produto), e não os dois nem nenhum");
        }
        if (hasVersion) {
            return new StackItem.FixedVersion(name, version);
        }
        return new StackItem.AvailableVersions(name, availableVersions);
    }
}
