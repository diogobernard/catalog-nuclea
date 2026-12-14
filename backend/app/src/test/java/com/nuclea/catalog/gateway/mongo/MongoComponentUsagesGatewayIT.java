package com.nuclea.catalog.gateway.mongo;

import static com.nuclea.catalog.gateway.mongo.CatalogDocuments.integration;
import static com.nuclea.catalog.gateway.mongo.CatalogDocuments.item;
import static com.nuclea.catalog.gateway.mongo.CatalogDocuments.product;
import static com.nuclea.catalog.gateway.mongo.CatalogDocuments.system;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.nuclea.catalog.model.component.ComponentUsages;
import com.nuclea.catalog.model.component.IntegrationRef;
import com.nuclea.catalog.model.component.ProductRef;
import com.nuclea.catalog.support.MongoIntegrationTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class MongoComponentUsagesGatewayIT extends MongoIntegrationTest {
    @Autowired
    private MongoComponentUsagesGateway gateway;

    @Test
    void encontra_os_produtos_cujo_sistema_contem_o_componente_e_as_integracoes_como_origem_ou_destino() {
        product(mongo, "pcr", true);
        product(mongo, "sgr", false);
        product(mongo, "xyz", true);
        system(mongo, "sgr", item("db-firp-core", null));
        system(mongo, "pcr", item("db-firp-core", null), item("connector-cd-plugin", "3"));
        system(mongo, "xyz", item("connector-cd-plugin", "3"));
        String asDestination = integration(mongo, "pcr", "connector-cd-plugin", "db-firp-core");
        String asOrigin = integration(mongo, "sgr", "db-firp-core", "worker");
        integration(mongo, "xyz", "connector-cd-plugin", "worker");

        ComponentUsages usages = gateway.findUsages("db-firp-core");

        assertEquals("db-firp-core", usages.component());
        assertEquals(List.of(new ProductRef("pcr", "Produto pcr", true), new ProductRef("sgr", "Produto sgr", false)),
            usages.products());
        assertEquals(List.of(
            new IntegrationRef(asDestination, "pcr", "connector-cd-plugin", "db-firp-core"),
            new IntegrationRef(asOrigin, "sgr", "db-firp-core", "worker")), usages.integrations());
    }

    @Test
    void componente_sem_uso_devolve_listas_vazias() {
        system(mongo, "pcr", item("connector-cd-plugin", "3"));

        ComponentUsages usages = gateway.findUsages("db-firp-core");

        assertFalse(usages.isUsed());
    }
}
