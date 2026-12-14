package com.nuclea.catalog.exception;

import java.util.List;

public class VersionNotAvailableException extends RuntimeException {
    private final String component;
    private final String technology;
    private final String version;
    private final transient List<String> availableVersions;

    public VersionNotAvailableException(String component, String technology, String version, List<String> availableVersions) {
        super("A versão " + version + " do " + technology + " não está entre as disponíveis: "
            + String.join(", ", availableVersions) + ". Escolha uma delas para o componente " + component + ".");
        this.component = component;
        this.technology = technology;
        this.version = version;
        this.availableVersions = List.copyOf(availableVersions);
    }

    public String component() {
        return component;
    }

    public String technology() {
        return technology;
    }

    public String version() {
        return version;
    }

    public List<String> availableVersions() {
        return availableVersions;
    }
}
