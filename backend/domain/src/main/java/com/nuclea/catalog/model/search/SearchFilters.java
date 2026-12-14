package com.nuclea.catalog.model.search;

public record SearchFilters(String product, String component, String technology, String version, boolean includeInactive) {
}
