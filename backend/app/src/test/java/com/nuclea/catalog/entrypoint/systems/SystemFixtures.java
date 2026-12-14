package com.nuclea.catalog.entrypoint.systems;

import com.nuclea.catalog.model.system.ChosenVersion;
import com.nuclea.catalog.model.system.ProductSystem;
import com.nuclea.catalog.model.system.SystemComponent;
import java.util.List;

final class SystemFixtures {
    static final String PRODUCT = "pcr";
    static final String CONNECTOR = "connector-cd-plugin";
    static final String DATABASE = "db-firp-core";

    private SystemFixtures() {
    }

    static ProductSystem storedSystem() {
        var connector = new SystemComponent(CONNECTOR, "3", List.of(new ChosenVersion("atlante", "2")));
        return new ProductSystem(PRODUCT, List.of(connector, new SystemComponent(DATABASE, null, List.of())));
    }
}
