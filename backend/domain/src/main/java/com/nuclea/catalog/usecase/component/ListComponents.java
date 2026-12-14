package com.nuclea.catalog.usecase.component;

import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentType;
import java.util.List;

public interface ListComponents {
    List<CatalogComponent> execute(ComponentType typeOrNull);
}
