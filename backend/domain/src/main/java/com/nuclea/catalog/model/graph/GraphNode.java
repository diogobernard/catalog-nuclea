package com.nuclea.catalog.model.graph;

import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentKind;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.system.SystemComponent;
import java.util.List;

public record GraphNode(
        String name,
        ComponentType type,
        ComponentKind kind,
        String description,
        String version,
        List<TechnologyVersion> technologies) {

    public GraphNode {
        technologies = List.copyOf(technologies);
    }

    public static GraphNode of(CatalogComponent component, SystemComponent item) {
        return new GraphNode(
            component.name(),
            component.type(),
            ComponentKinds.of(component.info()),
            component.description(),
            item.version(),
            TechnologyVersions.of(component, item));
    }
}
