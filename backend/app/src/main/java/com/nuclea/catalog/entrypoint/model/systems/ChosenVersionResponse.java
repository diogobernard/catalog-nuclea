package com.nuclea.catalog.entrypoint.model.systems;

import com.nuclea.catalog.model.system.ChosenVersion;

public record ChosenVersionResponse(String name, String version) {
    public static ChosenVersionResponse fromDomain(ChosenVersion choice) {
        return new ChosenVersionResponse(choice.name(), choice.version());
    }
}
