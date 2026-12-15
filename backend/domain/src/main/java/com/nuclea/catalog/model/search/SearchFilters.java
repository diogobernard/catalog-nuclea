package com.nuclea.catalog.model.search;

public record SearchFilters(String product, String component, String technology, String version, boolean includeInactive,
                            Integer page) {
    public static final int PAGE_SIZE = 10;

    public SearchFilters(String product, String component, String technology, String version, boolean includeInactive) {
        this(product, component, technology, version, includeInactive, null);
    }

    public boolean hasTechnology() {
        return technology != null && !technology.isBlank();
    }

    public boolean hasVersion() {
        return version != null && !version.isBlank();
    }

    public SearchFilters withTechnology(String resolvedTechnology) {
        return new SearchFilters(product, component, resolvedTechnology, version, includeInactive, page);
    }
}
