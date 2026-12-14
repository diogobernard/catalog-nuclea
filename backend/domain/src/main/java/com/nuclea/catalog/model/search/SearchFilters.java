package com.nuclea.catalog.model.search;

public record SearchFilters(String product, String component, String technology, String version, boolean includeInactive) {
    public boolean hasTechnology() {
        return technology != null && !technology.isBlank();
    }

    public boolean hasVersion() {
        return version != null && !version.isBlank();
    }

    public SearchFilters withTechnology(String resolvedTechnology) {
        return new SearchFilters(product, component, resolvedTechnology, version, includeInactive);
    }
}
