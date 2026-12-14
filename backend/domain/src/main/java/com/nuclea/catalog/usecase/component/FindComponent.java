package com.nuclea.catalog.usecase.component;

import com.nuclea.catalog.model.component.CatalogComponent;
import java.util.Optional;

public interface FindComponent {
    Optional<CatalogComponent> execute(String name);
}
