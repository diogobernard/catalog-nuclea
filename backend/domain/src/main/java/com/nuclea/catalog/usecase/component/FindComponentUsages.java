package com.nuclea.catalog.usecase.component;

import com.nuclea.catalog.model.component.ComponentUsages;

public interface FindComponentUsages {
    ComponentUsages execute(String name);
}
