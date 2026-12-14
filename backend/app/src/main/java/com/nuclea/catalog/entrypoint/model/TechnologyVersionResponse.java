package com.nuclea.catalog.entrypoint.model;

import com.nuclea.catalog.model.graph.TechnologyVersion;

public record TechnologyVersionResponse(String name, String version, String source) {
    public static TechnologyVersionResponse fromDomain(TechnologyVersion technology) {
        return new TechnologyVersionResponse(technology.name(), technology.version(), technology.source().value());
    }
}
