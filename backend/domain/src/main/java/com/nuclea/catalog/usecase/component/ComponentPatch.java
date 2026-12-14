package com.nuclea.catalog.usecase.component;

import com.nuclea.catalog.model.component.CatalogComponent;

public interface ComponentPatch {
    CatalogComponent applyTo(CatalogComponent current);
}
