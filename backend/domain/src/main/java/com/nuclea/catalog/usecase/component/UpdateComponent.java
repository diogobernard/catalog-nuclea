package com.nuclea.catalog.usecase.component;

import com.nuclea.catalog.model.component.CatalogComponent;

public interface UpdateComponent {
    CatalogComponent execute(String name, ComponentPatch patch);
}
