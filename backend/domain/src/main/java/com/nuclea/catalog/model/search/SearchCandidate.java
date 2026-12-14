package com.nuclea.catalog.model.search;

import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.system.SystemComponent;

public record SearchCandidate(
        String product, boolean productActive, CatalogComponent component, SystemComponent systemItem) {
}
