package com.nuclea.catalog.usecase.system;

import com.nuclea.catalog.model.system.ProductSystem;

public interface SystemPatch {
    ProductSystem applyTo(ProductSystem current);
}
