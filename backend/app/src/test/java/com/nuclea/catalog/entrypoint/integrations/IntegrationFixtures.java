package com.nuclea.catalog.entrypoint.integrations;

import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.integration.IntegrationMode;
import com.nuclea.catalog.model.integration.Permission;

final class IntegrationFixtures {
    static final String ID = "6763a1f0c2b4e91a5d0f1a20";
    static final String PRODUCT = "pcr";

    private IntegrationFixtures() {
    }

    static Integration storedIntegration() {
        return new Integration(
            ID, PRODUCT, "connector-cd-plugin", "db-firp-core",
            IntegrationMode.SYNC, "jdbc", Permission.WRITE, "Grava as transações");
    }
}
