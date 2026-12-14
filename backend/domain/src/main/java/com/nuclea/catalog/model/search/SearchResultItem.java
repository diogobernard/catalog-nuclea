package com.nuclea.catalog.model.search;

import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.graph.TechnologyVersion;
import java.util.List;

public record SearchResultItem(
        String product, String component, ComponentType type, List<TechnologyVersion> technologies) {

    public SearchResultItem {
        technologies = List.copyOf(technologies);
    }
}
