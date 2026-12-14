package com.nuclea.catalog.entrypoint.model.systems;

import com.nuclea.catalog.model.system.ChosenVersion;
import jakarta.validation.constraints.NotBlank;

public record ChosenVersionRequest(@NotBlank String name, @NotBlank String version) {
    public ChosenVersion toDomain() {
        return new ChosenVersion(name, version);
    }
}
