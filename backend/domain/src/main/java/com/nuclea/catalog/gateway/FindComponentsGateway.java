package com.nuclea.catalog.gateway;

import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface FindComponentsGateway {
    Optional<CatalogComponent> findByName(String name);

    List<CatalogComponent> findByNames(Collection<String> names);

    List<CatalogComponent> list(ComponentType typeOrNull);
}
