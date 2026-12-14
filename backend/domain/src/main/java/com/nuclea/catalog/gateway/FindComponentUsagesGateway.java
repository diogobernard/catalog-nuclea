package com.nuclea.catalog.gateway;

import com.nuclea.catalog.model.component.ComponentUsages;

public interface FindComponentUsagesGateway {
    ComponentUsages findUsages(String name);
}
