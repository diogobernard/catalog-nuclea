package com.nuclea.catalog.gateway.mongo;

import com.nuclea.catalog.model.system.ChosenVersion;

record ChosenVersionDocument(String name, String version) {
    static ChosenVersionDocument fromDomain(ChosenVersion choice) {
        return new ChosenVersionDocument(choice.name(), choice.version());
    }

    ChosenVersion toDomain() {
        return new ChosenVersion(name, version);
    }
}
