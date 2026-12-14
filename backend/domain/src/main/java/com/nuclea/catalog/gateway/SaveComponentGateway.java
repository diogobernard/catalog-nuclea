package com.nuclea.catalog.gateway;

import com.nuclea.catalog.model.component.CatalogComponent;

public interface SaveComponentGateway {
    CatalogComponent insert(CatalogComponent component);

    void update(CatalogComponent previous, CatalogComponent updated);
}
