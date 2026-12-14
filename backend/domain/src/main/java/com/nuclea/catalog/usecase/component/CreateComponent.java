package com.nuclea.catalog.usecase.component;

import com.nuclea.catalog.model.component.CatalogComponent;

public interface CreateComponent {
    CatalogComponent execute(CatalogComponent component);
}
