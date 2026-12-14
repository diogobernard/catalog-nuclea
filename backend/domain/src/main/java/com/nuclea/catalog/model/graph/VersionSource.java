package com.nuclea.catalog.model.graph;

public enum VersionSource {
    FIXED_IN_COMPONENT("component"),
    CHOSEN_IN_PRODUCT("product");

    private final String value;

    VersionSource(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }
}
